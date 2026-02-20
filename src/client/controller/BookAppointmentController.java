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

        appointmentManager = new AppointmentManager();
        scheduleManager = new ScheduleManager();
        doctorManager = new DoctorManager(); // 2. INITIALIZE IT HERE
        xmlRequestHandler = new XMLRequestHandler();
        xmlResponseHandler = new XMLResponseHandler();

        // 3. LOAD FROM XML: Make sure we actually have data to show!
        schedulesList = scheduleManager.loadSchedulesFromXML();

        populateTable();
        initListeners();
    }

    // Inside BookAppointmentController.java

    private void populateTable() {
        DefaultTableModel model = frame.getSchedulesTableModel();
        model.setRowCount(0);

        schedulesList = scheduleManager.loadSchedulesFromXML();

        for (Schedule schedule : schedulesList) {
            String docId = schedule.getDoctorID();

            // 1. Combine First and Last Name
            // 2. This will only work if the ID in schedules.xml matches resUsers.xml!
            String docName = this.doctorManager.findDoctorById(docId)
                    .map(d -> d.getFirstName() + " " + d.getLastName())
                    .orElse("Unknown Doctor");

            model.addRow(new Object[]{
                    schedule.getScheduleID(), // Hidden ID
                    docName,                  // Combined First and Last Name
                    schedule.getDate()        // Date (Removed the "5" here)
            });
        }

        // Hide Column 0
        if (frame.getSchedulesTable().getColumnCount() > 0) {
            frame.getSchedulesTable().getColumnModel().getColumn(0).setMinWidth(0);
            frame.getSchedulesTable().getColumnModel().getColumn(0).setMaxWidth(0);
            frame.getSchedulesTable().getColumnModel().getColumn(0).setWidth(0);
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

        // Inside initListeners()
        frame.getDayDropdown().addActionListener(e -> {
            // Just trigger populateTable; it will now reload
            // fresh data and we can filter it there.
            populateTable();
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
        // 1. EXTRACT FROM TABLE: Instead of just searching by day name,
        // we get the specific schedule the user clicked in the table.
        int selectedRow = frame.getSchedulesTable().getSelectedRow();

        if (selectedRow < 0) {
            frame.showMessage("Please select a specific date from the table below.");
            return;
        }

        // Get the ID from the first column (hidden or visible) of your table
        String scheduleID = frame.getSchedulesTable().getValueAt(selectedRow, 0).toString();

        // Find the exact schedule object using that ID
        Schedule schedule = schedulesList.stream()
                .filter(s -> s.getScheduleID().equals(scheduleID))
                .findFirst()
                .orElse(null);

        if (schedule == null) {
            frame.showMessage("Error: Schedule data not found.");
            return;
        }

        // 2. TIMESLOT & PURPOSE CHECKS (Your existing logic)
        String timeslotText = frame.getTimeslotDropdownText();
        if (timeslotText == null || timeslotText.isEmpty()) {
            frame.showMessage("Please select a timeslot");
            return;
        }

        String purpose = frame.getPurposeDropdownText();
        if (purpose == null || purpose.isEmpty()) {
            frame.showMessage("Please select a purpose");
            return;
        }

        String[] timeslotTexts = timeslotText.split("-");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");
        LocalTime startTime = LocalTime.parse(timeslotTexts[0], timeFormatter);
        LocalTime endTime = LocalTime.parse(timeslotTexts[1], timeFormatter);

        // 3. BOOKING PROCESS
        String residentID = frame.getResidentID();
        String doctorID = schedule.getDoctorID();
        LocalDate date = schedule.getDate();

        if (!frame.showConfirmPrompt("Confirm booking for " + date + "?")) return;

        Appointment newAppointment = appointmentManager.createAppointment(
                date, residentID, doctorID, purpose, startTime, endTime
        );

        // 4. SEND TO SERVER & UPDATE XML
        String xmlRequest = xmlRequestHandler.buildCreateAppointmentRequest(newAppointment);
        connection.send(xmlRequest);
        String response = connection.receive();

        if (xmlResponseHandler.isSuccess(response)) {
            frame.showMessage("Appointment successfully booked!");

            // LEADER'S IDEA: Mark it as taken so it disappears from the table
            scheduleManager.markScheduleAsTaken(scheduleID, true);

            // Remove from local list so the table updates immediately
            schedulesList.remove(schedule);

            populateTable();
        } else {
            frame.showMessage("Failed to book appointment.");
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
