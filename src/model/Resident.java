package model;

public class Resident {
    private String ID;
    private String firstName;
    private String lastName;
    private Appointment appointment;
    private String status;
    private String password;

    public Resident(String ID, String firstName, String lastName, String password, String status) {
        this.ID = ID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.appointment = null;
        this.password = password;
        this.status = status; // Changed "" to = status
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
}
