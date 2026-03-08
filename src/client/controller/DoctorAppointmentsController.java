package client.controller;

import client.connection.ClientConnection;
import client.modelmanager.AppointmentManager;
import client.view.MainFrameDoctor;
import client.xml.XMLRequestHandler;
import client.xml.XMLResponseHandler;
import client.model.Appointment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class DoctorAppointmentsController {

    private final MainFrameDoctor view;
    private final ClientConnection connection;
    private final XMLRequestHandler requestHandler;
    private final XMLResponseHandler responseHandler;
    private final AppointmentManager appointmentManager;

    public DoctorAppointmentsController(MainFrameDoctor view, ClientConnection connection) {
        this.view = view;
        this.connection = connection;
        this.requestHandler = new XMLRequestHandler();
        this.responseHandler = new XMLResponseHandler();
        this.appointmentManager = new AppointmentManager();

        fetchDoctorAssignedAppointments();
        initializeListeners();
        populateTable();
    }

    private void initializeListeners() {
        view.getRefreshAppointmentsButton()
                .addActionListener(e -> fetchDoctorAssignedAppointments());

        view.getAppointmentMonthComboBox()
                .addActionListener(e -> populateTable());
    }

    private void populateTable() {

        YearMonth selectedMonth =
                (YearMonth) view
                        .getAppointmentMonthComboBox()
                        .getSelectedItem();

        DefaultTableModel model =
                view.getDoctorAppointmentsModel();

        model.setRowCount(0);

        List<Appointment> appointments =
                appointmentManager.getDoctorBookedAppointments();

        for (Appointment appointment : appointments) {
            LocalDate date = appointment.getDate();

            if (!YearMonth.from(date).equals(selectedMonth))
                continue;

            // Add the Purpose (serviceType) to the row
            model.addRow(new Object[]{
                    appointment.getAppointmentID(),
                    date,
                    appointment.getStartTime() + " - " + appointment.getEndTime(),
                    appointment.getResidentID(), // Show who is coming
                    appointment.getServiceType()  // THE PURPOSE OF VISIT
            });
        }
    }

    public void fetchDoctorAssignedAppointments() {
        try {
            if (!connection.connect()) {
                JOptionPane.showMessageDialog(view, "Could not connect to server");
                return;
            }

            String request = requestHandler.buildGetDoctorBookedAppointmentsRequest(view.getDoctorId());
            connection.send(request);
            String response = connection.receive();
            appointmentManager.setDoctorBookedAppointments(
                    responseHandler.parseListOfAppointments(response));

            populateTable();
        } finally {
            connection.disconnect();
        }
    }
}






