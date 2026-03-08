package client.model;

public class Admin {
    private String adminID;
    private String firstName;
    private String lastName;
    private String password;

    public Admin () {
        this.adminID = "";
        this.lastName = "";
        this.firstName = "";
        this.password = "";
    }

    public Admin (String adminID, String firstName, String lastName, String password) {
        this.adminID = adminID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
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

    public String getPassword() {
        return password;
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

    public void setPassword(String password) {
        this.password = password;
    }
}
