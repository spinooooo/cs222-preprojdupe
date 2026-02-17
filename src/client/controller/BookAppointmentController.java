package client.controller;

import client.connection.ClientConnection;
import client.model.Appointment;
import client.modelmanager.AppointmentManager;
import client.model.Schedule;
import client.modelmanager.ScheduleManager;
import client.view.MainFrameClient;
import client.xml.XMLRequestBuilder;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class BookAppointmentController {
    MainFrameClient frame;
    AppointmentManager appointmentManager;
    ScheduleManager scheduleManager;
    ClientConnection connection;
    XMLRequestBuilder xmlRequestBuilder;
    List<Schedule> schedulesList;

    public BookAppointmentController(MainFrameClient frame, ClientConnection connection) {
        this.frame = frame;
        this.connection = connection;

        appointmentManager = new AppointmentManager();
        scheduleManager = new ScheduleManager();
        xmlRequestBuilder = new XMLRequestBuilder();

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
        LocalTime selectedStart = LocalTime.parse(parts[0]);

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
        String[] timeslotTexts = frame.getTimeslotDropdownText().split("-"); // string format here is 13:00-14:00
        if (timeslotTexts == null) {
            frame.showMessage("Please select a timeslot");
            return;
        }
        LocalTime startTime = LocalTime.parse(timeslotTexts[0]);
        LocalTime endTime = LocalTime.parse(timeslotTexts[1]);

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
        String xmlRequest = xmlRequestBuilder
                .buildCreateAppointmentRequest(newAppointment);
        connection.send(xmlRequest);


    }
}
