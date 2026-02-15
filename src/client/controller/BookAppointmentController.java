package client.controller;

import client.connection.ClientConnection;
import client.model.Appointment;
import client.modelmanager.AppointmentManager;
import client.model.Schedule;
import client.modelmanager.ScheduleManager;
import client.view.MainFrameClient;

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
    List<Schedule> schedulesList;

    public BookAppointmentController(MainFrameClient frame, ClientConnection connection) {
        this.frame = frame;
        this.connection = connection;

        appointmentManager = new AppointmentManager();
        scheduleManager = new ScheduleManager();

        schedulesList = scheduleManager.getAllSchedules();

        populateTable();
        initListeners();
    }

    private void populateTable() {
        DefaultTableModel model = frame.getSchedulesTableModel();
        model.setRowCount(0);

        for (Schedule schedule : schedulesList) {

        }

    }
    private void initListeners() {
        frame.getDayDropdown().addActionListener(e -> {
            updateDay(); //TODO: update table contents
        });

        frame.getTimeslotDropdown().addActionListener(e -> {
            updateCapacities();//TODO: update table contents
        });

        frame.getSubmitBookingButton().addActionListener(e -> {
            Schedule schedule = getScheduleFromTable();

            //TODO: Input validations

            // get values for Appointment obj
            String purpose = frame.getPurposeDropdownText();
            String day = frame.getDayDropdownText();
            String[] timeslotTexts = frame.getTimeslotDropdownText().split("-"); // string format here is 13:00-14:00
            LocalTime startTime = LocalTime.parse(timeslotTexts[0]);
            LocalTime endTime = LocalTime.parse(timeslotTexts[1]);
            String residentID = frame.getResidentID();
            String doctorID = schedule.getDoctorID();
            LocalDate date = schedule.getDate();

            // add new appointment
            Appointment newAppointment = appointmentManager.createAppointment(
                    date,
                    residentID,
                    doctorID,
                    purpose,
                    startTime,
                    endTime
            );


            // TODO: XMLRequestBuilder to make a request to add newAppointment to server


        });
    }

    private Schedule getScheduleFromTable() {
        JTable schedTable = frame.getSchedulesTable();
        int selectedRow = schedTable.getSelectedRow();
        String schedID = (String) schedTable.getValueAt(selectedRow, 0);
        Optional<Schedule> schedule = scheduleManager.findScheduleById(schedID);
        return schedule.orElse(null);
    }
}
