package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.*;
import client.xml.XMLRequestHandler;
import client.xml.XMLResponseHandler;
import client.model.Appointment;
import client.view.MainFrameClient;

import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;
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
        applySorters(); // Use applySorters instead of populateTable for the initial view
    }

    private void populateTable(List<Appointment> list) {
        DefaultTableModel model = frame.getSchedulesTableModel();
        model.setRowCount(0);

        String selectedPurpose = (String) frame.getPurposeDropdown().getSelectedItem();

        for (Appointment appt : list) {
            // If the XML says "Available", display the purpose the user is looking for
            String displayPurpose = appt.getServiceType().equalsIgnoreCase("Available")
                    ? (selectedPurpose.equals("All Purposes") ? "General" : selectedPurpose)
                    : appt.getServiceType();

            model.addRow(new Object[]{
                    appt.getAppointmentID(),
                    appt.getDate().toString(),
                    appt.getStartTime() + " - " + appt.getEndTime(),
                    appt.getDoctorName(),
                    displayPurpose // Now shows Vaccination, etc., instead of "Available"
            });
        }
    }

    private void initListeners() {
        // 1. Submit Booking
        frame.getSubmitBookingButton().addActionListener(e -> bookAppointment());

        // 2. Dropdown Listeners
        frame.getDayDropdown().addActionListener(e -> applySorters());
        frame.getPurposeDropdown().addActionListener(e -> applySorters());
        frame.getTimeslotDropdown().addActionListener(e -> applySorters());

        // 3. Refresh Button
        frame.getRefreshSchedulesButton().addActionListener(e -> {
            fetchAvailableAppointmentSchedules();
            applySorters();
        });

        // 4. Clear Selection/Cancel Button
        frame.getCancelAnAppointmentButton().addActionListener(e -> {
            if (frame.showConfirmPrompt("Reset filters and clear selection?")) {
                frame.getDayDropdown().setSelectedIndex(0);
                frame.getTimeslotDropdown().setSelectedIndex(0);
                frame.getPurposeDropdown().setSelectedIndex(0);
                frame.getSchedulesTable().clearSelection();
                frame.resetBookingFields();
                applySorters();
            }
        });
    }

    public void applySorters() {
        String selectedDay = (String) frame.getDayDropdown().getSelectedItem();
        String selectedTime = (String) frame.getTimeslotDropdown().getSelectedItem();
        String selectedPurpose = (String) frame.getPurposeDropdown().getSelectedItem();

        List<Appointment> list = appointmentManager.getResidentAvailableAppointments();
        if (list == null) return;

        // --- FILTER 1: Day ---
        if (selectedDay != null && !selectedDay.equals("All Days")) {
            list = list.stream()
                    .filter(a -> a.getDate().getDayOfWeek().name().equalsIgnoreCase(selectedDay))
                    .toList();
        }

        // --- FILTER 2: Time Slot ---
        if (selectedTime != null && !selectedTime.equals("All Times")) {
            String startTimeToMatch = selectedTime.split(" - ")[0].trim();
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            list = list.stream()
                    .filter(a -> a.getStartTime().format(timeFormatter).equals(startTimeToMatch))
                    .toList();
        }

        // --- FILTER 3: Purpose (Smart Filter) ---
        // This ensures the table isn't blank by showing specific matches OR "Available" slots
        // Remove the "Available" check to only show exact matches
        if (selectedPurpose != null && !selectedPurpose.equals("All Purposes")) {
            list = list.stream()
                    .filter(a -> a.getServiceType().equalsIgnoreCase(selectedPurpose))
                    .toList();
        }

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
            String timeslot = frame.getSchedulesTable().getValueAt(selectedRow, 2).toString();
            String doctorName = frame.getSchedulesTable().getValueAt(selectedRow, 3).toString();
            String purpose = (String) frame.getPurposeDropdown().getSelectedItem();

            if (purpose == null || purpose.equals("All Purposes")) {
                frame.showMessage("Please select a valid purpose for your visit.");
                return;
            }

            fetchResidentBookedAppointments(); // new fetch
            connection.connect();
            List<Appointment> residentAppointments = appointmentManager.getResidentBookedAppointments();
            LocalDate selectedDate = LocalDate.parse(dateStr);
            boolean hasAppointmentSameDay = residentAppointments.stream()
                    .anyMatch(a -> a.getDate().equals(selectedDate));

            if (hasAppointmentSameDay) {
                frame.showMessage("You already have an appointment on " + dateStr + ". You cannot book another one on the same day.");
                return;
            }

            if (!frame.showConfirmPrompt("Confirm booking with " + doctorName + " on " + dateStr + "?")) {
                return;
            }

            String xmlRequest = xmlRequestHandler.buildBookAppointmentRequest(
                    apptId,
                    frame.getResidentID(),
                    purpose
            );

            connection.send(xmlRequest);
            String response = connection.receive();

            if (xmlResponseHandler.isSuccess(response)) {
                frame.showMessage("Booking successful!");
                fetchAvailableAppointmentSchedules();
                applySorters();
            } else {
                frame.showMessage(xmlResponseHandler.getMessage(response));
            }
        } finally {
            connection.disconnect();
        }
    }

    private void fetchAvailableAppointmentSchedules() {
        try {
            if (!connection.connect()) return;
            String request = xmlRequestHandler.buildGetAvailableSchedulesRequest();
            connection.send(request);
            String response = connection.receive();
            appointmentManager.setResidentAvailableAppointments(xmlResponseHandler.parseListOfAppointments(response));
        } finally {
            connection.disconnect();
        }
    }

    private void fetchResidentBookedAppointments() {
        try {
            if (!connection.connect()) return;
            String request = xmlRequestHandler.buildGetResidentAppointmentsRequest(frame.getResidentID());
            connection.send(request);
            String response = connection.receive();
            appointmentManager.setResidentBookedAppointments(
                    xmlResponseHandler.parseListOfAppointments(response));
        } finally {
            connection.disconnect();
        }
    }

    // This allows the Refresh button to be triggered from other controllers (like Cancel)
    public javax.swing.JButton getRefreshSchedulesButton() {
        return frame.getRefreshSchedulesButton();
    }
}