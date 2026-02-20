package client.controller;

import client.connection.ClientConnection;
import model.Appointment;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import client.modelmanager.ScheduleManager;
import client.view.MainFrameClient;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;

public class ShowAppointmentsController {

    private MainFrameClient frame;
    private ClientConnection connection;
    private XMLRequestHandler xmlHandler;
    private XMLResponseHandler xmlResponseHandler;
    private ScheduleManager scheduleManager;

    private List<Appointment> allAppointments = new ArrayList<>();
    private Timer refreshTimer;

    public ShowAppointmentsController(MainFrameClient frame, ClientConnection connection) {
        this.frame = frame;
        this.connection = connection;
        this.xmlHandler = new XMLRequestHandler();
        this.xmlResponseHandler = new XMLResponseHandler();
        this.scheduleManager = new ScheduleManager();

        // Move these to the bottom
        initListeners();
        fetchAppointmentsFromServer();
        populateAppointments(allAppointments);

        // Start automatic refresh every 2 seconds
        startAutoRefresh();
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(2000, e -> refreshAppointments());
        refreshTimer.start();
    }

    public void stopAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }

    // method na kukunin na kabuoan ng appointments list sa server
    private void fetchAppointmentsFromServer() {
        try {
            String request = xmlHandler.buildGetResidentAppointmentsRequest(frame.getResidentID());

            if (request == null) {
                System.err.println("Failed to build request");
                return;
            }

            connection.send(request);
            String response = connection.receive();

            if (response == null || response.isEmpty()) {
                System.err.println("No response from server");
                return;
            }

            allAppointments = xmlResponseHandler.getResidentAppointments(response);

            if (allAppointments == null) {
                allAppointments = new ArrayList<>();
            }
        } catch (Exception e) {
            System.err.println("Error fetching appointments: " + e.getMessage());
            e.printStackTrace();
            allAppointments = new ArrayList<>();
        }
    }

    private void populateAppointments(List<Appointment> list) {
        DefaultTableModel model = frame.getAppointmentsTableModel();
        model.setRowCount(0);

        if (list == null || list.isEmpty()) {
            return;
        }

        for (Appointment appointment : list) {
            if (appointment == null) continue;

            String status = appointment.isCancelled()
                    ? "Cancelled"
                    : appointment.getStatus();

            model.addRow(new Object[]{
                    appointment.getAppointmentID(),
                    appointment.getDate(),
                    appointment.getStartTime() + " - " + appointment.getEndTime(),
                    appointment.getDoctorID(),
                    appointment.getServiceType(),
                    status
            });
        }
    }

    public void refreshAppointments() {
        // Store currently selected row to restore after refresh (if not deleted)
        JTable table = frame.getAppointmentsTable();
        int selectedRow = table.getSelectedRow();
        final String selectedAppointmentId;

        // Get the ID of the currently selected appointment
        if (selectedRow >= 0 && selectedRow < table.getRowCount()) {
            selectedAppointmentId = table.getValueAt(selectedRow, 0).toString();
        } else {
            selectedAppointmentId = null;
        }

        fetchAppointmentsFromServer();
        populateAppointments(allAppointments);
        applyFilters();

        // Restore selection only if the appointment still exists
        if (selectedAppointmentId != null) {
            boolean appointmentStillExists = allAppointments.stream()
                    .anyMatch(a -> a.getAppointmentID().equals(selectedAppointmentId));

            if (appointmentStillExists && table.getRowCount() > 0) {
                // Try to restore selection to the same row or nearby
                for (int i = 0; i < table.getRowCount(); i++) {
                    if (table.getValueAt(i, 0).toString().equals(selectedAppointmentId)) {
                        table.setRowSelectionInterval(i, i);
                        break;
                    }
                }
            }
            // If appointment was deleted, don't restore selection (leave it clear)
        }
    }

    private void initListeners() {
        initSearchListener();
        frame.getCompletedAppointmentsCheckBox()
                .addActionListener(e -> applyFilters());
        frame.getUpcomingAppointmentsCheckBox()
                .addActionListener(e -> applyFilters());
        frame.getCancelledAppointmentsCheckBox()
                .addActionListener(e -> applyFilters());
        frame.getColumnFilterAppointmentsDropdown()
                .addActionListener(e -> applyFilters());
        frame.getCancelAnAppointmentButton()
                .addActionListener(e -> cancelSelectedAppointment());
        frame.getRemoveAnAppointmentButton()
                .addActionListener(e -> removeSelectedAppointment());
    }

    private void initSearchListener() {
        JTextField textField = frame.getSearchAppointmentField();

        // para lng indi mashado maglag server from too many requests
        Timer timer = new Timer(300, e -> applyFilters());
        timer.setRepeats(false);

        textField.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                timer.restart();
            }

            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
        });
    }

    private void applyFilters() {
        String searchText = frame.getSearchAppointmentField().getText().trim().toLowerCase();
        String selectedColumn = frame.getColumnFilterAppointmentsDropdown()
                .getSelectedItem().toString();
        String statusFilter = getSelectedStatus();

        List<Appointment> filtered = allAppointments.stream()
                // status filter
                .filter(a -> {
                    if (statusFilter == null) return true;

                    if (statusFilter.equals("Cancelled"))
                        return a.isCancelled();

                    return !a.isCancelled()
                            && a.getStatus().equalsIgnoreCase(statusFilter);
                })
                // search filter
                .filter(a -> {
                    if (searchText.isEmpty()) return true;

                    switch (selectedColumn) {
                        case "appointmentID":
                            return a.getAppointmentID().toLowerCase().contains(searchText);

                        case "doctor":
                            return a.getDoctorID().toLowerCase().contains(searchText);

                        case "service":
                            return a.getServiceType().toLowerCase().contains(searchText);

                        default:
                            return true;
                    }
                })
                .toList();

        populateAppointments(filtered);
    }

    private String getSelectedStatus() {
        if (frame.getCompletedAppointmentsCheckBoxSelected())
            return "Completed";
        if (frame.getUpcomingAppointmentsCheckBoxSelected())
            return "Upcoming";
        if (frame.getCancelledAppointmentsCheckBoxSelected())
            return "Cancelled";
        return null;
    }

    private void cancelSelectedAppointment() {
        try {
            Appointment selected = getSelectedAppointment();
            if (selected == null) {
                frame.showMessage("Please select an appointment first.");
                return;
            }

            boolean confirm = frame.showConfirmPrompt(
                    "Are you sure you want to cancel this appointment?"
            );
            if (!confirm) return;

            String xmlRequest = xmlHandler.buildCancelAppointmentRequest(selected.getAppointmentID());
            if (xmlRequest == null) {
                frame.showMessage("Failed to create cancel request.");
                return;
            }

            connection.send(xmlRequest);
            String response = connection.receive();

            if (response != null && xmlResponseHandler.isSuccess(response)) {
                // Free up the schedule slot for this appointment
                var matchingSchedules = scheduleManager.getAllSchedules().stream()
                        .filter(s -> s.getDoctorID().equals(selected.getDoctorID()) &&
                                s.getDate().equals(selected.getDate()))
                        .toList();

                if (!matchingSchedules.isEmpty()) {
                    String scheduleId = matchingSchedules.get(0).getScheduleID();
                    scheduleManager.markScheduleAsTaken(scheduleId, false);
                    System.out.println("Freed schedule slot: " + scheduleId);
                }

                frame.showMessage("Appointment cancelled. The slot is now available for other residents.");
                selected.setCancelled(true);
                applyFilters();
            } else {
                frame.showMessage("Failed to cancel appointment.");
            }
        } catch (Exception e) {
            System.err.println("Error cancelling appointment: " + e.getMessage());
            e.printStackTrace();
            frame.showMessage("Error: " + e.getMessage());
        }
    }

    private void removeSelectedAppointment() {
        try {
            Appointment selected = getSelectedAppointment();
            if (selected == null) {
                frame.showMessage("Please select an appointment first.");
                return;
            }

            // Single confirmation dialog
            boolean confirm = frame.showConfirmPrompt(
                    "Are you sure you want to permanently remove this appointment? This action cannot be undone."
            );
            if (!confirm) return;

            // Build request - include both resident ID and appointment ID
            String xmlRequest = xmlHandler.buildRemoveAppointmentRequest(frame.getResidentID(), selected.getAppointmentID());
            if (xmlRequest == null) {
                frame.showMessage("Failed to create remove request.");
                return;
            }

            // Send to server
            connection.send(xmlRequest);
            String response = connection.receive();

            // Check response
            if (response != null && xmlResponseHandler.isSuccess(response)) {
                // Remove from local list and table
                allAppointments.remove(selected);

                // Free up the schedule slot for this appointment
                // Find the schedule that matches this appointment's doctor and date
                var matchingSchedules = scheduleManager.getAllSchedules().stream()
                        .filter(s -> s.getDoctorID().equals(selected.getDoctorID()) &&
                                s.getDate().equals(selected.getDate()))
                        .toList();

                if (!matchingSchedules.isEmpty()) {
                    String scheduleId = matchingSchedules.get(0).getScheduleID();
                    scheduleManager.markScheduleAsTaken(scheduleId, false);
                    System.out.println("Freed schedule slot: " + scheduleId);
                }

                applyFilters();
                frame.showMessage("Appointment removed successfully. The slot is now available for other residents.");
            } else {
                frame.showMessage("Failed to remove appointment from server.");
            }
        } catch (Exception e) {
            System.err.println("Error removing appointment: " + e.getMessage());
            e.printStackTrace();
            frame.showMessage("Error removing appointment: " + e.getMessage());
        }
    }

    private Appointment getSelectedAppointment() {
        int selectedRow = frame.getAppointmentsTable().getSelectedRow();
        if (selectedRow < 0) return null;

        String appointmentID = frame.getAppointmentsTableModel()
                .getValueAt(selectedRow, 0)
                .toString();

        return allAppointments.stream()
                .filter(a -> a.getAppointmentID().equals(appointmentID))
                .findFirst()
                .orElse(null);
    }
}
