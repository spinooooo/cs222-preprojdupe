package server.service;

import model.Doctor;
import server.repo.DoctorRepo;
import server.PasswordGenerator;
import java.util.List;

public class DoctorService {
    private DoctorRepo repository;

    public DoctorService(){
        this.repository = new DoctorRepo();
    }

    public Doctor addDoctor(String name, String specialization) {

        String doctorId = "d-" + (repository.getDoctors().size() + 1);

        String[] nameParts = name.split(" ", 2);
        String firstName = nameParts[0];
        String lastName = (nameParts.length > 1) ? nameParts[1] : "";

        Doctor doctor = new Doctor(firstName, lastName, doctorId, specialization, "ACTIVE");

        // Generate a password for the new doctor
        String generatedPassword = PasswordGenerator.generateDoctorPassword();
        doctor.setPassword(generatedPassword);

        repository.save(doctor);

        return doctor;
    }

    public boolean updateDoctorName(String id, String firstname, String lastname) {
        return repository.updateDoctorName(id, firstname, lastname);
    }

    public boolean updateDoctorSpecialization(String id, String specialization) {
        return repository.updateDoctorSpecialization(id, specialization);
    }

    // Additional helpful methods
    public List<Doctor> getAllDoctors() {
        return repository.getDoctors();
    }

    public void deleteDoctor(String id) {
        repository.delete(id);
    }
}


