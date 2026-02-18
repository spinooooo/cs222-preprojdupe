package server.service;

import model.Doctor;
import server.repo.DoctorRepo;
import java.util.List;

public class DoctorService {
    private DoctorRepo repository;

    public DoctorService(){
        this.repository = null;
    }
    public DoctorService(DoctorRepo repository) {
        this.repository = repository;
    }

    public Doctor addDoctor(String name, String specialization) {

        String doctorId = "d-" + (repository.getDoctors().size() + 1);

        String[] nameParts = name.split(" ", 2);
        String firstName = nameParts[0];
        String lastName = (nameParts.length > 1) ? nameParts[1] : "";

        Doctor doctor = new Doctor(firstName, lastName, doctorId, specialization, "ACTIVE");

        repository.save(doctor);

        return doctor;
    }

    // Additional helpful methods
    public List<Doctor> getAllDoctors() {
        return repository.getDoctors();
    }

    public void deleteDoctor(String id) {
        repository.delete(id);
    }
}