package client.controller;

import client.connection.ClientConnection;
import client.model.Appointment;
import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import client.view.MainFrameClient;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class ShowAppointmentsController {
    MainFrameClient frame;
    ClientConnection connection;
    XMLRequestHandler xmlHandler;
    XMLResponseHandler xmlResponseHandler;

    public ShowAppointmentsController(MainFrameClient frame, ClientConnection connection) {
        this.frame = frame;
        this.connection = connection;
        xmlHandler = new XMLRequestHandler();
        xmlResponseHandler = new XMLResponseHandler();

        populateAppointments();
        initListeners();

    }

    private void populateAppointments() {
        DefaultTableModel model = frame.getAppointmentsTableModel();
        model.setRowCount(0);

        String request = xmlHandler.getResidentAppointments(frame.getResidentID());
        connection.send(request);
        String response = connection.receive();
        // TODO: fix XMLResponseHandler
        List<Appointment> appointmentList = xmlResponseHandler.getResidentAppointments(response);

        for (Appointment appointment : appointmentList) {

            String status;
            if (appointment.isCancelled()) {
                status = "Cancelled";
            } else {
                status = appointment.getStatus();
            }

            model.addRow(new Object[]{
                    appointment.getAppointmentID(),
                    appointment.getDate(),
                    appointment.getStartTime() + " - " + appointment.getEndTime(),
                    appointment.getDoctorID(), // change this so it displays doctor name and specialty
                    appointment.getServiceType(),
                    status
            });
        }

    }

    private void initListeners() {

    }
}
