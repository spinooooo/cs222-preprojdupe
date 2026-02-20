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
                                   String startTime, String endTime, String purpose, String scheduleId) {
        synchronized (bookingLock) {
            try {
                // 1. First, try to mark the schedule as taken in the XML
                // This prevents two people from grabbing the same scheduleId at once
                XMLDataProcessingHandler xmlHandler = new XMLDataProcessingHandler();
                boolean slotSecured = xmlHandler.processBooking(residentId, doctorName, date, startTime, endTime, purpose, scheduleId);

                if (!slotSecured) {
                    return false; // Slot was already taken or scheduleId was invalid
                }

                // 2. Now that the slot is secured, create the formal Appointment object for the repo
                java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("H:mm");
                LocalDate parsedDate = LocalDate.parse(date);
                LocalTime parsedStart = LocalTime.parse(startTime, timeFormatter);
                LocalTime parsedEnd = LocalTime.parse(endTime, timeFormatter);

                model.Appointment appt = new model.Appointment(
                        "A-" + System.currentTimeMillis(), // Matches the ID style in your XML handler
                        parsedDate,
                        residentId,
                        "N/A",
                        doctorName,
                        purpose,
                        parsedStart,
                        parsedEnd
                );

                appt.setIsTaken(true);
                repository.save(appt);

                logger.log(residentId, "BOOK_APPOINTMENT_SUCCESS", appt.getAppointmentID());
                return true;

            } catch (Exception e) {
                System.err.println("[AppointmentService] Booking Error: " + e.getMessage());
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

            var apptOpt = repository.getAppointmentById(appointmentId);

            if (apptOpt.isEmpty())
                return false;

            Appointment appt = apptOpt.get();
            appt.setCancelled(true);

            repository.update(appt);

            // Free up the schedule slot
            freeScheduleSlot(appt);

            logger.log(
                    appt.getResidentID(),
                    "CANCEL_APPOINTMENT",
                    appointmentId
            );

            return true;
        }
    }


    // DELETE (Admin use)
    public boolean deleteAppointment(String residentId, String appointmentId) {

        synchronized (bookingLock) {

            var apptOpt = repository.getAppointmentById(appointmentId);

            if (apptOpt.isEmpty())
                return false;

            Appointment appt = apptOpt.get();

            // Security check: resident must own the appointment
            if (!appt.getResidentID().equals(residentId))
                return false;

            repository.delete(appointmentId);

            // Free up the schedule slot
            freeScheduleSlot(appt);

            logger.log(
                    residentId,
                    "DELETE_APPOINTMENT",
                    appointmentId
            );

            return true;
        }
    }

    // Helper method to free up a schedule slot when an appointment is cancelled or deleted
    private void freeScheduleSlot(Appointment appt) {
        try {
            // Find the schedule that matches this appointment's doctor and date
            var matchingSchedules = scheduleService.getAllSchedules().stream()
                    .filter(s -> s.getDoctorID().equals(appt.getDoctorID()) &&
                            s.getDate().equals(appt.getDate()) &&
                            s.getAppointments().contains(appt))
                    .toList();

            if (!matchingSchedules.isEmpty()) {
                var schedule = matchingSchedules.get(0);
                // Remove appointment from schedule and mark as not taken if no more appointments
                schedule.getAppointments().remove(appt);
                if (schedule.getAppointments().isEmpty()) {
                    // If no more appointments, mark the schedule as free
                    new XMLDataProcessingHandler().updateScheduleTaken(schedule.getScheduleID(), false);
                    System.out.println("Freed schedule slot: " + schedule.getScheduleID());
                }
            }
        } catch (Exception e) {
            System.err.println("Error freeing schedule slot: " + e.getMessage());
            // Don't fail the appointment deletion if schedule update fails
        }
    }

}
