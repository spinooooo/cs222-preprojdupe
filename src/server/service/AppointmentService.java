package server.service;

import model.Appointment;
import server.*;
import server.repo.AppointmentRepo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AppointmentService {
    private AppointmentRepo repository = new AppointmentRepo();
    private ServerLogger logger = ServerLogger.getInstance();

    // THIS LINE FIXES THE RED ERROR IN YOUR SCREENSHOT
    private final Object bookingLock = new Object();

    public AppointmentService() {
        this.repository = new AppointmentRepo();
        this.logger = ServerLogger.getInstance();
    }

    // BOOK with concurrency protection
    public boolean bookAppointment(String appointmentId, String residentId, String serviceType) {
        synchronized (bookingLock) {
            try {
                boolean bookSuccess = repository.update(appointmentId, residentId, serviceType);
                if (bookSuccess) {
                    logger.log(residentId, "BOOK_APPOINTMENT_SUCCESS", appointmentId);
                    return true;
                } else {
                    logger.log(residentId, "BOOK_APPOINTMENT_FAIL", appointmentId);
                    return false;
                }
            } catch (Exception e) {
                System.err.println("Error during booking: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        }
    }

    // READ
    public List<Appointment> getAllAppointments(){
        return repository.getAppointments();
    }

    // UPDATE
    // Inside AppointmentService.java
    public boolean cancelAppointment(String appointmentId) {
        synchronized (bookingLock) {
            var apptOpt = repository.getAppointmentById(appointmentId);
            if (apptOpt.isPresent()) {
                Appointment appt = apptOpt.get();
                appt.setIsTaken(false);           // MUST be false
                appt.setResidentID("");           // MUST be empty
                appt.setServiceType("Available"); // Optional: reset purpose
                repository.update(appt);          // MUST save back to XML
                return true;
            }
            return false;
        }
    }

    public boolean createAppointmentSchedule(String date, String doctorName, String docID, String startTime, String endTime) {
        synchronized (bookingLock) {
            try {
                // Creates object using the 6-parameter constructor in your Model
                Appointment appt = new Appointment(
                        "APPT-" + System.currentTimeMillis(),
                        LocalDate.parse(date),
                        doctorName, // Change the order here
                        docID,      // Change the order here
                        LocalTime.parse(startTime),
                        LocalTime.parse(endTime)
                );

                repository.save(appt); // Repo handles the XML saving
                logger.log(docID, "CREATE_SCHEDULE_SUCCESS", appt.getAppointmentID());
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }
    }

    public boolean deleteAppointmentSchedule(String appointmentId) {
        synchronized (bookingLock) {
            var apptOpt = repository.getAppointmentById(appointmentId);
            if (apptOpt.isEmpty() || apptOpt.get().isTaken()) {
                return false; // Slot doesn't exist or is already booked
            }
            repository.delete(appointmentId); // Repo handles the XML removal
            return true;
        }
    }

    public String getLastAppointmentId() {
        return getAllAppointments().stream().map(Appointment::getAppointmentID).max(String::compareTo).orElse(null);
    }



}
