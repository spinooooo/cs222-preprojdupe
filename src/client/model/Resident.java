package client.model;

public class Resident {
    private int ID;
    private String firstName;
    private String lastName;
    private Appointment appointment;
    private String status;

    public Resident() {
        this.ID = 0;
        this.firstName = "";
        this.lastName = "";
        this.appointment = null;
        this.status = "";
    }

    public Resident(int ID, String firstName, String lastName, String status) {
        this.ID = ID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.appointment = null;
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

    public Appointment getAppointment() {
        return appointment;
    }

    public String getStatus() {
        return status;
    }

    public void setID(int ID) {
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
}
