package client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ResidentManager {
    private List<Resident> residents;

    public ResidentManager() {
        this.residents = new ArrayList<>();
    }


    public void addResident(Resident resident) {
        if (findResidentById(resident.getID()).isEmpty()) {
            residents.add(resident);
        } else {
            System.out.println("Error: Resident ID " + resident.getID() + " already exists.");
        }
    }


    public Optional<Resident> findResidentById(int id) {
        return residents.stream()
                .filter(r -> r.getID() == id)
                .findFirst();
    }


    public List<Resident> findResidentsByLastName(String lastName) {
        return residents.stream()
                .filter(r -> r.getLastName().equalsIgnoreCase(lastName))
                .collect(Collectors.toList());
    }


    public boolean removeResident(int id) {
        return residents.removeIf(r -> r.getID() == id);
    }


    public List<Resident> getAllResidents() {
        return new ArrayList<>(residents);
    }
}