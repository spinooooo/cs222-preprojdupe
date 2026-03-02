package server.service;

import model.Appointment;
import server.ServerLogger;
import server.XMLDataProcessingHandler;
import server.repo.AppointmentRepo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class AppointmentService {
    private AppointmentRepo repository;
    private ServerLogger logger;
    private ScheduleService scheduleService;

    // SINGLE LOCK for booking
    private Object bookingLock = new Object();

    public AppointmentService() {
        this.repository = new AppointmentRepo();
        this.logger = ServerLogger.getInstance();
        this.scheduleService = new ScheduleService();
    }

    // CREATE with concurrency protection
    public boolean bookAppointment(String residentId, String doctorName, String date,
                                   String startTime, String endTime, String purpose, String appointmentId) {
        synchronized (bookingLock) {
            try {
                // 1. Use the existing handler
                XMLDataProcessingHandler xmlHandler = new XMLDataProcessingHandler();

                // 2. Process the booking using the Appointment ID (the slot's ID)
                // We pass the appointmentId, residentId, and purpose to update the XML record
                boolean slotSecured = xmlHandler.processBooking(appointmentId, residentId, purpose);

                if (!slotSecured) {
                    System.out.println("Booking failed: Slot " + appointmentId + " is no longer available.");
                    return false;
                }

                // 3. Create the local Appointment object to match what is now in the XML
                // Use the same appointmentId so the database and XML stay perfectly synced
                java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("H:mm");

                // Note: We use the appointmentId passed from the UI as the ID
                model.Appointment appt = new model.Appointment(
                        appointmentId,
                        LocalDate.parse(date),
                        residentId,
                        "", // doctorID (can be added if you have it, otherwise leave blank or fetch from XML)
                        doctorName,
                        purpose,
                        LocalTime.parse(startTime), // LocalTime.parse is usually fine with ISO format
                        LocalTime.parse(endTime)
                );

                // 4. Save to your repository and log
                repository.save(appt);
                logger.log(residentId, "BOOK_APPOINTMENT_SUCCESS", appt.getAppointmentID());

                return true;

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

            // 2. Update local state
            appt.setCancelled(true);
            repository.update(appt);

            // 3. FIX: Update the XML (healthcenter.xml)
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

    // DELETE (Admin use)
    // DELETE the ScheduleService variable at the top of the class
// private ScheduleService scheduleService;

    public boolean deleteAppointment(String residentId, String appointmentId) {
        synchronized (bookingLock) {
            var apptOpt = repository.getAppointmentById(appointmentId);

            if (apptOpt.isEmpty()) return false;

            Appointment appt = apptOpt.get();

            // Security check
            if (!appt.getResidentID().equals(residentId)) return false;

            // 1. Remove from local repo/database
            repository.delete(appointmentId);

            // 2. FIX: Reset the slot in healthcenter.xml
            // This makes the time slot available for others to book again
            XMLDataProcessingHandler xmlHandler = new XMLDataProcessingHandler();
            boolean success = xmlHandler.cancelAndRestoreSlot(appointmentId);

            if (success) {
                logger.log(residentId, "DELETE_APPOINTMENT_SUCCESS", appointmentId);
                return true;
            }
            return false;
        }
    }



}
