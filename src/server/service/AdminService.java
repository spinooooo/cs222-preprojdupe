package server.service;

import model.Admin;
import server.repo.AdminRepo;
import java.util.List;

public class AdminService {
    private AdminRepo repository;

    public AdminService(){
        this.repository = null;
    }
    public AdminService(AdminRepo repository) {
        this.repository = repository;
    }

    /**
     * Adds a new admin by splitting the name and generating a server ID.
     */
    public Admin addAdmin(String fullName) {

        String adminId = "a-" + (repository.getAdmins().size() + 1);


        String[] nameParts = fullName.split(" ", 2);
        String firstName = nameParts[0];
        String lastName = (nameParts.length > 1) ? nameParts[1] : "";


        Admin admin = new Admin(adminId, firstName, lastName);


        repository.save(admin);

        return admin;
    }

    public List<Admin> getAllAdmins() {
        return repository.getAdmins();
    }

    public void removeAdmin(String id) {
        repository.delete(id);
    }
}