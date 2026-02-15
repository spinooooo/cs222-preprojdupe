package client.modelmanager;

import client.model.Admin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AdminManager {
    private List<Admin> admins;

    public AdminManager() {
        this.admins = new ArrayList<>();
    }


    public void addAdmin(Admin admin) {
        if (findAdminById(admin.getAdminID()).isEmpty()) {
            admins.add(admin);
        } else {
            System.out.println("Error: Admin ID " + admin.getAdminID() + " already exists.");
        }
    }


    public Optional<Admin> findAdminById(String id) {
        return admins.stream().filter(a -> a.getAdminID().equals(id)).findFirst();
    }


    public List<Admin> findAdminsByLastName(String lastName) {
        return admins.stream().filter(a -> a.getLastName().equalsIgnoreCase(lastName)).collect(Collectors.toList());
    }


    public boolean removeAdmin(String id) {
        return admins.removeIf(a -> a.getAdminID().equals(id));
    }


    public List<Admin> getAllAdmins() {
        return new ArrayList<>(admins);
    }
}