package server.repo;

import model.Appointment;
import server.XMLDataProcessingHandler;
import java.util.List;
import java.util.Optional;

public class AppointmentRepo {
    private XMLDataProcessingHandler xmlManager;

    public AppointmentRepo(){
        this.xmlManager = new XMLDataProcessingHandler();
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

    public boolean update(String appointmentID, String residentID, String serviceType){
        List<Appointment> appointments = getAppointments();

        for(int i = 0; i < appointments.size(); i++){
            if(appointments.get(i).getAppointmentID().equals(appointmentID)){
                Appointment appointment = appointments.get(i);
                appointment.setResidentID(residentID);
                appointment.setServiceType(serviceType);
                appointment.setIsTaken(true);
                xmlManager.saveAppointments(appointments);
                return true;
            }
        }
        return false;

    }

    public void delete(String id){
        List<Appointment> appointments = getAppointments();
        appointments.removeIf(a -> a.getAppointmentID().equals(id));
        xmlManager.saveAppointments(appointments);
    }
}

