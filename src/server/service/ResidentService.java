package server.service;

import model.Resident;
import server.repo.ResidentRepo;
import java.util.List;

public class ResidentService {
    private ResidentRepo repository;


    public ResidentService(){
        this.repository = null;
    }
    public ResidentService(ResidentRepo repository) {
        this.repository = repository;
    }


    public Resident addResident(String name, String status) {

        String residentId = "r-" + (repository.getResidents().size() + 1);

        String[] nameParts = name.split(" ", 2);
        String firstName = nameParts[0];
        String lastName = (nameParts.length > 1) ? nameParts[1] : "";

        Resident resident = new Resident(residentId, firstName, lastName, status);

        repository.save(resident);

        return resident;
    }

    public List<Resident> getAllResidents() {
        return repository.getResidents();
    }

    public void deleteResident(String id) {
        repository.delete(id);
    }
}