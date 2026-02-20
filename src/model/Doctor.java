package model;

public class Doctor {
    private String lastName;
    private String firstName;
    private String ID;
    private String specialization;
    private Schedule schedule;
    private String status;
    private String password;

    public Doctor () {
        this.firstName = "";
        this.lastName = "";
        this.ID = "";
        this.specialization = "";
        this.status = "";
        this.password = "";
    }

    public Doctor (String fN, String lN, String ID, String spe,String status) {
        this.firstName = fN;
        this.lastName = lN;
        this.ID = ID;
        this.specialization = spe;
        this.status = status;
        this.password = "";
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
}
