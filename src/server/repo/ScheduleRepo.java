package server.repo;

import model.Schedule;
import server.XMLDataProcessingHandler;
import java.util.List;

public class ScheduleRepo {
    private XMLDataProcessingHandler xmlManager;

    public ScheduleRepo() {
        this.xmlManager = new XMLDataProcessingHandler();
    }

    public List<Schedule> getSchedules() {
        return xmlManager.loadSchedules();
    }

    public void save(Schedule schedule) {
        List<Schedule> schedules = getSchedules();
        schedules.add(schedule);
        xmlManager.saveSchedules(schedules);
    }

    public void delete(String id) {
        List<Schedule> schedules = getSchedules();
        schedules.removeIf(s -> s.getScheduleID().equals(id));
        xmlManager.saveSchedules(schedules);
    }

    public boolean exists(String doctorId, String date) {
        return getSchedules()
                .stream()
                .anyMatch(s ->
                        s.getDoctorID().equals(doctorId) &&
                                s.getDate().toString().equals(date)
                );
    }

    public void deleteByDoctorAndMonth(String doctorId, int year, int month) {
        List<Schedule> schedules = getSchedules();

        schedules.removeIf(s ->
                s.getDoctorID().equals(doctorId) &&
                        s.getDate().getYear() == year &&
                        s.getDate().getMonthValue() == month
        );

        xmlManager.saveSchedules(schedules);
    }

}
