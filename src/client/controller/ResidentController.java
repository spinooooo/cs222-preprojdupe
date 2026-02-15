package client.controller;

import client.connection.ClientConnection;
import client.view.MainFrameClient;

public class ResidentController {

    ClientConnection connection;

    public ResidentController(MainFrameClient view) {

        connection = new ClientConnection("localhost", 6767);

        new BookAppointmentController(view,connection);
        new ShowAppointmentsController(view,connection);
    }

}
