package client.modelmanager;

import model.Appointment;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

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
                                         String doctorID, String doctorName, String serviceType, LocalTime start, LocalTime end) {
        String appointmentID = generateAppointmentID();
        return new Appointment(
                appointmentID,
                date,
                residentID,
                doctorID,
                doctorName, // Pass doctorName here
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
        // Accept a flexible set of key names and value types (String or LocalDate/LocalTime)
        try {
            // appointment ID (optional); if missing, generate one
            Object idObj = firstPresent(data, "appointmentID", "id");
            String id = idObj == null ? null : String.valueOf(idObj);
            if (id == null || id.trim().isEmpty()) {
                id = generateAppointmentID();
            }

            // resident ID
            Object resObj = firstPresent(data, "residentID", "residentId", "resident");
            if (resObj == null) return false;
            String residentID = String.valueOf(resObj);

            // doctor ID
            Object docObj = firstPresent(data, "doctorID", "doctorId", "doctor");
            if (docObj == null) return false;
            String doctorID = String.valueOf(docObj);

            // date
            Object dateObj = firstPresent(data, "date");
            if (dateObj == null) return false;
            LocalDate date;
            if (dateObj instanceof LocalDate) {
                date = (LocalDate) dateObj;
            } else {
                date = LocalDate.parse(String.valueOf(dateObj));
            }

            // start time
            Object startObj = firstPresent(data, "startTime", "start");
            if (startObj == null) return false;
            LocalTime startTime;
            if (startObj instanceof LocalTime) {
                startTime = (LocalTime) startObj;
            } else {
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");
                startTime = LocalTime.parse(String.valueOf(startObj), timeFormatter);
            }

            // end time
            Object endObj = firstPresent(data, "endTime", "end");
            if (endObj == null) return false;
            LocalTime endTime;
            if (endObj instanceof LocalTime) {
                endTime = (LocalTime) endObj;
            } else {
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");
                endTime = LocalTime.parse(String.valueOf(endObj), timeFormatter);
            }

            // service / purpose
            Object purposeObj = firstPresent(data, "serviceType", "purpose", "service");
            String serviceType = purposeObj == null ? "" : String.valueOf(purposeObj);

            // Build the appointment using the correct constructor parameter order
            Appointment appt = new Appointment(id, date, residentID, doctorID, doctorID, serviceType, startTime, endTime);

            // Add appointment (existing addAppointment handles duplicate id check)
            this.addAppointment(appt);

            // Verify it was added
            return findAppointmentById(id).isPresent();

        } catch (DateTimeParseException dtpe) {
            // invalid date/time format
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // Add this method to handle the (String id, Map data) call from the Controller
    public boolean removeAppointment(String id, java.util.Map<String, Object> data) {
        // We can use the 'id' directly to remove the appointment
        boolean removed = appointments.removeIf(a -> a.getAppointmentID().equals(id));

        // You can also use the 'data' map if you need to log a reason or status
        if (removed) {
            System.out.println("Appointment " + id + " removed. Reason: " + data.getOrDefault("status", "No reason provided"));
        }

        return removed;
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

    // helper to get the first non-null value for a list of possible keys
    private static Object firstPresent(java.util.Map<String, Object> data, String... keys) {
        for (String k : keys) {
            if (data.containsKey(k)) {
                Object v = data.get(k);
                if (v != null) return v;
            }
        }
        return null;
    }
}