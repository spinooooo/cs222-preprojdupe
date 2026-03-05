package client.modelmanager;

import model.Appointment;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

// this is being used by both BookAppointments and ShowAppointments
public class AppointmentManager {
    private List<Appointment> residentAvailableAppointments; // for BookAppointmentController
    private List<Appointment> residentBookedAppointments; // for ShowAppointmentController
    private List<Appointment> doctorBookedAppointments; // for DoctorAppointmentController
    private List<Appointment> doctorScheduledAppointments; // for DoctorScheduleController

    public AppointmentManager() {
        this.residentAvailableAppointments = new ArrayList<>();
        this.residentBookedAppointments = new ArrayList<>();
        this.doctorBookedAppointments = new ArrayList<>();
        this.doctorScheduledAppointments = new ArrayList<>();
    }

    public List<Appointment> getAppointmentsByDayAndTimeslot(String day, LocalTime start, LocalTime end) {
        return residentAvailableAppointments.stream()
                .filter(a ->
                        a.getDate()
                                .getDayOfWeek()
                                .name()
                                .equalsIgnoreCase(day))
                .filter(a ->
                        a.getStartTime().equals(start)
                        && a.getEndTime().equals(end))
                .collect(Collectors.toList());
    }

    public List<Appointment> filterResidentAppointment(String searchText, String selectedColumn, String statusFilter) {
        return residentBookedAppointments.stream()
                .filter(a -> {
                    if (statusFilter == null) return true;
                    return a.getStatus().equalsIgnoreCase(statusFilter);
                })
                .filter(a -> {
                    if (searchText == null || searchText.isEmpty()) return true;
                    String text = searchText.toLowerCase();

                    switch (selectedColumn) {
                        case "ID":
                            return a.getAppointmentID()
                                    .toLowerCase()
                                    .contains(text.toLowerCase());
                        case "Date":
                            return a.getDate()
                                    .toString()
                                    .toLowerCase()
                                    .contains(text.toLowerCase());
                        case "Time":
                            String time =
                                    a.getStartTime()
                                            .format(DateTimeFormatter.ofPattern("HH:mm"))
                                            + " - "
                                            + a.getEndTime()
                                            .format(DateTimeFormatter.ofPattern("HH:mm"));
                            return time.toLowerCase().contains(text);
                        case "Doctor":
                            return a.getDoctorName()
                                    .toLowerCase()
                                    .contains(text);
                        case "Service Type":
                            return a.getServiceType()
                                    .toLowerCase()
                                    .contains(text);
                        default:
                            return true;
                    }
                }).toList();
    }

    public void setResidentAvailableAppointments(List<Appointment> residentAvailableAppointments) {
        this.residentAvailableAppointments = residentAvailableAppointments;
    }

    public List<Appointment> getResidentAvailableAppointments() {
        return residentAvailableAppointments;
    }

    public void setResidentBookedAppointments(List<Appointment> residentBookedAppointments) {
        this.residentBookedAppointments = residentBookedAppointments;
    }

    public List<Appointment> getResidentBookedAppointments() {
        return residentBookedAppointments;
    }

    public List<Appointment> getDoctorBookedAppointments() {
        return doctorBookedAppointments;
    }

    public void setDoctorBookedAppointments(List<Appointment> doctorBookedAppointments) {
        this.doctorBookedAppointments = doctorBookedAppointments;
    }

    public List<Appointment> getDoctorScheduledAppointments() {
        return doctorScheduledAppointments;
    }

    public void setDoctorScheduledAppointments(List<Appointment> doctorScheduledAppointments) {
        this.doctorScheduledAppointments = doctorScheduledAppointments;
    }
}