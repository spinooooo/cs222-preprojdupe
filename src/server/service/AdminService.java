package server.service;

import model.Admin;
import server.IdGenerator;
import server.repo.AdminRepo;
import java.util.List;

public class AdminService {
    private AdminRepo repository;

    public AdminService(){
        this.repository = new AdminRepo();
    }

    /**
     * Adds a new admin by splitting the name and generating a server ID.
     */
    public Admin addAdmin(String fullName,String password) {

        String[] nameParts = fullName.split(" ", 2);
        String firstName = nameParts[0];
        String lastName = (nameParts.length > 1) ? nameParts[1] : "";


        Admin admin = new Admin(
                IdGenerator.generateAdminId(),
                firstName,
                lastName,
                password);


        repository.save(admin);

        return admin;
    }


    public List<Admin> getAllAdmins() {
        return repository.getAdmins();
    }

    public void removeAdmin(String id) {
        repository.delete(id);
    }

    public String getLastAdminId() {
        return getAllAdmins().stream().map(Admin::getAdminID).max(String::compareTo).orElse(null);
    }
}