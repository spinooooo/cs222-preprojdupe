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


    public XMLDataProcessingHandler() {
        ensureFileExists(healthCenterXML);
        ensureFileExists(resXML);
        ensureFileExists(adminXML);
        ensureFileExists(docXML);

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
        Document doc = loadDocument(adminXML); // Points to admins.xmlZX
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
                // FIX: Ensure tag names match your XML ("starttime" vs "startTime")
                String startStr = getText(e, "starttime").isEmpty() ? getText(e, "startTime") : getText(e, "starttime");
                String endStr = getText(e, "endtime").isEmpty() ? getText(e, "endTime") : getText(e, "endtime");

                Appointment a = new Appointment(
                        e.getAttribute("id"),
                        LocalDate.parse(getText(e, "date")),
                        getText(e, "residentId"),
                        getText(e, "doctorId"),
                        getText(e, "doctorName"),
                        getText(e, "status"),
                        LocalTime.parse(startStr),
                        LocalTime.parse(endStr)
                );
                a.setCancelled(Boolean.parseBoolean(getText(e, "cancelled")));
                // Add this to help filtering:
                // a.setTaken(Boolean.parseBoolean(getText(e, "isTaken")));
                list.add(a);
            } catch (Exception ex) { /* Skip malformed */ }
        }
        return list;
    }

    public synchronized boolean processBooking(String appointmentId, String residentId, String purpose) {
        try {
            Document doc = loadDocument(healthCenterXML);
            NodeList appointments = doc.getElementsByTagName("appointment");

            for (int i = 0; i < appointments.getLength(); i++) {
                Element apptEl = (Element) appointments.item(i);

                // Find the specific slot by ID
                if (apptEl.getAttribute("id").equals(appointmentId)) {
                    // Update existing tags
                    updateTag(apptEl, "residentId", residentId);
                    updateTag(apptEl, "status", purpose);
                    updateTag(apptEl, "isTaken", "true"); // It is now booked!

                    saveDoc(doc, healthCenterXML);
                    return true;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // Helper method
    private void updateTag(Element parent, String tagName, String value) {
        NodeList list = parent.getElementsByTagName(tagName);
        if (list.getLength() > 0) {
            list.item(0).setTextContent(value);
        } else {
            // If the tag didn't exist for some reason, create it
            Element newNode = parent.getOwnerDocument().createElement(tagName);
            newNode.setTextContent(value);
            parent.appendChild(newNode);
        }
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

    public synchronized boolean addDoctorSchedule(Document requestDoc) {
        try {
            Document doc = loadDocument(healthCenterXML);
            Element root = doc.getDocumentElement();

            // Pulling data sent from the Doctor's Client
            String drId = getText(requestDoc.getDocumentElement(), "doctorId");
            String drName = getText(requestDoc.getDocumentElement(), "doctorName");
            String date = getText(requestDoc.getDocumentElement(), "date");
            String start = getText(requestDoc.getDocumentElement(), "startTime");
            String end = getText(requestDoc.getDocumentElement(), "endTime");

            Element appt = doc.createElement("appointment");
            appt.setAttribute("id", "APPT-" + System.currentTimeMillis() + "-" + (int)(Math.random()*1000));

            addNode(doc, appt, "residentId", "");
            addNode(doc, appt, "doctorId", drId);
            addNode(doc, appt, "doctorName", drName);
            addNode(doc, appt, "date", date);
            addNode(doc, appt, "starttime", start); // Matches your loadAppointments fix
            addNode(doc, appt, "endtime", end);
            addNode(doc, appt, "status", "Available");
            addNode(doc, appt, "cancelled", "false");
            addNode(doc, appt, "isTaken", "false");

            root.appendChild(appt);
            saveDoc(doc, healthCenterXML);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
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

    public synchronized boolean cancelAndRestoreSlot(String appointmentId) {
        try {
            Document doc = loadDocument(healthCenterXML);
            NodeList appointments = doc.getElementsByTagName("appointment");

            for (int i = 0; i < appointments.getLength(); i++) {
                Element a = (Element) appointments.item(i);
                if (a.getAttribute("id").equals(appointmentId)) {
                    updateTag(a, "cancelled", "true");
                    updateTag(a, "isTaken", "false"); // Put it back on the market
                    updateTag(a, "residentId", "");   // Remove the resident
                    updateTag(a, "status", "Available");

                    saveDoc(doc, healthCenterXML);
                    return true;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
}