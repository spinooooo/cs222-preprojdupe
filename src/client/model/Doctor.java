package client.model;

public class Doctor {
    private String lastName;
    private String firstName;
    private int ID;
    private String specialization;
    private Schedule schedule;

    public Doctor () {
        this.firstName = "";
        this.lastName = "";
        this.ID = 0;
        this.specialization = "";
    }

    public Doctor (String fN, String lN, int ID, String spe) {
        this.firstName = fN;
        this.lastName = lN;
        this.ID = ID;
        this.specialization = spe;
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

    public String toString() {
        return "Dr. " + firstName + " " + lastName + " - " + specialization;
    }
}
