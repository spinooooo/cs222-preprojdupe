package client.controller;

import client.view.MainFrameClient;

public class ShowAppointmentsController {
    MainFrameClient frame;
    String residentID;

    public ShowAppointmentsController(MainFrameClient frame, String residentID) {
        this.frame = frame;
        this.residentID = residentID;

    }

    private void populateAppointments() {

    }
}
