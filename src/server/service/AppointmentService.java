package server.service;

import model.Appointment;
import server.ServerLogger;
import server.repo.AppointmentRepo;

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
                                   String time){

        synchronized(bookingLock){

            if(repository.slotTaken(doctorId, date, time)){

                logger.log(
                        residentId,
                        "BOOK_APPOINTMENT_FAILED",
                        doctorId + " " + date + " " + time
                );

                return false;
            }

            Appointment appointment = new Appointment(
                    UUID.randomUUID().toString(),
                    residentId,
                    doctorId,
                    date,
                    time,
                    "BOOKED"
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
    public boolean cancelAppointment(String appointmentId){

        var apptOpt = repository.getAppointmentById(appointmentId);

        if(apptOpt.isEmpty())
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

    // DELETE (Admin use)
    public void deleteAppointment(String id){
        repository.delete(id);

        logger.log(
                "ADMIN",
                "DELETE_APPOINTMENT",
                id
        );
    }
}
