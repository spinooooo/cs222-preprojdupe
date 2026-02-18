package client.modelmanager;

import model.Doctor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DoctorManager {
    private List<Doctor> doctors;

    public DoctorManager() {
        this.doctors = new ArrayList<>();
    }


    public void addDoctor(Doctor doctor) {
        if (findDoctorById(doctor.getID()).isEmpty()) {
            doctors.add(doctor);
        } else {
            System.out.println("Error: Doctor ID " + doctor.getID() + " already exists.");
        }
    }


    public Optional<Doctor> findDoctorById(String id) {
        return doctors.stream().filter(d -> d.getID().equals(id)).findFirst();
    }


    public List<Doctor> findBySpecialization(String specialization) {
        return doctors.stream().filter(d -> d.getSpecialization().equalsIgnoreCase(specialization)).collect(Collectors.toList());
    }


    public boolean removeDoctor(String id) {
        return doctors.removeIf(d -> d.getID().equals(id));
    }


    public List<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors);
    }
}