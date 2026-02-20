package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.*;
import model.Appointment;
import model.Schedule;
import client.view.MainFrameClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class BookAppointmentController {
    MainFrameClient frame;
    AppointmentManager appointmentManager;
    ScheduleManager scheduleManager;
    DoctorManager doctorManager; // 1. ADD THIS FIELD
    ClientConnection connection;
    XMLRequestHandler xmlRequestHandler;
    XMLResponseHandler xmlResponseHandler;
    List<Schedule> schedulesList;

    public BookAppointmentController(MainFrameClient frame, ClientConnection connection) {
        this.frame = frame;
        this.connection = connection;

        this.appointmentManager = new AppointmentManager();
        this.scheduleManager = new ScheduleManager();
        this.doctorManager = new DoctorManager();
        this.doctorManager.loadDoctorsFromXML();
        this.xmlRequestHandler = new XMLRequestHandler();
        this.xmlResponseHandler = new XMLResponseHandler();

        // 1. Initial Load of everything
        this.schedulesList = scheduleManager.loadSchedulesFromXML();

        // 2. Initial Filter to match the dropdown (default is usually index 0)
        String currentDay = frame.getDayDropdownText();
        if (currentDay != null) {
            this.schedulesList = scheduleManager.getSchedulesByDay(currentDay);
        }

        initListeners();
        populateTable();
    }



    private void populateTable() {
        DefaultTableModel model = frame.getSchedulesTableModel();
        model.setRowCount(0);

        if (schedulesList == null || schedulesList.isEmpty()) {
            System.out.println("No schedules found for the selected day.");
            return;
        }

        for (Schedule schedule : schedulesList) {

            String docId = schedule.getDoctorID();
            String doctorName = doctorManager.findDoctorById(docId)
                    .map(d -> d.getFirstName() + " " + d.getLastName())
                    .orElse("(Unknown Doctor: " + docId + ")");

            model.addRow(new Object[]{
                    schedule.getScheduleID(),
                    doctorName,
                    schedule.getDate()
            });
        }

        // Check if table has columns before hiding
        JTable table = frame.getSchedulesTable();
        if (table.getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setMinWidth(0);
            table.getColumnModel().getColumn(0).setMaxWidth(0);
            table.getColumnModel().getColumn(0).setWidth(0);
        }
    }

    private int computeAvailableSlots(Schedule schedule, LocalTime start) {
        long bookedCount = schedule.getAppointments().stream()
                .filter(appt -> appt.getStartTime().equals(start))
                .count();

        return 5 - (int) bookedCount;
    }

    private void initListeners() {
        // 1. Day Selection Listener
        frame.getDayDropdown().addActionListener(e -> {
            String selectedDay = frame.getDayDropdownText();
            schedulesList = scheduleManager.getSchedulesByDay(selectedDay);
            populateTable();
        });

        // 2. Timeslot Selection Listener
        frame.getTimeslotDropdown().addActionListener(e -> populateTable());

        // 3. Submit Button
        frame.getSubmitBookingButton().addActionListener(e -> bookAppointment());

        // 4. Cancel Button (Clears the form)
        frame.getCancelAnAppointmentButton().addActionListener(e -> {
            if (frame.showConfirmPrompt("Clear all selections?")) {
                frame.resetBookingFields();
            }
        });


        // 5. Remove Button
        frame.getRemoveAnAppointmentButton().addActionListener(e -> removeSelectedAppointment());
    }

    private Schedule getScheduleFromTable() {
        JTable schedTable = frame.getSchedulesTable();
        int selectedRow = schedTable.getSelectedRow();
        if (selectedRow < 0) return null;
        String schedID = (String) schedTable.getValueAt(selectedRow, 0);
        Optional<Schedule> schedule = scheduleManager.findScheduleById(schedID);
        return schedule.orElse(null);
    }

    private void bookAppointment() {
        // 1. Get the selected row - this gives us the Date and Doctor automatically
        int selectedRow = frame.getSchedulesTable().getSelectedRow();

        if (selectedRow < 0) {
            frame.showMessage("Please select a doctor and date from the table below.");
            return;
        }

        // 2. Extraction from Table (Hidden ID, Doctor Name, and Date)
        String scheduleID = frame.getSchedulesTable().getValueAt(selectedRow, 0).toString();
        String doctorName = frame.getSchedulesTable().getValueAt(selectedRow, 1).toString();
        String dateStr = frame.getSchedulesTable().getValueAt(selectedRow, 2).toString();

        // 3. Dropdown Checks (Purpose and Timeslot only)
        String timeslotText = frame.getTimeslotDropdownText();
        String purpose = frame.getPurposeDropdownText();

        if (timeslotText == null || timeslotText.isEmpty() || purpose == null || purpose.isEmpty()) {
            frame.showMessage("Please select both a timeslot and a purpose.");
            return;
        }

        // 4. Send Request to Server
        if (!frame.showConfirmPrompt("Confirm booking with " + doctorName + " on " + dateStr + "?")) {
            return;
        }

        // Use the specific builder we added to xmlRequestHandler
        String xmlRequest = xmlRequestHandler.buildBookAppointmentRequest(
                frame.getResidentID(),
                doctorName,
                dateStr,
                timeslotText,
                purpose,
                scheduleID
        );

        connection.send(xmlRequest);
        // Inside BookAppointmentController.java
        // Inside submitBooking()
        String response = connection.receive();

// Update this to match the server's XML output seen in the console
        if (response != null && response.contains("<success>true</success>")) {
            JOptionPane.showMessageDialog(frame, "Booking Successful!");
            populateTable();
        } else {
            // This will display the actual error returned by the server
            JOptionPane.showMessageDialog(frame, "Booking Failed: " + response);
        }


    }

    private void removeSelectedAppointment() {
        String appointmentId = JOptionPane.showInputDialog(frame, "Enter Appointment ID to remove:");

        if (appointmentId != null && !appointmentId.isEmpty()) {
            if (frame.showConfirmPrompt("Are you sure you want to remove this appointment?")) {

                // 1. Find the appointment first so we know which date/schedule it belongs to
                Optional<Appointment> apptOpt = appointmentManager.findAppointmentById(appointmentId);

                if (apptOpt.isPresent()) {
                    Appointment appt = apptOpt.get();

                    // 2. We need the Schedule ID.
                    // You can find it by looking for a schedule with the same doctor and date
                    Optional<Schedule> scheduleOpt = scheduleManager.getAllSchedules().stream()
                            .filter(s -> s.getDoctorID().equals(appt.getDoctorID()) &&
                                    s.getDate().equals(appt.getDate()))
                            .findFirst();

                    // 3. Remove the appointment from the record
                    java.util.Map<String, Object> data = new java.util.HashMap<>();
                    data.put("status", "removed");
                    appointmentManager.removeAppointment(appointmentId, data);

                    // 4. ADD THIS: Flip the switch back to 'false' so it reappears in the table!
                    if (scheduleOpt.isPresent()) {
                        String schedID = scheduleOpt.get().getScheduleID();
                        scheduleManager.markScheduleAsTaken(schedID, false); //
                    }

                    frame.showMessage("Appointment removed. The slot is now available again.");
                    populateTable(); // Refresh the JTable to show the newly freed date
                } else {
                    frame.showMessage("Appointment ID not found.");
                }
            }
        }
    }

}
