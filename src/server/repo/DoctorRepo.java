package server.repo;

import model.Doctor;
import server.XMLDataProcessingHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DoctorRepo {
    private XMLDataProcessingHandler xmlManager;

    public DoctorRepo(XMLDataProcessingHandler xmlManager) {
        this.xmlManager = xmlManager;
    }

    public List<Doctor> getDoctors() {
        return xmlManager.loadDoctors();
    }

    public Optional<Doctor> findDoctorById(String id) {
        return getDoctors()
                .stream()
                .filter(d -> d.getID().equals(id))
                .findFirst();
    }

    public void save(Doctor doctor) {
        List<Doctor> doctors = getDoctors();
        doctors.add(doctor);
        xmlManager.saveDoctors(doctors);
    }

    public void delete(String id) {
        List<Doctor> doctors = getDoctors();
        doctors.removeIf(d -> d.getID().equals(id));
        xmlManager.saveDoctors(doctors);
    }
}
