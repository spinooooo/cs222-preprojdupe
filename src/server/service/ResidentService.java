package server.service;

import model.Resident;
import server.repo.ResidentRepo;
import java.util.List;

public class ResidentService {
    private ResidentRepo repository;


    public ResidentService(){
        this.repository = new ResidentRepo();
    }


    public Resident addResident(String name, String password, String status) {

        // Get current number of residents
        int nextNumber = repository.getResidents().size() + 1;

        // Format to 5 digits with leading zeros
        String residentId = String.format("r-%05d", nextNumber);

        String[] nameParts = name.split(" ", 2);
        String firstName = nameParts[0];
        String lastName = (nameParts.length > 1) ? nameParts[1] : "";

        Resident resident = new Resident(residentId, firstName, lastName, password, status);

        repository.save(resident);


        return resident;
    }

    public void saveAllResidents(List<Resident> residents) {
        repository.saveEditedRes(residents);
    }

    public List<Resident> getAllResidents() {
        return repository.getResidents();
    }

    public void deleteResident(String id) {
        repository.delete(id);
    }
}