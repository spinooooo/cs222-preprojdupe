package client.modelmanager;

import client.model.Schedule;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ScheduleManager {
    private List<Schedule> schedules;

    public ScheduleManager() {

        this.schedules = new ArrayList<>();
    }

    public void addSchedule(Schedule schedule) {

        if (findScheduleById(schedule.getScheduleID()).isEmpty()) {
            schedules.add(schedule);
        } else {
            System.out.println("Error: Schedule ID already exists.");
        }
    }

    public Optional<Schedule> findScheduleById(String id) {
        return schedules.stream().filter(s -> s.getScheduleID().equals(id)).findFirst();
    }

    public List<Schedule> getAllSchedules() {
        return new ArrayList<>(schedules);
    }
}