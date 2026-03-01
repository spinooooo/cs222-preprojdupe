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
    private String docXML = BASE + "docUsers.xml";
    private String schedXML = BASE + "schedules.xml";


    public XMLDataProcessingHandler() {
        ensureFileExists(healthCenterXML);
        ensureFileExists(resXML);
        ensureFileExists(adminXML);
        ensureFileExists(docXML);
        ensureFileExists(schedXML);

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
        Document doc = loadDocument(docXML);
        NodeList nodes = doc.getElementsByTagName("doctor");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            Doctor d = new Doctor(
                    getText(e, "firstname"),
                    getText(e, "lastname"),
                    getText(e, "middlename"),
                    e.getAttribute("id"),
                    getText(e, "specialization"),
                    getText(e, "status"),
                    getText(e, "password"),
                    getText(e, "gender"),
                    getText(e, "address"),
                    getText(e, "phone"),
                    DateParser.parse(getText(e, "dob"))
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

    public synchronized boolean processBooking(String residentId, String doctorName, String date, String startTime,
                                               String endTime, String purpose, String scheduleId) {
        try {
            Document doc = loadDocument(schedXML);
            NodeList schedules = doc.getElementsByTagName("schedule");

            for (int i = 0; i < schedules.getLength(); i++) {
                Element schedEl = (Element) schedules.item(i);

                if (schedEl.getAttribute("id").trim().equals(scheduleId.trim())) {

                    // 1) Mark taken = true (create tag if missing)
                    NodeList takenTags = schedEl.getElementsByTagName("taken");
                    if (takenTags.getLength() > 0) {
                        takenTags.item(0).setTextContent("true");
                    } else {
                        Element taken = doc.createElement("taken");
                        taken.setTextContent("true");
                        schedEl.appendChild(taken);
                    }

                    // 2) Ensure <appointments> container exists
                    NodeList apptList = schedEl.getElementsByTagName("appointments");
                    Element container;
                    if (apptList.getLength() > 0) {
                        container = (Element) apptList.item(0);
                    } else {
                        container = doc.createElement("appointments");
                        schedEl.appendChild(container);
                    }

                    // 3) Create appointment node
                    Element newAppt = doc.createElement("appointment");
                    newAppt.setAttribute("id", "A-" + System.currentTimeMillis());
                    addNode(doc, newAppt, "residentId", residentId);
                    addNode(doc, newAppt, "doctorName", doctorName);
                    addNode(doc, newAppt, "date", date);
                    addNode(doc, newAppt, "startTime", startTime);
                    addNode(doc, newAppt, "endTime", endTime);
                    addNode(doc, newAppt, "purpose", purpose);
                    addNode(doc, newAppt, "cancelled", "false");

                    container.appendChild(newAppt);

                    // 4) Save
                    saveDoc(doc, schedXML);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void saveDoc(Document doc, String filename) {
        try {
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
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
                    getText(e, "middlename"),
                    getText(e, "password"),
                    getText(e, "status"),
                    getText(e, "gender"),
                    getText(e, "address"),
                    getText(e, "phone"),
                    DateParser.parse(getText(e, "dob")))
            );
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

        // Remove empty text nodes to prevent whitespace accumulation
        removeEmptyTextNodes(root);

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
        Document doc = loadDocument(docXML);
        Element root = doc.getDocumentElement();

        clearDirectChildren(root, "doctor");

        // Remove empty text nodes to prevent whitespace accumulation
        removeEmptyTextNodes(root);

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
        saveDoc(doc, docXML);
    }

    // --- BOOKING & SCHEDULE OPERATIONS (Shared File) ---

    public synchronized void saveSchedules(List<Schedule> schedules) {
        Document doc = loadDocument(schedXML);
        Element root = doc.getDocumentElement();

        // Clear ONLY existing schedules
        NodeList existing = root.getElementsByTagName("schedule");
        while (existing.getLength() > 0) {
            root.removeChild(existing.item(0));
        }

        // Remove empty text nodes to prevent whitespace accumulation
        removeEmptyTextNodes(root);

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
        saveDoc(doc, schedXML);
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

    public synchronized void updateScheduleTaken(String scheduleId, boolean isTaken) {
        try {
            // Point this to your schedules.xml
            Document doc = loadDocument(schedXML);
            NodeList schedules = doc.getElementsByTagName("schedule");

            for (int i = 0; i < schedules.getLength(); i++) {
                Element s = (Element) schedules.item(i);
                if (s.getAttribute("id").equals(scheduleId)) {
                    NodeList takenTags = s.getElementsByTagName("taken");
                    if (takenTags.getLength() > 0) {
                        takenTags.item(0).setTextContent(String.valueOf(isTaken));
                    } else {
                        addNode(doc, s, "taken", String.valueOf(isTaken));
                    }

                    // If cancelling, you might also want to clear the nested appointments
                    if (!isTaken) {
                        NodeList apptContainers = s.getElementsByTagName("appointments");
                        if (apptContainers.getLength() > 0) {
                            s.removeChild(apptContainers.item(0));
                            s.appendChild(doc.createElement("appointments"));
                        }
                    }
                    break;
                }
            }
            saveDoc(doc, schedXML);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearDirectChildren(Element root, String tagName) {
        NodeList kids = root.getChildNodes();
        for (int i = kids.getLength() - 1; i >= 0; i--) {
            Node n = kids.item(i);
            if (n.getNodeType() == Node.ELEMENT_NODE && tagName.equals(n.getNodeName())) {
                root.removeChild(n);
            }
        }
    }

    public synchronized List<Schedule> loadSchedules() {
        List<Schedule> list = new ArrayList<>();
        try {
            Document doc = loadDocument(schedXML);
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

        // Clear ONLY standalone appointment tags and their whitespace
        NodeList existing = root.getElementsByTagName("appointment");
        while (existing.getLength() > 0) {
            root.removeChild(existing.item(0));
        }

        // Remove empty text nodes (whitespace) to prevent blank lines
        removeEmptyTextNodes(root);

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

        // Remove empty text nodes to prevent whitespace accumulation
        removeEmptyTextNodes(root);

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

    private void removeEmptyTextNodes(Element element) {
        NodeList children = element.getChildNodes();
        for (int i = children.getLength() - 1; i >= 0; i--) {
            Node node = children.item(i);
            if (node.getNodeType() == Node.TEXT_NODE) {
                String textContent = node.getTextContent();
                // Remove if whitespace-only
                if (textContent == null || textContent.trim().isEmpty()) {
                    element.removeChild(node);
                }
            }
        }
    }

    public synchronized void removeAppointmentFromSchedule(String scheduleId, String appointmentId) {
        try {
            Document doc = loadDocument(schedXML);
            NodeList schedules = doc.getElementsByTagName("schedule");

            for (int i = 0; i < schedules.getLength(); i++) {
                Element schedEl = (Element) schedules.item(i);
                if (schedEl.getAttribute("id").equals(scheduleId)) {
                    // Find the appointments container
                    NodeList apptsNodes = schedEl.getElementsByTagName("appointment");
                    for (int j = 0; j < apptsNodes.getLength(); j++) {
                        Element apptEl = (Element) apptsNodes.item(j);
                        if (apptEl.getAttribute("id").equals(appointmentId)) {
                            // REMOVE the specific appointment from the schedule
                            apptEl.getParentNode().removeChild(apptEl);

                            // Also mark the schedule as NOT taken anymore
                            updateScheduleTaken(scheduleId, false);

                            saveDoc(doc, schedXML);
                            return;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public synchronized String findScheduleIdByAppointmentId(String appointmentId) {
        Document doc = loadDocument(schedXML);
        NodeList appts = doc.getElementsByTagName("appointment");
        for (int i = 0; i < appts.getLength(); i++) {
            Element apptEl = (Element) appts.item(i);
            if (apptEl.getAttribute("id").equals(appointmentId)) {
                // Traverse up: appointment -> appointments -> schedule
                Element scheduleEl = (Element) apptEl.getParentNode().getParentNode();
                return scheduleEl.getAttribute("id");
            }
        }
        return null;
    }

    public synchronized boolean cancelAndRestoreSlot(String appointmentId, String scheduleId) {
        try {
            // 1. Mark the Schedule as available again in schedules.xml
            Document schedDoc = loadDocument(schedXML); // Point this to your schedules.xml
            NodeList schedules = schedDoc.getElementsByTagName("schedule");

            for (int i = 0; i < schedules.getLength(); i++) {
                Element s = (Element) schedules.item(i);
                if (s.getAttribute("id").equals(scheduleId)) {
                    NodeList takenTags = s.getElementsByTagName("taken");
                    if (takenTags.getLength() > 0) {
                        // FLIP BACK TO FALSE so it shows up for residents
                        takenTags.item(0).setTextContent("false");
                    }
                    break;
                }
            }
            saveDoc(schedDoc, schedXML);

            // 2. Mark the Appointment as cancelled in healthcenter.xml
            Document healthDoc = loadDocument(healthCenterXML);
            NodeList appointments = healthDoc.getElementsByTagName("appointment");

            for (int i = 0; i < appointments.getLength(); i++) {
                Element a = (Element) appointments.item(i);
                if (a.getAttribute("id").equals(appointmentId)) {
                    NodeList cancelTags = a.getElementsByTagName("cancelled");
                    if (cancelTags.getLength() > 0) {
                        cancelTags.item(0).setTextContent("true");
                    } else {
                        addNode(healthDoc, a, "cancelled", "true");
                    }
                    break;
                }
            }
            saveDoc(healthDoc, healthCenterXML);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}