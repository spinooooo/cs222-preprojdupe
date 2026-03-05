package server.service;

import model.Doctor;
import model.Resident;
import server.DateParser;
import server.IdGenerator;
import server.repo.DoctorRepo;

import java.time.LocalDate;
import java.util.List;

public class DoctorService {
    private DoctorRepo repository;

    public DoctorService(){
        this.repository = new DoctorRepo();
    }

    public Doctor addDoctor(String name, String password, String status, String gender, String address, String contact, String dobString, String specialization) {

        String[] nameParts = name.split(" ", 3);
        String firstName = nameParts[0];
        String middleName = nameParts[1];
        String lastName = nameParts[2];

        LocalDate dob = DateParser.parse(dobString);

        Doctor doctor = new Doctor(
                firstName,
                lastName,
                middleName,
                IdGenerator.generateDoctorId(),
                specialization,
                status,
                password,
                gender,
                address,
                contact,
                dob
        );

        repository.save(doctor);

        return doctor;
    }

    public boolean updateDoctorName(String id, String firstname, String lastname, String middleName) {
        return repository.updateDoctorName(id, firstname, lastname, middleName);
    }

    public boolean updateDoctorSpecialization(String id, String specialization) {
        return repository.updateDoctorSpecialization(id, specialization);
    }

    // Additional helpful methods
    public List<Doctor> getAllDoctors() {
        return repository.getDoctors();
    }

    public Doctor getDoctorById(String id) {
        List<Doctor> doctors = repository.getDoctors();
        for (Doctor doctor : doctors) {
            if (doctor.getID().equals(id)) {
                return doctor;
            }
        }
        return null;
    }

    public void deleteDoctor(String id) {
        repository.delete(id);
    }

    public String getLastDoctorId() {
        return getAllDoctors().stream().map(Doctor::getID).max(String::compareTo).orElse(null);
    }
}


