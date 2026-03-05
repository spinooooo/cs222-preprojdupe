package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.AppointmentManager;
import model.Appointment;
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
        frame.getClickToApplyFiltersButton()
                .addActionListener(e -> applyFilters());
        frame.getCancelAnAppointmentButton()
                .addActionListener(e -> cancelSelectedAppointment());
    }

    private void applyFilters() {
        String searchText = frame.getSearchAppointmentField().getText().trim().toLowerCase();
        String selectedColumn = frame.getColumnFilterAppointmentsDropdown()
                .getSelectedItem().toString();
        String statusFilter = getSelectedStatus();

        List<Appointment> filtered = appointmentManager.filterResidentAppointment(
                searchText,
                selectedColumn,
                statusFilter);

        populateAppointments(filtered);
    }

    private String getSelectedStatus() {
        if (frame.getCompletedAppointmentsCheckBoxSelected())
            return "Completed";
        if (frame.getUpcomingAppointmentsCheckBoxSelected())
            return "Upcoming";
        return null;
    }

    private void cancelSelectedAppointment() {
        try {
            if (!connection.connect()) {
                frame.showMessage("Could not connect to server");
                return;
            }

            String selected = getSelectedAppointment();
            if (selected == null) {
                frame.showMessage("Please select an appointment first.");
                return;
            }

            boolean confirm = frame.showConfirmPrompt(
                    "Are you sure you want to cancel this appointment?"
            );
            if (!confirm) return;

            String xmlRequest = xmlHandler.buildCancelAppointmentRequest(selected);
            if (xmlRequest == null) {
                frame.showMessage("Failed to create cancel request.");
                return;
            }

            connection.send(xmlRequest);
            String response = connection.receive();

            if (response != null && xmlResponseHandler.isSuccess(response)) {
                frame.showMessage("Appointment cancelled. The slot is now available for other residents.");
                fetchAppointmentsFromServer();
                applyFilters();
            } else {
                frame.showMessage("Failed to cancel appointment.");
            }
        } catch (Exception e) {
            System.err.println("Error cancelling appointment: " + e.getMessage());
            e.printStackTrace();
            frame.showMessage("Error: " + e.getMessage());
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
