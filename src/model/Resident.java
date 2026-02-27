package model;

import java.time.LocalDate;

public class Resident {
    private String ID;
    private String firstName;
    private String lastName;
    private String middleName;
    private Appointment appointment;
    private String status;
    private String password;
    private String gender;
    private String address;
    private String phone;
    private LocalDate dob;

    public Resident(String ID, String firstName, String lastName, String middleName,
                    String password, String status, String gender, String address,
                    String phone, LocalDate dob) {
        this.ID = ID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.middleName = middleName;
        this.appointment = null;
        this.password = password;
        this.status = status; // Changed "" to = status
        this.gender = gender;
        this.address = address;
        this.phone = phone;
        this.dob = dob;
    }

    public String getID() {
        return ID;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public String getStatus() {
        return status;
    }

    public String getPassword() {
        return password;
    }

    public void setID(String ID) {
        this.ID = ID;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }
}
