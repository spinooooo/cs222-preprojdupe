package server;

import client.model.*;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class XMLDataProcessingHandler {
    private final String BASE = System.getProperty("user.dir") + File.separator + "res" + File.separator;

    private String healthCenterXML = BASE + "appointments.xml"; // Shared: Sched/Appt/Docs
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
                    getText(e, "firstName"),
                    getText(e, "lastName"),
                    getText(e, "middleName"),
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
                String startStr = !getText(e, "startTime").isEmpty() ? getText(e, "startTime") : getText(e, "starttime");
                String endStr = !getText(e, "endTime").isEmpty() ? getText(e, "endTime") : getText(e, "endtime");

                String doctorId = getText(e, "doctorId");
                String doctorName = getText(e, "doctorName");

                if (doctorName.startsWith("d-")) {
                    String temp = doctorId;
                    doctorId = doctorName;
                    doctorName = temp;
                }


                Appointment a = new Appointment(
                        e.getAttribute("id"),
                        LocalDate.parse(getText(e, "date")),
                        getText(e, "residentId"),
                        doctorName,
                        doctorId,
                        getText(e, "serviceType"),
                        TimeParser.parse(startStr),
                        TimeParser.parse(endStr),
                        Boolean.parseBoolean(getText(e, "isTaken"))
                );
                // Add this to help filtering:
                // a.setTaken(Boolean.parseBoolean(getText(e, "isTaken")));
                list.add(a);
            } catch (Exception ex) { /* Skip malformed */ }
        }
        return list;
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
                    getText(e, "firstName"),
                    getText(e, "lastName"),
                    getText(e, "middleName"),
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
            addNode(doc, user, "firstName", r.getFirstName());
            addNode(doc, user, "lastName", r.getLastName());
            addNode(doc, user, "middleName", r.getMiddleName());
            addNode(doc, user, "password", r.getPassword());
            addNode(doc, user, "status", r.getStatus());
            addNode(doc, user, "gender", r.getGender());
            addNode(doc, user, "address", r.getAddress());
            addNode(doc, user, "phone", r.getPhone());
            addNode(doc, user, "dob", r.getDob() != null ? r.getDob().toString() : "");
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
            addNode(doc, docEl, "firstName", d.getFirstName());
            addNode(doc, docEl, "lastName", d.getLastName());
            addNode(doc, docEl, "middleName", d.getMiddleName());
            addNode(doc, docEl, "specialization", d.getSpecialization());
            addNode(doc, docEl, "status", d.getStatus());
            addNode(doc, docEl, "password", d.getPassword());
            addNode(doc, docEl, "gender", d.getGender());
            addNode(doc, docEl, "address", d.getAddress());
            addNode(doc, docEl, "phone", d.getPhone());
            addNode(doc, docEl, "dob", d.getDob() != null ? d.getDob().toString() : "");
            root.appendChild(docEl);
        }
        saveDoc(doc, docXML);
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
            addNode(doc, appt, "date", String.valueOf(a.getDate()));
            addNode(doc, appt, "residentId", a.getResidentID());
            addNode(doc, appt, "doctorName", a.getDoctorName());
            addNode(doc, appt, "doctorId", a.getDoctorID());
            addNode(doc, appt, "serviceType", a.getServiceType());
            addNode(doc, appt, "startTime", String.valueOf(a.getStartTime()));
            addNode(doc, appt, "endTime", String.valueOf(a.getEndTime()));
            addNode(doc, appt, "isTaken", String.valueOf(a.isTaken()));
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

    public synchronized boolean addDoctorSchedule(Document requestDoc) {
        try {
            Document doc = loadDocument(healthCenterXML); // appointments.xml
            Element root = doc.getDocumentElement();

            // Extract data sent from the Doctor's client
            String drId = getText(requestDoc.getDocumentElement(), "doctorId");
            String drName = getText(requestDoc.getDocumentElement(), "doctorName");
            String date = getText(requestDoc.getDocumentElement(), "date");
            String start = getText(requestDoc.getDocumentElement(), "startTime");
            String end = getText(requestDoc.getDocumentElement(), "endTime");

            Element appt = doc.createElement("appointment");
            // Generate a unique ID for this specific time slot
            appt.setAttribute("id", "APPT-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 999));

            addNode(doc, appt, "date", date);
            addNode(doc, appt, "residentId", ""); // New slots have no resident yet
            addNode(doc, appt, "doctorName", drName);
            addNode(doc, appt, "doctorId", drId);
            addNode(doc, appt, "serviceType", "Available");
            addNode(doc, appt, "startTime", start);
            addNode(doc, appt, "endTime", end);
            addNode(doc, appt, "isTaken", "false");

            root.appendChild(appt);
            saveDoc(doc, healthCenterXML);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public synchronized boolean deleteAppointmentById(String appointmentId) {
        try {
            Document doc = loadDocument(healthCenterXML);
            NodeList nodes = doc.getElementsByTagName("appointment");

            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);
                if (e.getAttribute("id").equals(appointmentId)) {
                    // Safety check: Don't delete if a resident already booked it!
                    if ("true".equals(getText(e, "isTaken"))) {
                        return false;
                    }
                    e.getParentNode().removeChild(e);
                    saveDoc(doc, healthCenterXML);
                    return true;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public synchronized boolean processBooking(String appointmentId, String residentId, String serviceType) {
        try {
            Document doc = loadDocument(healthCenterXML);
            NodeList appointments = doc.getElementsByTagName("appointment");

            for (int i = 0; i < appointments.getLength(); i++) {
                Element apptEl = (Element) appointments.item(i);

                if (apptEl.getAttribute("id").equals(appointmentId)) {
                    // Prevent double-booking if two people click at once
                    if ("true".equals(getText(apptEl, "isTaken"))) return false;

                    updateTag(apptEl, "residentId", residentId);
                    updateTag(apptEl, "serviceType", serviceType);
                    updateTag(apptEl, "isTaken", "true");

                    saveDoc(doc, healthCenterXML);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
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
                    updateTag(a, "serviceType", "Available");

                    saveDoc(doc, healthCenterXML);
                    return true;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
}