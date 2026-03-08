package server.repo;

import client.model.Admin;
import server.XMLDataProcessingHandler;
import java.util.List;
import java.util.Optional;

public class AdminRepo {
    private XMLDataProcessingHandler xmlManager;

    public AdminRepo() {
        this.xmlManager = new XMLDataProcessingHandler();
    }


    public List<Admin> getAdmins() {
        return xmlManager.loadAdmins();
    }

    public Optional<Admin> getAdminById(String id) {
        return getAdmins()
                .stream()
                .filter(a -> a.getAdminID().equals(id))
                .findFirst();
    }

    public void save(Admin admin) {
        List<Admin> admins = getAdmins();
        // This is good: it prevents duplicate entries for the same ID
        admins.removeIf(a -> a.getAdminID().equals(admin.getAdminID()));
        admins.add(admin);
        xmlManager.saveAdmin(admins);
    }

    public void delete(String id) {
        List<Admin> admins = getAdmins();
        boolean removed = admins.removeIf(a -> a.getAdminID().equals(id));
        if (removed) {
            xmlManager.saveAdmin(admins);
        }
    }
}
