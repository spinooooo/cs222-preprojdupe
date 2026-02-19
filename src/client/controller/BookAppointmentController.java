package client.controller;

import client.connection.ClientConnection;
import model.Appointment;
import client.modelmanager.AppointmentManager;
import model.Schedule;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.ScheduleManager;
import client.modelmanager.XMLResponseHandler;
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
    ClientConnection connection;
    XMLRequestHandler xmlRequestHandler;
    XMLResponseHandler xmlResponseHandler;
    List<Schedule> schedulesList;

    public BookAppointmentController(MainFrameClient frame, ClientConnection connection) {
        this.frame = frame;
        this.connection = connection;

        appointmentManager = new AppointmentManager();
        scheduleManager = new ScheduleManager();
        xmlRequestHandler = new XMLRequestHandler();
        xmlResponseHandler = new XMLResponseHandler();

        schedulesList = scheduleManager.getAllSchedules();

        populateTable();
        initListeners();
    }

    private void populateTable() {
        DefaultTableModel model = frame.getSchedulesTableModel();
        model.setRowCount(0);

        String selectedTimeslot = frame.getTimeslotDropdownText();
        if (selectedTimeslot == null) return;

        String[] parts = selectedTimeslot.split("-");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");
        LocalTime selectedStart = LocalTime.parse(parts[0], timeFormatter);

        for (Schedule schedule : schedulesList) {

            int availableSlots = computeAvailableSlots(schedule, selectedStart);

            model.addRow(new Object[]{
                    schedule.getScheduleID(),
                    schedule.getDoctorID(),
                    schedule.getDate(),
                    availableSlots
            });
        }
    }

    private int computeAvailableSlots(Schedule schedule, LocalTime start) {
        long bookedCount = schedule.getAppointments().stream()
                .filter(appt -> appt.getStartTime().equals(start))
                .count();

        return 5 - (int) bookedCount;
    }

    private void initListeners() {
        frame.getDayDropdown().addActionListener(e -> {
            String selectedDay = frame.getDayDropdownText();
            schedulesList = scheduleManager.getSchedulesByDay(selectedDay);
            populateTable();
        });

        frame.getTimeslotDropdown().addActionListener(e -> {
            populateTable();
        });

        frame.getSubmitBookingButton().addActionListener(e -> {
            bookAppointment();


        });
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
        // sched check
        Schedule schedule = getScheduleFromTable();
        if (schedule == null) {
            frame.showMessage("Please select a schedule");
            return;
        }

        // timeslot check
        String timeslotText = frame.getTimeslotDropdownText();
        if (timeslotText == null) {
            frame.showMessage("Please select a timeslot");
            return;
        }
        String[] timeslotTexts = timeslotText.split("-"); // string format here is 13:00-14:00
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");
        LocalTime startTime = LocalTime.parse(timeslotTexts[0], timeFormatter);
        LocalTime endTime = LocalTime.parse(timeslotTexts[1], timeFormatter);

        // capacity check
        int available = computeAvailableSlots(schedule, startTime);
        if (available <= 0) {
            frame.showMessage("No available slots.");
            return;
        }

        // purpose cgheck
        String purpose = frame.getPurposeDropdownText();
        if (purpose == null) {
            frame.showMessage("Please select a purpose");
            return;
        }

        // day select check
        String day = frame.getDayDropdownText();
        if (day == null) {
            frame.showMessage("Please select a day");
            return;
        }

        // other values needed for parsing
        String residentID = frame.getResidentID();
        String doctorID = schedule.getDoctorID();
        LocalDate date = schedule.getDate();

        // confirm if user wants to continue
        if (!frame.showConfirmPrompt("Are you sure you want to book appointment?"))
            return;


        // add new appointment
        Appointment newAppointment = appointmentManager.createAppointment(
                date,
                residentID,
                doctorID,
                purpose,
                startTime,
                endTime
        );

        // make request and send to server
        String xmlRequest = xmlRequestHandler
                .buildCreateAppointmentRequest(newAppointment);
        connection.send(xmlRequest);
        String response = connection.receive();

        if (xmlResponseHandler.isSuccess(response)) {
            frame.showMessage("Appointment successfully booked!");
            schedule.getAppointments().add(newAppointment); // update table immediately
            populateTable();
        } else {
            frame.showMessage("Failed to book appointment. Try again.");
        }


    }
}
