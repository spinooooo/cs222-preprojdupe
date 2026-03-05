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

        fetchAvailableAppointmentSchedules();
        initListeners();
        populateTable();
    }



    private void populateTable() {
        List<Appointment> appointments = appointmentManager.getResidentAvailableAppointments();
        DefaultTableModel model = frame.getSchedulesTableModel();
        model.setRowCount(0);

        if (appointments.isEmpty()) {
            return;
        }

        String day = frame.getDayDropdownText();
        String[] time = frame.getTimeslotDropdownText().split("-");
        LocalTime startTime = LocalTime.parse(time[0], DateTimeFormatter.ofPattern("HH:mm"));
        LocalTime endTime = LocalTime.parse(time[1], DateTimeFormatter.ofPattern("HH:mm"));

        List<Appointment> result =
                appointmentManager.getAppointmentsByDayAndTimeslot(day, startTime, endTime);

        populateCell(result);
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
        frame.getDayDropdown()
                .addActionListener(e -> populateTable());
        frame.getTimeslotDropdown()
                .addActionListener(e -> populateTable());
        frame.getSubmitBookingButton()
                .addActionListener(e -> bookAppointment());
        frame.getCancelAnAppointmentButton()
                .addActionListener(e -> {
            if (frame.showConfirmPrompt("Clear all selections?")) {
                frame.resetBookingFields();
            }
        });

        frame.getRefreshSchedulesButton().addActionListener(e -> {
            fetchAvailableAppointmentSchedules();
            populateTable();
        });

    }

    private void bookAppointment() {
        try {
            if (!connection.connect()) {
                frame.showMessage("Cannot connect to server");
                return;
            }

            int selectedRow = frame.getSchedulesTable().getSelectedRow();

            if (selectedRow < 0) {
                frame.showMessage("Please select a doctor and date from the table below.");
                return;
            }

            // get values from mainframeclient
            String apptId = frame.getSchedulesTable().getValueAt(selectedRow, 0).toString();
            String dateStr = frame.getSchedulesTable().getValueAt(selectedRow, 1).toString();
            String doctorName = frame.getSchedulesTable().getValueAt(selectedRow, 3).toString();
            String timeslotText = frame.getTimeslotDropdownText();
            String purpose = frame.getPurposeDropdownText();

            // null checks
            if (timeslotText == null || timeslotText.isEmpty() || purpose == null || purpose.isEmpty()) {
                frame.showMessage("Please select both a timeslot and a purpose.");
                return;
            }

            // confirm prompt
            if (!frame.showConfirmPrompt("Confirm booking with " + doctorName + " on " + dateStr + "?")) {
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
                populateTable();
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
