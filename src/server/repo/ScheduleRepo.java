package server.repo;

import model.Schedule;
import server.XMLDataProcessingHandler;
import java.util.List;

public class ScheduleRepo {
    private XMLDataProcessingHandler xmlManager;

    public ScheduleRepo(XMLDataProcessingHandler xmlManager) {
        this.xmlManager = xmlManager;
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

    public boolean exists(String doctorId, String date, String time) {
        return getSchedules()
                .stream()
                .anyMatch(s ->
                        s.getScheduleID().equals(doctorId) &&
                                s.getDate().equals(date)
                );
    }
}
