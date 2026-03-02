package server.service;

import model.Doctor;
import server.DateParser;
import server.repo.DoctorRepo;
import server.PasswordGenerator;

import java.time.LocalDate;
import java.util.List;

public class DoctorService {
    private DoctorRepo repository;

    public DoctorService(){
        this.repository = new DoctorRepo();
    }

    public Doctor addDoctor(String name, String generatedPasswordDoc, String status, String gender, String address, String contact, String dobString, String specialization) {

        String doctorId = "d-" + (repository.getDoctors().size() + 1);

        String[] nameParts = name.split(" ", 3);
        String firstName = nameParts[0];
        String middleName = nameParts[1];
        String lastName = nameParts[2];

        LocalDate dob = DateParser.parse(dobString);


        // Generate a password for the new doctor
        String generatedPassword = PasswordGenerator.generateDoctorPassword();

        Doctor doctor = new Doctor(firstName, lastName, middleName, doctorId, specialization, "ACTIVE", generatedPassword, gender, address, contact, dob);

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


