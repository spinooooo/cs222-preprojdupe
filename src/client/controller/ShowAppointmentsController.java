package client.controller;

import client.connection.ClientConnection;
import model.Appointment;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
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

    private List<Appointment> allAppointments = new ArrayList<>();

    public ShowAppointmentsController(MainFrameClient frame, ClientConnection connection) {
        this.frame = frame;
        this.connection = connection;
        this.xmlHandler = new XMLRequestHandler();
        this.xmlResponseHandler = new XMLResponseHandler();

        // Move these to the bottom
        initListeners();
        fetchAppointmentsFromServer();
        populateAppointments(allAppointments);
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
        fetchAppointmentsFromServer();
        populateAppointments(allAppointments);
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
                frame.showMessage("Appointment cancelled.");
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

            boolean confirm = frame.showConfirmPrompt(
                    "Are you sure you want to permanently remove this appointment?"
            );
            if (!confirm) return;

            String xmlRequest = xmlHandler.buildRemoveAppointmentRequest(selected.getAppointmentID());
            if (xmlRequest == null) {
                frame.showMessage("Failed to create remove request.");
                return;
            }

            connection.send(xmlRequest);
            String response = connection.receive();

            if (response != null && xmlResponseHandler.isSuccess(response)) {
                frame.showMessage("Appointment removed successfully.");
                allAppointments.remove(selected);
                applyFilters();
            } else {
                frame.showMessage("Failed to remove appointment.");
            }
        } catch (Exception e) {
            System.err.println("Error removing appointment: " + e.getMessage());
            e.printStackTrace();
            frame.showMessage("Error: " + e.getMessage());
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
