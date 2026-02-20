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
                XMLDataProcessingHandler xmlHandler = new XMLDataProcessingHandler();

                // 1. Process the booking in the XML (This handles healthcenter.xml AND schedules.xml)
                boolean slotSecured = xmlHandler.processBooking(residentId, doctorName, date, startTime, endTime, purpose, scheduleId);

                if (!slotSecured) return false;

                // 2. Create the appointment object with the scheduleId linked
                java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("H:mm");
                model.Appointment appt = new model.Appointment(
                        "A-" + System.currentTimeMillis(),
                        LocalDate.parse(date),
                        residentId,
                        scheduleId, // Store scheduleId here! (formerly doctorID/N/A)
                        doctorName,
                        purpose,
                        LocalTime.parse(startTime, timeFormatter),
                        LocalTime.parse(endTime, timeFormatter)
                );

                repository.save(appt);
                logger.log(residentId, "BOOK_APPOINTMENT_SUCCESS", appt.getAppointmentID());
                return true;

            } catch (Exception e) {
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
            if (apptOpt.isEmpty()) return false;

            Appointment appt = apptOpt.get();
            appt.setCancelled(true);
            repository.update(appt);

            // NEW LOGIC: Use the stored scheduleId to free the slot in schedules.xml
            XMLDataProcessingHandler xmlHandler = new XMLDataProcessingHandler();
            xmlHandler.updateScheduleTaken(appt.getDoctorID(), false); // We stored scheduleId in the doctorID field

            logger.log(appt.getResidentID(), "CANCEL_APPOINTMENT", appointmentId);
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
