package server.service;

import model.Appointment;
import server.ServerLogger;
import server.repo.AppointmentRepo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class AppointmentService {
    private AppointmentRepo repository;
    private ServerLogger logger;

    // SINGLE LOCK for booking
    private Object bookingLock = new Object();

    public AppointmentService() {
        this.repository = new AppointmentRepo();
        this.logger = ServerLogger.getInstance();
    }

    // CREATE with concurrency protection
    public boolean bookAppointment(String residentId, String doctorName, String date,
                                   String startTime, String endTime, String purpose, String scheduleId) {
        synchronized (bookingLock) {
            try {
                // Flexible 'H:mm' handles '9:00' and '09:00'
                java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("H:mm");

                LocalDate parsedDate = LocalDate.parse(date);
                LocalTime parsedStart = LocalTime.parse(startTime, timeFormatter);
                LocalTime parsedEnd = LocalTime.parse(endTime, timeFormatter);

                // We update the constructor to include both ID and Name.
                // Since this method receives 'doctorName', we use it for the name field.
                model.Appointment appt = new model.Appointment(
                        java.util.UUID.randomUUID().toString(),
                        parsedDate,
                        residentId,
                        "N/A",        // doctorID placeholder (Update if you have the ID available)
                        doctorName,   // doctorName correctly passed here
                        purpose,
                        parsedStart,
                        parsedEnd
                );

                appt.setIsTaken(true);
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

            if (apptOpt.isEmpty())
                return false;

            Appointment appt = apptOpt.get();
            appt.setCancelled(true);

            repository.update(appt);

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

            logger.log(
                    residentId,
                    "DELETE_APPOINTMENT",
                    appointmentId
            );

            return true;
        }
    }

}
