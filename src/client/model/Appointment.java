package client.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private String appointmentID;
    private String doctorID;
    private String residentID;
    private LocalDate date;
    private LocalTime time;
    private String appointmentStat;

    public Appointment () {
        this.appointmentID = "";
        this.appointmentStat = "";
        this.date = null;
        this.time = null;
        this.doctorID = "";
        this.residentID = "";
    }

    public Appointment (String appointmentID, String appointmentStat, LocalDate date, LocalTime time,
                         String residentID, String doctorID) {
        this.appointmentID = appointmentID;
        this.appointmentStat = appointmentStat;
        this.date = date;
        this.time = time;
        this.doctorID = doctorID;
        this.residentID = residentID;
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

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getAppointmentID() {
        return appointmentID;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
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
}
