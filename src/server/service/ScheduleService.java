package server.service;

import model.Schedule;
import model.Appointment;
import server.repo.ScheduleRepo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScheduleService {
    private ScheduleRepo repository;

    public ScheduleService(){
        this.repository = null;
    }

    public ScheduleService(ScheduleRepo repository) {
        this.repository = repository;
    }

    public Schedule addSchedule(String doctorId, String date, String time) {

        String scheduleId = "s-" + (repository.getSchedules().size() + 1);


        if (repository.exists(doctorId, date)) {
            return null;
        }


        LocalDate localDate = LocalDate.parse(date);

        Schedule schedule = new Schedule(
                scheduleId,
                doctorId,
                localDate,
                new ArrayList<Appointment>()
        );

        repository.save(schedule);
        return schedule;
    }

    public void deleteByDoctorAndDate(String doctorId, String date) {
        repository.deleteByDoctorAndDate(doctorId, date);
    }

    public List<Schedule> getAllSchedules() {
        return repository.getSchedules();
    }

    public void deleteSchedule(String id) {
        repository.delete(id);
    }
}