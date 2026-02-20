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
    public boolean updateResidentName(String residentId, String fullName) {

        List<Resident> residents = repository.getResidents();

        String trimmed = (fullName == null) ? "" : fullName.trim();
        if (trimmed.isEmpty()) return false;

        String[] parts = trimmed.split("\\s+", 2);
        String first = parts[0];
        String last = (parts.length > 1) ? parts[1] : "";

        boolean updated = false;

        for (Resident r : residents) {
            if (r.getID().equals(residentId)) {
                r.setFirstName(first);
                r.setLastName(last);
                updated = true;
                break;
            }
        }

        if (updated) {
            repository.saveEditedRes(residents); // overwrites resUsers.xml with updated values
        }

        return updated;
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