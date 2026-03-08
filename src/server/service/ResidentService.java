package server.service;

import client.model.Resident;
import server.DateParser;
import server.IdGenerator;
import server.repo.ResidentRepo;

import java.time.LocalDate;
import java.util.List;

public class ResidentService {
    private ResidentRepo repository;


    public ResidentService(){
        this.repository = new ResidentRepo();
    }


    public Resident addResident(String name, String password, String status, String gender, String address, String phone, String dobString) {

        // Get current number of residents
        int nextNumber = repository.getResidents().size() + 1;

        String[] nameParts = name.split(" ", 3);
        String firstName = nameParts[0];
        String middleName = nameParts[1];
        String lastName = nameParts[2];

        LocalDate dob = DateParser.parse(dobString);

        Resident resident = new Resident(
                IdGenerator.generateResidentId(),
                firstName,
                lastName,
                middleName,
                password,
                status,
                gender,
                address,
                phone,
                dob);

        repository.save(resident);


        return resident;
    }
    public boolean updateResidentName(String residentId, String fullName) {

        List<Resident> residents = repository.getResidents();

        String trimmed = (fullName == null) ? "" : fullName.trim();
        if (trimmed.isEmpty()) return false;

        String[] parts = trimmed.split("\\s+", 3);
        String first = parts[0];
        String middle = parts[1];
        String last = parts[2];

        boolean updated = false;

        for (Resident r : residents) {
            if (r.getID().equals(residentId)) {
                r.setFirstName(first);
                r.setMiddleName(middle);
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

    public String getLastResidentId() {
        return getAllResidents().stream().map(Resident::getID).max(String::compareTo).orElse(null);
    }
}