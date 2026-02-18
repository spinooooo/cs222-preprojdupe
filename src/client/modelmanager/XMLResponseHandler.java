package client.modelmanager;

import model.Appointment;

import java.util.ArrayList;
import java.util.List;

public class XMLResponseHandler {
    public List<Appointment> getResidentAppointments(String xmlResponse) {
        List<Appointment> appointments = new ArrayList<>();

        return appointments;
    }

    public boolean isSuccess(String xmlResponse) {
        return xmlResponse != null && xmlResponse.contains("success");
    }
}
