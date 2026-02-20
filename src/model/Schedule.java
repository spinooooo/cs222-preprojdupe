package model;

import java.time.LocalDate;
import java.util.List;

public class Schedule {
    private String scheduleID;
    private String doctorID;
    private LocalDate date;
    private List<Appointment> appointments;
    private String doctorName;
    private boolean isTaken;

    public Schedule () {
        this.scheduleID = "";
        this.doctorID = "";
        this.date = null;
        this.appointments = null;
    }

    public Schedule (String scheduleID, String doctorID,
                     LocalDate date, List<Appointment> appointments) {
        this.scheduleID = scheduleID;
        this.doctorID = doctorID;
        this.date = date;
        this.appointments = appointments;
    }

    public boolean isTaken() { return isTaken; }
    public void setTaken(boolean taken) { isTaken = taken; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public void setDoctorID(String doctorID) {
        this.doctorID = doctorID;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setScheduleID(String scheduleID) {
        this.scheduleID = scheduleID;
    }

    public void setAppointments(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDoctorID() {
        return doctorID;
    }

    public String getScheduleID() {
        return scheduleID;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}
