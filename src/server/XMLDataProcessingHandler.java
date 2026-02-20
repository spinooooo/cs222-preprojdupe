package server;

import model.*;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class XMLDataProcessingHandler {
    private final String BASE = System.getProperty("user.dir") + File.separator + "res" + File.separator;

    private String healthCenterXML = BASE + "healthcenter.xml"; // Shared: Sched/Appt/Docs
    private String resXML = BASE + "resUsers.xml";              // Private: Residents
    private String adminXML = BASE + "admins.xml";              // Private: Admins

    // Nicknames for the shared file to keep existing code working
    private String docXML = healthCenterXML;
    private String schedXML = healthCenterXML;
    private String appointXML = healthCenterXML;

    public XMLDataProcessingHandler() {
        ensureFileExists(healthCenterXML);
        ensureFileExists(resXML);
        ensureFileExists(adminXML);
    }

    // --- SHARED UTILITIES ---

    private Document loadDocument(String filename) {
        try {
            File file = new File(filename);
            if (!file.exists()) createEmptyDoc(filename);
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            return builder.parse(file);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public synchronized List<Admin> loadAdmins() {
        List<Admin> admins = new ArrayList<>();
        Document doc = loadDocument(adminXML); // Points to admins.xml
        NodeList nodes = doc.getElementsByTagName("admin");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            admins.add(new Admin(
                    e.getAttribute("id"),
                    getText(e, "firstname"),
                    getText(e, "lastname"),
                    getText(e, "password")
            ));
        }
        return admins;
    }

    public synchronized List<Doctor> loadDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        Document doc = loadDocument(healthCenterXML);
        NodeList nodes = doc.getElementsByTagName("doctor");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            Doctor d = new Doctor(
                    getText(e, "firstname"),
                    getText(e, "lastname"),
                    e.getAttribute("id"),
                    getText(e, "specialization"),
                    getText(e, "status")
            );
            d.setPassword(getText(e, "password"));
            doctors.add(d);
        }
        return doctors;
    }

    public synchronized List<Appointment> loadAppointments() {
        List<Appointment> list = new ArrayList<>();
        Document doc = loadDocument(healthCenterXML);
        NodeList nodes = doc.getElementsByTagName("appointment");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            try {
                Appointment a = new Appointment(
                        e.getAttribute("id"),
                        LocalDate.parse(getText(e, "date")),
                        getText(e, "residentId"),
                        getText(e, "doctorId"),
                        getText(e, "doctorName"),
                        getText(e, "status"),
                        LocalTime.parse(getText(e, "startTime")),
                        LocalTime.parse(getText(e, "endTime"))
                );
                a.setCancelled(Boolean.parseBoolean(getText(e, "cancelled")));
                list.add(a);
            } catch (Exception ex) {
                // Skip malformed individual appointments
            }
        }
        return list;
    }

    public synchronized boolean processBooking(String residentId, String doctorName, String date, String startTime, String purpose, String scheduleId) {
        try {
            Document doc = loadDocument(healthCenterXML);
            NodeList schedules = doc.getElementsByTagName("schedule");

            for (int i = 0; i < schedules.getLength(); i++) {
                Element schedEl = (Element) schedules.item(i);

                if (schedEl.getAttribute("id").equals(scheduleId)) {
                    // 1. Update taken status
                    NodeList takenTags = schedEl.getElementsByTagName("taken");
                    if (takenTags.getLength() > 0) takenTags.item(0).setTextContent("true");

                    // 2. Add nested appointment
                    NodeList apptList = schedEl.getElementsByTagName("appointments");
                    Element container = (apptList.getLength() > 0) ? (Element) apptList.item(0) : doc.createElement("appointments");
                    if (apptList.getLength() == 0) schedEl.appendChild(container);

                    Element newAppt = doc.createElement("appointment");
                    newAppt.setAttribute("id", "A-" + System.currentTimeMillis());
                    addNode(doc, newAppt, "residentId", residentId);
                    addNode(doc, newAppt, "doctorName", doctorName);
                    addNode(doc, newAppt, "startTime", startTime);
                    addNode(doc, newAppt, "purpose", purpose);
                    addNode(doc, newAppt, "cancelled", "false");

                    container.appendChild(newAppt);
                    saveDoc(doc, healthCenterXML);
                    return true;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    private void saveDoc(Document doc, String filename) {
        try {
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.transform(new DOMSource(doc), new StreamResult(new File(filename)));
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private void createEmptyDoc(String filename) {
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            doc.appendChild(doc.createElement("records"));
            saveDoc(doc, filename);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private String getText(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        if (list == null || list.getLength() == 0) return "";
        return list.item(0).getTextContent();
    }

    private void addNode(Document doc, Element parent, String tag, String value) {
        Element node = doc.createElement(tag);
        node.setTextContent(value != null ? value : "");
        parent.appendChild(node);
    }

    private void ensureFileExists(String filename) {
        File f = new File(filename);
        if (f.getParentFile() != null) f.getParentFile().mkdirs();
        if (!f.exists()) createEmptyDoc(filename);
    }

    // --- RESIDENT OPERATIONS (Private File) ---

    public synchronized List<Resident> loadResidents() {
        List<Resident> residents = new ArrayList<>();
        Document doc = loadDocument(resXML); // Uses resUsers.xml
        NodeList nodes = doc.getElementsByTagName("resident");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            residents.add(new Resident(
                    e.getAttribute("id"),
                    getText(e, "firstname"),
                    getText(e, "lastname"),
                    getText(e, "password"),
                    getText(e, "status")
            ));
        }
        return residents;
    }

    public synchronized void saveResidents(List<Resident> residents) {
        Document doc = loadDocument(resXML);
        Element root = doc.getDocumentElement();

        // Only clear resident tags
        NodeList existing = root.getElementsByTagName("resident");
        while (existing.getLength() > 0) {
            root.removeChild(existing.item(0));
        }

        for (Resident r : residents) {
            Element user = doc.createElement("resident");
            user.setAttribute("id", r.getID());
            addNode(doc, user, "firstname", r.getFirstName());
            addNode(doc, user, "lastname", r.getLastName());
            addNode(doc, user, "password", r.getPassword());
            addNode(doc, user, "status", r.getStatus());
            root.appendChild(user);
        }
        saveDoc(doc, resXML);
    }

    // --- DOCTOR OPERATIONS (Shared File) ---

    public synchronized void saveDoctors(List<Doctor> doctors) {
        Document doc = loadDocument(healthCenterXML);
        Element root = doc.getDocumentElement();
        clearTags(root, "doctor");
        for (Doctor d : doctors) {
            Element docEl = doc.createElement("doctor");
            docEl.setAttribute("id", d.getID());
            addNode(doc, docEl, "firstname", d.getFirstName());
            addNode(doc, docEl, "lastname", d.getLastName());
            addNode(doc, docEl, "specialization", d.getSpecialization());
            addNode(doc, docEl, "status", d.getStatus());
            addNode(doc, docEl, "password", d.getPassword());
            root.appendChild(docEl);
        }
        saveDoc(doc, healthCenterXML);
    }

    // --- BOOKING & SCHEDULE OPERATIONS (Shared File) ---

    public synchronized void saveSchedules(List<Schedule> schedules) {
        Document doc = loadDocument(healthCenterXML);
        Element root = doc.getDocumentElement();

        // Clear ONLY existing schedules
        NodeList existing = root.getElementsByTagName("schedule");
        while (existing.getLength() > 0) {
            root.removeChild(existing.item(0));
        }

        for (Schedule s : schedules) {
            Element sched = doc.createElement("schedule");
            sched.setAttribute("id", s.getScheduleID());
            addNode(doc, sched, "doctorId", s.getDoctorID());
            addNode(doc, sched, "doctorName", s.getDoctorName());
            addNode(doc, sched, "date", s.getDate().toString());

            Element apptsElem = doc.createElement("appointments");
            for (Appointment a : s.getAppointments()) {
                Element appt = doc.createElement("appointment");
                appt.setAttribute("id", a.getAppointmentID());
                addNode(doc, appt, "residentId", a.getResidentID());
                addNode(doc, appt, "startTime", a.getStartTime().toString());
                addNode(doc, appt, "endTime", a.getEndTime().toString());
                addNode(doc, appt, "purpose", a.getServiceType());
                addNode(doc, appt, "cancelled", String.valueOf(a.isCancelled()));
                apptsElem.appendChild(appt);
            }
            sched.appendChild(apptsElem);
            root.appendChild(sched);
        }
        saveDoc(doc, healthCenterXML);
    }

    private void appendAppointmentNode(Document doc, Element parent, Appointment a) {
        Element appt = doc.createElement("appointment");
        appt.setAttribute("id", a.getAppointmentID());
        addNode(doc, appt, "residentId", a.getResidentID());
        addNode(doc, appt, "startTime", a.getStartTime().toString());
        addNode(doc, appt, "endTime", a.getEndTime().toString());
        addNode(doc, appt, "purpose", a.getServiceType());
        addNode(doc, appt, "cancelled", String.valueOf(a.isCancelled()));
        parent.appendChild(appt);
    }

    private void clearTags(Element root, String tagName) {
        NodeList nodes = root.getElementsByTagName(tagName);
        while (nodes.getLength() > 0) {
            root.removeChild(nodes.item(0));
        }
    }

    public synchronized List<Schedule> loadSchedules() {
        List<Schedule> list = new ArrayList<>();
        try {
            Document doc = loadDocument(healthCenterXML);
            NodeList nodes = doc.getElementsByTagName("schedule");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);
                String id = e.getAttribute("id");
                LocalDate date = LocalDate.parse(getText(e, "date"));

                List<Appointment> appts = new ArrayList<>();
                NodeList apptNodes = e.getElementsByTagName("appointment");
                for (int j = 0; j < apptNodes.getLength(); j++) {
                    Element aEl = (Element) apptNodes.item(j);
                    Appointment a = new Appointment(aEl.getAttribute("id"), date,
                            getText(aEl, "residentId"), getText(e, "doctorId"),
                            getText(e, "doctorName"), getText(aEl, "purpose"),
                            LocalTime.parse(getText(aEl, "startTime")),
                            LocalTime.parse(getText(aEl, "endTime")));
                    a.setCancelled(Boolean.parseBoolean(getText(aEl, "cancelled")));
                    appts.add(a);
                }
                Schedule s = new Schedule(id, getText(e, "doctorId"), date, appts);
                s.setDoctorName(getText(e, "doctorName"));
                list.add(s);
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        return list;
    }

    public synchronized void saveAppointments(List<Appointment> appointments) {
        Document doc = loadDocument(healthCenterXML);
        Element root = doc.getDocumentElement();

        // Clear ONLY standalone appointment tags (if you have them)
        NodeList existing = root.getElementsByTagName("appointment");
        // Note: If appointments are nested inside schedules,
        // you usually save them via saveSchedules instead.
        while (existing.getLength() > 0) {
            root.removeChild(existing.item(0));
        }

        for (Appointment a : appointments) {
            Element appt = doc.createElement("appointment");
            appt.setAttribute("id", a.getAppointmentID());
            addNode(doc, appt, "residentId", a.getResidentID());
            addNode(doc, appt, "doctorName", a.getDoctorName());
            addNode(doc, appt, "date", String.valueOf(a.getDate()));
            addNode(doc, appt, "startTime", String.valueOf(a.getStartTime()));
            addNode(doc, appt, "endTime", String.valueOf(a.getEndTime()));
            addNode(doc, appt, "status", a.getServiceType());
            addNode(doc, appt, "cancelled", String.valueOf(a.isCancelled()));
            root.appendChild(appt);
        }
        saveDoc(doc, healthCenterXML);
    }

    public synchronized void saveAdmin(List<Admin> admins) {
        // 1. Point specifically to adminXML (admins.xml)
        Document doc = loadDocument(adminXML);
        Element root = doc.getDocumentElement();

        // 2. Clear ONLY <admin> tags. This is the "Fix" for data wiping.
        NodeList existing = root.getElementsByTagName("admin");
        while (existing.getLength() > 0) {
            root.removeChild(existing.item(0));
        }

        // 3. Re-populate with the updated list
        for (Admin a : admins) {
            Element user = doc.createElement("admin");
            user.setAttribute("id", a.getAdminID());
            addNode(doc, user, "firstname", a.getFirstName());
            addNode(doc, user, "lastname", a.getLastName());
            addNode(doc, user, "password", a.getPassword());
            root.appendChild(user);
        }

        // 4. Save back to the dedicated admin file
        saveDoc(doc, adminXML);
    }
}