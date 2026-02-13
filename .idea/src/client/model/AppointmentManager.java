package client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.LocalDate;

public class AppointmentManager {
    private List<Appointment> appointments;

    public AppointmentManager() {
        this.appointments = new ArrayList<>();
    }


    public void addAppointment(Appointment appointment) {

        if (findAppointmentById(appointment.getAppointmentID()).isEmpty()) {
            appointments.add(appointment);
        } else {
            System.out.println("Error: Appointment ID already exists.");
        }
    }


    public Optional<Appointment> findAppointmentById(String id) {
        return appointments.stream()
                .filter(a -> a.getAppointmentID().equals(id))
                .findFirst();
    }


    public List<Appointment> getAppointmentsByDoctor(String doctorID) {
        return appointments.stream()
                .filter(a -> a.getDoctorID().equals(doctorID))
                .collect(Collectors.toList());
    }


    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        return appointments.stream()
                .filter(a -> a.getDate().equals(date))
                .collect(Collectors.toList());
    }


    public boolean removeAppointment(String id) {
        return appointments.removeIf(a -> a.getAppointmentID().equals(id));
    }


    public List<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments); // Return a copy for safety
    }
}