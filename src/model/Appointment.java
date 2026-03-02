package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Appointment {
    private String appointmentID;
    private String doctorID;
    private String residentID;
    private LocalDate date;
    private String serviceType;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean isCancelled;
    private boolean isTaken;
    private String doctorName;

    public Appointment(String id, LocalDate date, String residentID, String doctorID, String doctorName, String serviceType, LocalTime startTime, LocalTime endTime) {
        this.appointmentID = id;
        this.date = date;
        this.residentID = residentID;
        this.doctorName = doctorName;
        this.doctorID = doctorID;
        this.serviceType = serviceType;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getStatus() {
        if (isCancelled) {
            return "Cancelled";
        } else {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime dateTime = LocalDateTime.of(date, endTime);
            if (dateTime.isBefore(now)) {
                return "Completed";
            } else {
                return "Upcoming";
            }
        }

    }

    public void setAppointmentID(String appointmentID) {
        this.appointmentID = appointmentID;
    }

    public void setDoctorID(String doctorID) {
        this.doctorID = doctorID;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setResidentID(String residentID) {
        this.residentID = residentID;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getAppointmentID() {
        return appointmentID;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDoctorID() {
        return doctorID;
    }

    public String getResidentID() {
        return residentID;
    }

    public String getServiceType() {
        return serviceType;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public boolean isCancelled() {
        return isCancelled;
    }

    public void setCancelled(boolean cancelled) {
        isCancelled = cancelled;
    }

    public boolean isTaken() {
        return isTaken;
    }

    public void setIsTaken(boolean taken) {
        isTaken = taken;
    }

}
