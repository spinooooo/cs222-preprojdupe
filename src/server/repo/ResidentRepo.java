package server.repo;

import client.model.Resident;
import server.XMLDataProcessingHandler;
import java.util.List;
import java.util.Optional;

public class ResidentRepo {
    private XMLDataProcessingHandler xmlManager;

    public ResidentRepo() {
        this.xmlManager = new XMLDataProcessingHandler();
    }

    public List<Resident> getResidents() {
        return xmlManager.loadResidents();
    }

    public Optional<Resident> getResidentById(String id) {
        return getResidents()
                .stream()
                .filter(r -> r.getID().equals(id))
                .findFirst();
    }

    public void save(Resident resident) {
        List<Resident> residents = getResidents();
        residents.add(resident);
        xmlManager.saveResidents(residents);
    }

    public void saveEditedRes(List<Resident> residents) {
        // This MUST point to the handler method that uses resXML
        xmlManager.saveResidents(residents);
    }

    public void delete(String id) {
        List<Resident> residents = getResidents();
        residents.removeIf(r -> r.getID().equals(id));
        xmlManager.saveResidents(residents);
    }
}
