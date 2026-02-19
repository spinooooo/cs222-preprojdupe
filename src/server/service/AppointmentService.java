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

    public AppointmentService(AppointmentRepo repository,
                              ServerLogger logger){
        this.repository = repository;
        this.logger = logger;
    }

    public AppointmentService() {
        this.repository = null;
        this.logger = null;
        this.bookingLock = null;
    }

    // CREATE with concurrency protection
    public boolean bookAppointment(String residentId,
                                   String doctorId,
                                   String date,
                                   String startTime,
                                   String endTime,
                                   String purpose) {

        synchronized (bookingLock) {

            if (repository.slotTaken(doctorId, date, startTime)) {

                logger.log(
                        residentId,
                        "BOOK_APPOINTMENT_FAILED",
                        doctorId + " " + date + " " + startTime
                );

                return false;
            }

            LocalDate parsedDate = LocalDate.parse(date);
            LocalTime parsedStart = LocalTime.parse(startTime);
            LocalTime parsedEnd = LocalTime.parse(endTime);

            Appointment appointment = new Appointment(
                    UUID.randomUUID().toString(),
                    parsedDate,
                    doctorId,
                    residentId,
                    purpose,
                    parsedStart,
                    parsedEnd
            );

            repository.save(appointment);

            logger.log(
                    residentId,
                    "BOOK_APPOINTMENT_SUCCESS",
                    appointment.getAppointmentID()
            );

            return true;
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
