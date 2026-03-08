package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.AppointmentManager;
import client.model.Appointment;
import client.xml.XMLRequestHandler;
import client.xml.XMLResponseHandler;
import client.view.MainFrameClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class ShowAppointmentsController {

    private final MainFrameClient frame;
    private final ClientConnection connection;
    private final XMLRequestHandler xmlHandler;
    private final XMLResponseHandler xmlResponseHandler;
    private final AppointmentManager appointmentManager;

    private Timer refreshTimer;

    public ShowAppointmentsController(MainFrameClient frame, ClientConnection connection) {
        this.frame = frame;
        this.connection = connection;
        this.xmlHandler = new XMLRequestHandler();
        this.xmlResponseHandler = new XMLResponseHandler();
        this.appointmentManager = new AppointmentManager();

        // Move these to the bottom
        fetchAppointmentsFromServer();
        initListeners();
        populateAppointments(appointmentManager.getResidentBookedAppointments());
    }

    // method na kukunin na kabuoan ng appointments list sa server
    private void fetchAppointmentsFromServer() {
        try {
            if (!connection.connect()) {
                frame.showMessage("Could not connect to server");
                return;
            }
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

            appointmentManager.setResidentBookedAppointments(
                    xmlResponseHandler.parseListOfAppointments(response)
            );
        } catch (Exception e) {
            System.err.println("Error fetching appointments: " + e.getMessage());
            e.printStackTrace();
        } finally {
            connection.disconnect();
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

            model.addRow(new Object[]{
                    appointment.getAppointmentID(),
                    appointment.getDate(),
                    appointment.getStartTime() + " - " + appointment.getEndTime(),
                    appointment.getDoctorName(),
                    appointment.getServiceType(),
                    appointment.getStatus()
            });
        }
    }

    private void initListeners() {
        frame.getCompletedAppointmentsCheckBox()
                .addActionListener(e -> applyFilters());
        frame.getUpcomingAppointmentsCheckBox()
                .addActionListener(e -> applyFilters());
        frame.getClickToApplyFiltersButton().addActionListener(e -> applyFilters());
        frame.getCancelAnAppointmentButton().addActionListener(e -> cancelSelectedAppointment());

        // New Refresh Button Listener
        frame.getRefreshAppointmentsButton().addActionListener(e -> {
            fetchAppointmentsFromServer(); // Pull fresh XML
            applyFilters();                // Re-run search/filters to hide the cancelled one
        });
    }

    // Inside ShowAppointmentsController.java
    private void applyFilters() {
        String searchText = frame.getSearchAppointmentField().getText().trim().toLowerCase();
        String selectedColumn = frame.getColumnFilterAppointmentsDropdown().getSelectedItem().toString();
        String statusFilter = getSelectedStatus();

        // This pulls from the manager's list (which was updated by fetchAppointmentsFromServer)
        List<Appointment> filtered = appointmentManager.filterResidentAppointment(
                searchText,
                selectedColumn,
                statusFilter);

        // This draws the new filtered list to the UI
        populateAppointments(filtered);
    }

    private String getSelectedStatus() {
        if (frame.getCompletedAppointmentsCheckBoxSelected())
            return "Completed";
        if (frame.getUpcomingAppointmentsCheckBoxSelected())
            return "Upcoming";
        return null;
    }

    // Inside ShowAppointmentsController.java
    private void cancelSelectedAppointment() {
        // 1. Check selection FIRST (No pop-up unless empty)
        int selectedRow = frame.getAppointmentsTable().getSelectedRow();
        if (selectedRow < 0) {
            frame.showMessage("Please select an appointment first."); //
            return;
        }

        // 2. ONLY ONE confirmation prompt
        boolean confirm = frame.showConfirmPrompt("Are you sure you want to cancel this appointment?");
        if (!confirm) return;

        try {
            if (!connection.connect()) return;

            String apptId = getSelectedAppointment();
            String xmlRequest = xmlHandler.buildCancelAppointmentRequest(apptId);
            connection.send(xmlRequest);
            String response = connection.receive();

            if (response != null && xmlResponseHandler.isSuccess(response)) {
                frame.showMessage("Appointment cancelled successfully.");

                // 1. Refresh the "My Appointments" tab (current controller)
                fetchAppointmentsFromServer();
                applyFilters();

                // 2. THE FIX: Force the "Book Appointment" tab to refresh too
                // This triggers the fetch and the sorter logic in the other controller
                frame.getRefreshSchedulesButton().doClick();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            connection.disconnect();
        }
    }

    private String getSelectedAppointment() {
        int selectedRow = frame.getAppointmentsTable().getSelectedRow();
        if (selectedRow < 0) return null;

        String appointmentID = frame.getAppointmentsTableModel()
                .getValueAt(selectedRow, 0)
                .toString();

        return appointmentID;
    }
}
