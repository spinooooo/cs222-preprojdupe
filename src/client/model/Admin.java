package client.model;

public class Admin {
    private String adminID;
    private String firstName;
    private String lastName;

    public Admin () {
        this.adminID = "";
        this.lastName = "";
        this.firstName = "";
    }

    public Admin (String adminID, String firstName, String lastName) {
        this.adminID = adminID;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getAdminID() {
        return adminID;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setAdminID(String adminID) {
        this.adminID = adminID;
    }
}
