package client.modelmanager;

import model.Appointment;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import java.time.LocalDate;

public class AppointmentManager {
    private List<Appointment> appointments;

    public AppointmentManager() {
        this.appointments = new ArrayList<>();
    }


    private String generateAppointmentID() {
        Random rand = new Random();
        String appointmentID;
        boolean unique = false;

        do {
            int randomNum = rand.nextInt(90000);
            appointmentID = "a-" + randomNum; // a–99999

            String finalAppointmentID = appointmentID;
            unique = appointments.stream()
                    .noneMatch(a -> a.getAppointmentID().equals(finalAppointmentID));
        } while (!unique);

        return appointmentID;
    }

    public Appointment createAppointment(LocalDate date, String residentID,
                                         String doctorID, String serviceType, LocalTime start, LocalTime end) {
        String appointmentID = generateAppointmentID();
        return new Appointment(
                appointmentID,
                date,
                residentID,
                doctorID,
                serviceType,
                start,
                end
        );
    }

    public void addAppointment(Appointment appointment) {

        if (findAppointmentById(appointment.getAppointmentID()).isEmpty()) {
            appointments.add(appointment);
        } else {
            System.out.println("Error: Appointment ID already exists.");
        }
    }
    public boolean addAppointment(java.util.Map<String, Object> data) {
        try {
            String id = String.valueOf(data.get("appointmentID"));
            String residentID = String.valueOf(data.get("residentID"));
            String doctorID = String.valueOf(data.get("doctorID"));

            Appointment appt = new Appointment(UUID.randomUUID().toString(), residentId, doctorId, date, time, "BOOKED");
            appt.setAppointmentID(id);
            appt.setResidentID(residentID);
            appt.setDoctorID(doctorID);

            this.addAppointment(appt);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    public Optional<Appointment> findAppointmentById(String id) {
        return appointments.stream().filter(a -> a.getAppointmentID().equals(id)).findFirst();
    }


    public List<Appointment> getAppointmentsByDoctor(String doctorID) {
        return appointments.stream().filter(a -> a.getDoctorID().equals(doctorID)).collect(Collectors.toList());
    }


    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        return appointments.stream().filter(a -> a.getDate().equals(date)).collect(Collectors.toList());
    }


    public boolean removeAppointment(String id) {
        return appointments.removeIf(a -> a.getAppointmentID().equals(id));
    }
    public boolean removeAppointment(java.util.Map<String, Object> data) {
        Object idObj = data.get("appointmentID");
        if (idObj == null) return false;

        String id = String.valueOf(idObj);
        return removeAppointment(id); // Call the original method
    }


    public List<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments);
    }
}