package server.repo;

import model.Appointment;
import server.XMLDataProcessingHandler;

import java.util.List;
import java.util.Optional;

public class AppointmentRepo {
    private XMLDataProcessingHandler xmlManager;

    public void AppointmentRepository(XMLDataProcessingHandler xmlManager){
        this.xmlManager = xmlManager;
    }

    public List<Appointment> findAll(){
        return xmlManager.loadAppointments();
    }

    public Optional<Appointment> findById(String id){
        return findAll()
                .stream()
                .filter(a -> a.getAppointmentID().equals(id))
                .findFirst();
    }

    public void save(Appointment appointment){
        List<Appointment> appointments = findAll();
        appointments.add(appointment);
        xmlManager.saveAppointments(appointments);
    }

    public void update(Appointment updated){
        List<Appointment> appointments = findAll();

        for(int i = 0; i < appointments.size(); i++){
            if(appointments.get(i).getAppointmentID().equals(updated.getAppointmentID())){
                appointments.set(i, updated);
                break;
            }
        }

        xmlManager.saveAppointments(appointments);
    }

    public void delete(String id){
        List<Appointment> appointments = findAll();
        appointments.removeIf(a -> a.getAppointmentID().equals(id));
        xmlManager.saveAppointments(appointments);
    }

    public boolean slotTaken(String doctorId, String date, String time){

        return findAll().stream()
                .anyMatch(a ->
                        a.getDoctorID().equals(doctorId) &&
                                a.getDate().equals(date) &&
                                !a.getStatus().equals("CANCELLED")
                );
    }
}

