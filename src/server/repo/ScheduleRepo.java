package server.repo;

import model.Schedule;
import server.XMLDataProcessingHandler;
import java.util.List;

public class ScheduleRepo {
    private XMLDataProcessingHandler xmlManager;
    private XMLDataProcessingHandler xmlHandler;

    public ScheduleRepo() {
        this.xmlManager = new XMLDataProcessingHandler();
        this.xmlHandler = new XMLDataProcessingHandler();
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

    public void markSlotAsTaken(String scheduleId) {
        // This calls the updateScheduleTaken method in your XML handler
        xmlHandler.updateScheduleTaken(scheduleId, true);
    }

    public void removeAppointmentFromSchedule(String appointmentId) {
        // This will now find the method in your XMLDataProcessingHandler
        String scheduleId = xmlHandler.findScheduleIdByAppointmentId(appointmentId);
        if (scheduleId != null) {
            xmlHandler.removeAppointmentFromSchedule(scheduleId, appointmentId);
        }
    }

}
