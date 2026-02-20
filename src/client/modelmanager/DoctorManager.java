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

    public void loadDoctorsFromXML() {
        try {
            java.io.File file = new java.io.File("res/resUsers.xml");
            javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
            org.w3c.dom.Document doc = dbf.newDocumentBuilder().parse(file);

            // Ensure you are targeting the correct tag in your XML
            org.w3c.dom.NodeList nodes = doc.getElementsByTagName("doctor");

            this.doctors.clear();

            for (int i = 0; i < nodes.getLength(); i++) {
                org.w3c.dom.Element el = (org.w3c.dom.Element) nodes.item(i);

                // Extract values based on your XML structure
                String id = el.getElementsByTagName("id").item(0).getTextContent();
                String firstName = el.getElementsByTagName("firstName").item(0).getTextContent();
                String lastName = el.getElementsByTagName("lastName").item(0).getTextContent();
                String specialization = el.getElementsByTagName("specialization").item(0).getTextContent();
                String status = el.getElementsByTagName("status").item(0).getTextContent();

                // MATCH THE CONSTRUCTOR: (fN, lN, ID, spe, status)
                this.doctors.add(new Doctor(firstName, lastName, id, specialization, status));
            }
        } catch (Exception e) {
            System.out.println("Error loading doctors: " + e.getMessage());
        }
    }


    public boolean removeDoctor(String id) {
        return doctors.removeIf(d -> d.getID().equals(id));
    }


    public List<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors);
    }
}