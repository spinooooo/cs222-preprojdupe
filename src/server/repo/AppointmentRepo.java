package server.repo;

import client.modelmanager.XMLRequestHandler;
import client.modelmanager.XMLResponseHandler;
import model.Appointment;
import server.XMLDataProcessingHandler;

import java.util.List;
import java.util.Optional;

public class AppointmentRepo {
    private XMLRequestHandler reqHandler;
    private XMLResponseHandler resHandler;

    public AppointmentRepo(XMLDataProcessingHandler xmlManager) {
        this.xmlManager = xmlManager;
    }

    public List<Appointment> findAll() {
        return resHandler.
    }

    public Optional<Appointment> findByID(String id) {
        return findAll().stream()
                .filter(a -> a.getAppointmentID()
                        .equals(id)).findFirst();
    }

    public void save (Appointment appointment) {
        List<Appointment> appointments = findAll();
        appointments.add(appointment);
        xmlManager.
    }

    public void update(Appointment update) {
        List<Appointment> appointments = findAll();
    }
}
