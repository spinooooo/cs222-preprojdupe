package client.modelmanager;

import model.Doctor;

import java.io.File;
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
            java.io.File file = new java.io.File("res/docUsers.xml");

            javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
            org.w3c.dom.Document doc = dbf.newDocumentBuilder().parse(file);
            doc.getDocumentElement().normalize();

            org.w3c.dom.NodeList nodes = doc.getElementsByTagName("doctor");
            this.doctors.clear();

            for (int i = 0; i < nodes.getLength(); i++) {
                org.w3c.dom.Element el = (org.w3c.dom.Element) nodes.item(i);

                String id = el.getAttribute("id"); // attribute
                String firstName = getSafeText(el, "firstname", "");
                String lastName  = getSafeText(el, "lastname", "");
                String specialization = getSafeText(el, "specialization", "");
                String status = getSafeText(el, "status", "ACTIVE");
                String password = getSafeText(el, "password", "");

                Doctor d = new Doctor(firstName, lastName, id, specialization, status);
                d.setPassword(password);

                doctors.add(d);
            }

        } catch (Exception e) {
            System.out.println("Error loading doctors: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String getSafeText(org.w3c.dom.Element el, String tag, String def) {
        org.w3c.dom.NodeList nl = el.getElementsByTagName(tag);
        if (nl.getLength() == 0) return def;
        String t = nl.item(0).getTextContent();
        return (t == null || t.trim().isEmpty()) ? def : t.trim();
    }


    public boolean removeDoctor(String id) {
        return doctors.removeIf(d -> d.getID().equals(id));
    }


    public List<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors);
    }
}