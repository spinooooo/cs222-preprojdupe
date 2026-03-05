package server.service;

import model.Appointment;
import server.*;
import server.repo.AppointmentRepo;

import java.util.List;

public class AppointmentService {
    private AppointmentRepo repository;
    private ServerLogger logger;

    // SINGLE LOCK for booking
    private Object bookingLock = new Object();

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
    public boolean cancelAppointment(String appointmentId) {
        synchronized (bookingLock) {
            // 1. Check if the appointment exists in your local repository/DB
            var apptOpt = repository.getAppointmentById(appointmentId);
            if (apptOpt.isEmpty()) return false;

            Appointment appt = apptOpt.get();

            appt.setIsTaken(false);
            appt.setServiceType("Available");
            appt.setResidentID("");

            // 2. Update local state
            repository.update(appt);

            // 3. FIX: Update the XML (appointments.xml)
            // We call the method that resets 'isTaken' to false and clears 'residentId'
            XMLDataProcessingHandler xmlHandler = new XMLDataProcessingHandler();
            boolean xmlUpdated = xmlHandler.cancelAndRestoreSlot(appointmentId);

            if (xmlUpdated) {
                logger.log(appt.getResidentID(), "CANCEL_APPOINTMENT_SUCCESS", appointmentId);
                return true;
            } else {
                // Log a warning if the XML didn't update, but the repo did
                System.err.println("Warning: Appt cancelled in repo but XML update failed for ID: " + appointmentId);
                return false;
            }
        }
    }

    public boolean deleteAppointmentSchedule(String appointmentId) {
        synchronized (bookingLock) {
            var apptOpt = repository.getAppointmentById(appointmentId);

            if (apptOpt.isEmpty()) return false;

            Appointment appt = apptOpt.get();

            // 1. Remove from local repo/database
            repository.delete(appointmentId);

            // 2. FIX: Reset the slot in appointments.xml
            // This makes the time slot available for others to book again
            XMLDataProcessingHandler xmlHandler = new XMLDataProcessingHandler();
            boolean success = xmlHandler.cancelAndRestoreSlot(appointmentId);

            if (success) {
                return true;
            }
            return false;
        }
    }

    public boolean createAppointmentSchedule(String date, String doctorName, String docID, String startTime, String endTime) {
        synchronized (bookingLock) {
            try {
                Appointment appt = new Appointment(
                        IdGenerator.generateAppointmentId(),
                        DateParser.parse(date),
                        docID,
                        doctorName,
                        TimeParser.parse(startTime),
                        TimeParser.parse(endTime)
                );
                repository.save(appt);
                logger.log(docID, "CREATE_SCHEDULE_APPOINTMENT_SUCCESS", appt.getAppointmentID());

                return true;
            } catch (Exception e) {
                System.err.println("Error during creating appointment schedule for doctor: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        }
    }

    public String getLastAppointmentId() {
        return getAllAppointments().stream().map(Appointment::getAppointmentID).max(String::compareTo).orElse(null);
    }



}
