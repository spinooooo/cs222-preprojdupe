package server.repo;

import model.Admin;
import server.XMLDataProcessingHandler;
import java.util.List;
import java.util.Optional;

public class AdminRepo {
    private XMLDataProcessingHandler xmlManager;

    public void AdminRepo(XMLDataProcessingHandler xmlManager) {
        this.xmlManager = xmlManager;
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
        admins.add(admin);
        xmlManager.saveAdmin(admins);
    }

    public void delete(String id) {
        List<Admin> admins = getAdmins();
        admins.removeIf(a -> a.getAdminID().equals(id));
        xmlManager.saveAdmin(admins);
    }
}
