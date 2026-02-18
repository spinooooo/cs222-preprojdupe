package server.repo;

import model.Appointment;
import server.XMLDataProcessingHandler;
import java.util.List;
import java.util.Optional;

public class AppointmentRepo {
    private XMLDataProcessingHandler xmlManager;

    public void AppointmentRepo(XMLDataProcessingHandler xmlManager){
        this.xmlManager = xmlManager;
    }

    public List<Appointment> getAppointments(){
        return xmlManager.loadAppointments();
    }

    public Optional<Appointment> getAppointmentById(String id){
        return getAppointments()
                .stream()
                .filter(a -> a.getAppointmentID().equals(id))
                .findFirst();
    }

    public void save(Appointment appointment){
        List<Appointment> appointments = getAppointments();
        appointments.add(appointment);
        xmlManager.saveAppointments(appointments);
    }

    public void update(Appointment updated){
        List<Appointment> appointments = getAppointments();

        for(int i = 0; i < appointments.size(); i++){
            if(appointments.get(i).getAppointmentID().equals(updated.getAppointmentID())){
                appointments.set(i, updated);
                break;
            }
        }

        xmlManager.saveAppointments(appointments);
    }

    public void delete(String id){
        List<Appointment> appointments = getAppointments();
        appointments.removeIf(a -> a.getAppointmentID().equals(id));
        xmlManager.saveAppointments(appointments);
    }

    public boolean slotTaken(String doctorId, String date, String time){

        return getAppointments().stream()
                .anyMatch(a ->
                        a.getDoctorID().equals(doctorId) &&
                                a.getDate().toString().equals(date) &&
                                a.getStartTime().toString().equals(time) &&
                                !a.isCancelled()
                );
    }
}

