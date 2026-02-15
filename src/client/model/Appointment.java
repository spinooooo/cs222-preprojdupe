package client.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private String appointmentID;
    private String doctorID;
    private String residentID;
    private LocalDate date;
    private String appointmentStat;
    private String serviceType;
    private LocalTime startTime;
    private LocalTime endTime;

    public Appointment () {
        this.appointmentID = "";
        this.appointmentStat = "";
        this.date = null;
        this.doctorID = "";
        this.residentID = "";
        this.serviceType = "";
        this.startTime = null;
        this.endTime = null;
    }

    public Appointment (String appointmentID, String appointmentStat, LocalDate date,
                         String residentID, String doctorID, String serviceType, LocalTime startTime, LocalTime endTime) {
        this.appointmentID = appointmentID;
        this.appointmentStat = appointmentStat;
        this.date = date;
        this.doctorID = doctorID;
        this.residentID = residentID;
        this.serviceType = serviceType;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public void setAppointmentID(String appointmentID) {
        this.appointmentID = appointmentID;
    }

    public void setDoctorID(String doctorID) {
        this.doctorID = doctorID;
    }

    public void setAppointmentStat(String appointmentStat) {
        this.appointmentStat = appointmentStat;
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


    public String getAppointmentStat() {
        return appointmentStat;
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
}
