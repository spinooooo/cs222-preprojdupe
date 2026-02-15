package client.modelmanager;

import client.model.Doctor;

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


    public Optional<Doctor> findDoctorById(int id) {
        return doctors.stream().filter(d -> d.getID() == id).findFirst();
    }


    public List<Doctor> findBySpecialization(String specialization) {
        return doctors.stream().filter(d -> d.getSpecialization().equalsIgnoreCase(specialization)).collect(Collectors.toList());
    }


    public boolean removeDoctor(int id) {
        return doctors.removeIf(d -> d.getID() == id);
    }


    public List<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors);
    }
}