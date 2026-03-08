package server.service;

import client.model.Admin;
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
    public Admin addAdmin(String firstName, String lastName,String password) {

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