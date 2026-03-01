package model;

import java.time.LocalDate;

public class Doctor {
    private String lastName;
    private String firstName;
    private String middleName;
    private String ID;
    private String specialization;
    private Schedule schedule;
    private String status;
    private String password;
    private String gender;
    private String address;
    private String phone;
    private LocalDate dob;

    public Doctor () {
        this.firstName = "";
        this.lastName = "";
        this.ID = "";
        this.specialization = "";
        this.status = "";
        this.password = "";
    }

    public Doctor (String fN, String lN, String mN, String ID, String spe,String status, String password,
                   String gender, String address, String phone, LocalDate dob) {
        this.firstName = fN;
        this.lastName = lN;
        this.middleName = mN;
        this.ID = ID;
        this.specialization = spe;
        this.status = status;
        this.password = password;
        this.gender = gender;
        this.address = address;
        this.phone = phone;
        this.dob = dob;
    }

    public String getID() {
        return ID;
    }

    public String getFullName() {
        return "Dr. " + firstName + " " + lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getStatus() {
        return status;
    }

    public String getPassword() {
        return password;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setID(String ID) {
        this.ID = ID;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String toString() {
        return "Dr. " + firstName + " " + lastName + " - " + specialization;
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
