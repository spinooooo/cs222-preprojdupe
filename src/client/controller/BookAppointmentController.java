package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.*;
import client.xml.XMLRequestHandler;
import client.xml.XMLResponseHandler;
import model.Appointment;
import client.view.MainFrameClient;

import javax.swing.table.DefaultTableModel;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BookAppointmentController {
    private final MainFrameClient frame;
    private final AppointmentManager appointmentManager;
    private final ClientConnection connection;
    private final XMLRequestHandler xmlRequestHandler;
    private final XMLResponseHandler xmlResponseHandler;

    public BookAppointmentController(MainFrameClient frame, ClientConnection connection) {
        this.frame = frame;
        this.connection = connection;
        this.appointmentManager = new AppointmentManager();
        this.xmlRequestHandler = new XMLRequestHandler();
        this.xmlResponseHandler = new XMLResponseHandler();

        fetchAvailableAppointmentSchedules(); // Get data from server first
        initListeners();
        applySorters(); // This will handle the initial table population
    }



    private void populateTable(List<Appointment> list) {
        DefaultTableModel model = frame.getSchedulesTableModel();
        model.setRowCount(0);

        for (Appointment appt : list) {
            model.addRow(new Object[]{
                    appt.getAppointmentID(),
                    appt.getDate().toString(),        // The XML date
                    appt.getStartTime() + " - " + appt.getEndTime(),
                    appt.getDoctorName()               // Ensure this shows the Name, not ID
            });
        }
    }

    private void populateCell(List<Appointment> appointmentList) {
        DefaultTableModel model = frame.getSchedulesTableModel();
        model.setRowCount(0);

        for (Appointment appointment : appointmentList) {
            String apptId = appointment.getAppointmentID();
            String date = appointment.getDate().toString();
            String timeslot = appointment.getStartTime().toString()+"-"+appointment.getEndTime().toString();
            String doctorName = appointment.getDoctorName();

            model.addRow(new Object[]{
                    apptId,
                    date,
                    timeslot,
                    doctorName
            });
        }
    }

    private void initListeners() {
        // 1. Submit Booking
        frame.getSubmitBookingButton().addActionListener(e -> bookAppointment());

        // 2. The "Sorter" - Filter by Day
        frame.getDayDropdown().addActionListener(e -> {
            applySorters();
        });

        // 3. The "Sorter" - Filter by Time
        frame.getTimeslotDropdown().addActionListener(e -> {
            applySorters();
        });

        // 4. Refresh Button
        frame.getRefreshSchedulesButton().addActionListener(e -> {
            fetchAvailableAppointmentSchedules(); // Get fresh data from server
            applySorters(); // Re-apply the Day/Time filters
        });

        // 5. Clear Button (Fixing the "Multiple UI" issue)
        frame.getCancelAnAppointmentButton().addActionListener(e -> {
            // Change the message to be clearer than "Clear selection?"
            if (frame.showConfirmPrompt("Reset filters and clear selection?")) {
                frame.getDayDropdown().setSelectedIndex(0); // Reset to "All Days"
                frame.getTimeslotDropdown().setSelectedIndex(0); // Reset to "All Times"
                frame.getSchedulesTable().clearSelection();
                frame.resetBookingFields();
                applySorters(); // Show the full list again
            }
        });
    }

    private void applySorters() {
        String selectedDay = (String) frame.getDayDropdown().getSelectedItem();
        String selectedTime = (String) frame.getTimeslotDropdown().getSelectedItem();

        // 1. Get the full list of available appointments
        List<Appointment> list = appointmentManager.getResidentAvailableAppointments();

        // 2. Filter by Day Name (Monday-Friday)
        if (selectedDay != null && !selectedDay.equals("All Days")) {
            list = list.stream()
                    .filter(a -> a.getDate().getDayOfWeek().name().equalsIgnoreCase(selectedDay))
                    .toList();
        }

        // 3. Filter by Time Slot
        if (selectedTime != null && !selectedTime.equals("All Times")) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm"); // Add this
            list = list.stream()
                    .filter(a -> a.getStartTime().format(formatter).equals(selectedTime.split(" - ")[0]))
                    .toList();
        }

        // 4. Draw the filtered list to the table
        populateTable(list);
    }

    private void bookAppointment() {
        try {
            if (!connection.connect()) {
                frame.showMessage("Cannot connect to server");
                return;
            }

            int selectedRow = frame.getSchedulesTable().getSelectedRow();
            if (selectedRow < 0) {
                frame.showMessage("Please select a slot from the table.");
                return;
            }

            String apptId = frame.getSchedulesTable().getValueAt(selectedRow, 0).toString();
            String dateStr = frame.getSchedulesTable().getValueAt(selectedRow, 1).toString();
            String timeslot = frame.getSchedulesTable().getValueAt(selectedRow, 2).toString(); // Get from table row
            String doctorName = frame.getSchedulesTable().getValueAt(selectedRow, 3).toString();
            String purpose = frame.getPurposeDropdownText();

            if (purpose == null || purpose.isEmpty()) {
                frame.showMessage("Please select a purpose for your visit.");
                return;
            }

            if (!frame.showConfirmPrompt("Confirm booking on " + dateStr + " at " + timeslot + "?")) {
                return;
            }

            // Use the specific builder we added to xmlRequestHandler
            String xmlRequest = xmlRequestHandler.buildBookAppointmentRequest(
                    apptId,
                    frame.getResidentID(),
                    purpose
            );

            connection.send(xmlRequest);
            String response = connection.receive();
            boolean success = xmlResponseHandler.isSuccess(response);



            frame.showMessage(xmlResponseHandler.getMessage(response));
            if (success) {
                fetchAvailableAppointmentSchedules();
                applySorters(); // Use applySorters to refresh the table with current filters
            }
        } finally {
            connection.disconnect();
        }

    }

    private void fetchAvailableAppointmentSchedules() {
        try {
            if (!connection.connect()) {
                frame.showMessage("Cannot connect to server");
                return;
            }
            String request = xmlRequestHandler.buildGetAvailableSchedulesRequest();
            connection.send(request);
            String response = connection.receive();
            appointmentManager.setResidentAvailableAppointments(xmlResponseHandler.parseListOfAppointments(response));
        } finally {
            connection.disconnect();
        }
    }

}
