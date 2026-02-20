package server.service;

import model.Schedule;
import model.Appointment;
import server.repo.ScheduleRepo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScheduleService {

    private final ScheduleRepo repository;

    public ScheduleService() {
        this.repository = new ScheduleRepo();
    }

    public Schedule addSchedule(String doctorId, String date, String time) {

        if (repository.exists(doctorId, date)) {
            return null;
        }

        String scheduleId = "s-" + (repository.getSchedules().size() + 1);

        LocalDate localDate = LocalDate.parse(date);

        Schedule schedule = new Schedule(
                scheduleId,
                doctorId,
                localDate,
                new ArrayList<>()
        );

        repository.save(schedule);
        return schedule;
    }

    public void markSlotAsTaken(String scheduleId) {
        // This tells the repo to update the XML
        repository.markSlotAsTaken(scheduleId);
    }

    public void removeAppointmentFromSchedule(String appointmentId) {
        // Call the repository, NOT xmlHandler
        repository.removeAppointmentFromSchedule(appointmentId);
    }

    public void deleteByDoctorAndMonth(String doctorId, int year, int month) {
        repository.deleteByDoctorAndMonth(doctorId, year, month);
    }

    public List<Schedule> getAllSchedules() {
        return repository.getSchedules();
    }

    public void deleteSchedule(String id) {
        repository.delete(id);
    }
}