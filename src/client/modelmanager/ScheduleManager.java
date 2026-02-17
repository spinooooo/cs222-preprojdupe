package client.modelmanager;

import client.model.Schedule;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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


    public List<Schedule> getSchedulesByDay(String day) {

        if (day == null || day.isBlank()) {
            return getAllSchedules();
        }

        DayOfWeek selectedDay;

        try {
            selectedDay = DayOfWeek.valueOf(day.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid day format: " + day);
            return new ArrayList<>();
        }

        return schedules.stream()
                .filter(schedule ->
                        schedule.getDate().getDayOfWeek().equals(selectedDay))
                .collect(Collectors.toList());
    }

    public Optional<Schedule> findScheduleById(String id) {
        return schedules.stream().filter(s -> s.getScheduleID().equals(id)).findFirst();
    }
    public String findScheduleById(java.util.Map<String, Object> data) {
        String id = String.valueOf(data.get("scheduleID"));
        Optional<Schedule> result = findScheduleById(id);

        return result.map(Schedule::getScheduleID).orElse("Schedule Not Found");
    }

    public List<Schedule> getAllSchedules() {
        return new ArrayList<>(schedules);
    }
}