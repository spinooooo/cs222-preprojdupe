package model;

public class Doctor {
    private String lastName;
    private String firstName;
    private String ID;
    private String specialization;
    private Schedule schedule;
    private String status;

    public Doctor () {
        this.firstName = "";
        this.lastName = "";
        this.ID = "";
        this.specialization = "";
        this.status = "";
    }

    public Doctor (String fN, String lN, String ID, String spe,String status) {
        this.firstName = fN;
        this.lastName = lN;
        this.ID = ID;
        this.specialization = spe;
        this.status = "";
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

    public String getSpecialization() {
        return specialization;
    }

    public String getStatus() {
        return status;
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

    public String toString() {
        return "Dr. " + firstName + " " + lastName + " - " + specialization;
    }
}
