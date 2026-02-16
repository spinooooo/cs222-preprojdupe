package client.model;

public class Doctor {
    private String lastName;
    private String firstName;
    private int ID;
    private String specialization;
    private Schedule schedule;
    private String status;

    public Doctor () {
        this.firstName = "";
        this.lastName = "";
        this.ID = 0;
        this.specialization = "";
        this.status = "";
    }

    public Doctor (String fN, String lN, int ID, String spe,String status) {
        this.firstName = fN;
        this.lastName = lN;
        this.ID = ID;
        this.specialization = spe;
        this.status = "";
    }

    public int getID() {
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

    public void setID(int ID) {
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
