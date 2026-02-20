package server;

import model.*;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.w3c.dom.Document;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class XMLDataProcessingHandler {
    private final String BASE =
            System.getProperty("user.dir") + File.separator + "res" + File.separator;

    private String docXML = BASE + "docUsers.xml";
    private String resXML = BASE + "resUsers.xml";
    private String schedXML = BASE + "schedules.xml";
    private String healthXML = BASE + "healthcenter.xml";
    private String adminXML = BASE + "admins.xml";

    public XMLDataProcessingHandler() {
        System.out.println("[XML] user.dir = " + System.getProperty("user.dir"));
        System.out.println("[XML] resXML path = " + resXML);
    }

    private Document loadDocument(String filename) {

        try {
            File file = new File(filename);
            if (!file.exists()){

                createEmptyDoc(filename);
            }
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();

            return builder.parse(file);
        } catch (ParserConfigurationException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (SAXException e) {
            throw new RuntimeException(e);
        }
    }

    private void createEmptyDoc (String filename) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();

            Document doc = builder.newDocument();

            Element root = doc.createElement("records");
            doc.appendChild(root);

            saveDoc(doc, filename);
        } catch (ParserConfigurationException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveDoc(Document doc, String filename) {
        try {
            File outFile = new File(filename);

            File parent = outFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");

            transformer.transform(new DOMSource(doc), new StreamResult(outFile));

        } catch (TransformerException e) {
            throw new RuntimeException(e);
        }
    }

    private Document loadHealthCenterDocument() {
        try {
            File file = new File(healthXML);
            if (!file.exists()) createEmptyHealthCenterDoc();

            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            return builder.parse(file);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void createEmptyHealthCenterDoc() {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("healthcenter");
            doc.appendChild(root);

            saveDoc(doc, healthXML);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized List<Resident> loadResidents() {
        List<Resident> residents = new ArrayList<>();
        Document doc = loadDocument(resXML);

        NodeList nodes = doc.getElementsByTagName("resident");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);

            String id = e.getAttribute("id");
            String first = getText(e, "firstname");
            String last = getText(e, "lastname");
            String status = getText(e, "status");

            // read password
            String password = getText(e, "password");
            if (password == null) password = "";

            //
            residents.add(new Resident(id, first, last, password, status));
        }

        return residents;
    }


    public synchronized List<Doctor> loadDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        Document doc = loadDocument(docXML);

        NodeList nodes = doc.getElementsByTagName("doctor");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            String status = e.getElementsByTagName("status").item(0).getTextContent();
            // Set default status if empty
            if (status == null || status.trim().isEmpty()) {
                status = "ACTIVE";
            }

            Doctor doctor = new Doctor(e.getElementsByTagName("firstname").item(0).getTextContent(),
                    e.getElementsByTagName("lastname").item(0).getTextContent(),
                    e.getAttribute("id"),
                    e.getElementsByTagName("specialization").item(0).getTextContent(),
                    status);

            // Load password if it exists, otherwise generate one
            String password = getText(e, "password");
            if (password == null || password.trim().isEmpty()) {
                password = PasswordGenerator.generateDoctorPassword();
            }
            doctor.setPassword(password);

            doctors.add(doctor);
        }

        // Save back to ensure all doctors have passwords and proper status in the XML
        saveDoctors(doctors);

        return doctors;
    }

    public synchronized List<Admin> loadAdmins() {
        ensureFileExists(adminXML);

        List<Admin> admins = new ArrayList<>();
        Document doc = loadDocument(adminXML);

        NodeList nodes = doc.getElementsByTagName("admin");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);

            String id = e.getAttribute("id");
            String first = getText(e, "firstname");
            String last  = getText(e, "lastname");
            String pass  = getText(e, "password");

            admins.add(new Admin(id, first, last, pass));
        }
        return admins;
    }

    private String getText(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        if (list == null || list.getLength() == 0 || list.item(0) == null) return "";
        return list.item(0).getTextContent();
    }



    public synchronized void saveResidents(List<Resident> resident){

        Document doc = loadDocument(resXML);
        Element root = doc.getDocumentElement();

        root.setTextContent(""); // clear file

        for(Resident r : resident){

            Element user = doc.createElement("resident");
            user.setAttribute("id", String.valueOf(r.getID()));

            Element fName = doc.createElement("firstname");
            fName.setTextContent(r.getFirstName());

            Element lName = doc.createElement("lastname");
            lName.setTextContent(r.getLastName());


            Element pass = doc.createElement("password");
            pass.setTextContent(r.getPassword() == null ? "" : r.getPassword());

            Element status = doc.createElement("status");
            status.setTextContent(r.getStatus());

            user.appendChild(fName);
            user.appendChild(lName);
            user.appendChild(pass);
            user.appendChild(status);

            root.appendChild(user);
        }

        saveDoc(doc, resXML);
    }

    public synchronized boolean processBooking(String residentId, String doctorName, String date, String time, String purpose, String scheduleId) {
        try {
            // 1. Update appointments.xml
            Document apptDoc = loadDocument(healthXML);
            Element apptRoot = apptDoc.getDocumentElement();

            Element newAppt = apptDoc.createElement("appointment");
            newAppt.setAttribute("id", "A-" + System.currentTimeMillis()); // Generate unique ID

            addNode(apptDoc, newAppt, "residentId", residentId);
            addNode(apptDoc, newAppt, "doctorName", doctorName);
            addNode(apptDoc, newAppt, "date", date);
            addNode(apptDoc, newAppt, "time", time);
            addNode(apptDoc, newAppt, "purpose", purpose);
            addNode(apptDoc, newAppt, "status", "PENDING");

            apptRoot.appendChild(newAppt);
            saveDoc(apptDoc, healthXML);

            // 2. Update schedules.xml to mark as TAKEN
            Document schedDoc = loadDocument(schedXML);
            NodeList schedules = schedDoc.getElementsByTagName("schedule");

            for (int i = 0; i < schedules.getLength(); i++) {
                Element schedEl = (Element) schedules.item(i);
                if (schedEl.getAttribute("id").equals(scheduleId)) {
                    // Find or create the <taken> tag
                    NodeList takenTags = schedEl.getElementsByTagName("taken");
                    if (takenTags.getLength() > 0) {
                        takenTags.item(0).setTextContent("true");
                    } else {
                        Element taken = schedDoc.createElement("taken");
                        taken.setTextContent("true");
                        schedEl.appendChild(taken);
                    }
                    break;
                }
            }
            saveDoc(schedDoc, schedXML);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Helper needed for the code above
    private void addNode(Document doc, Element parent, String tag, String value) {
        Element node = doc.createElement(tag);
        node.setTextContent(value);
        parent.appendChild(node);
    }

    public synchronized void saveDoctors(List<Doctor> doctors){

        Document doc = loadDocument(docXML);
        Element root = doc.getDocumentElement();

        root.setTextContent(""); // clear file

        for(Doctor d : doctors){

            Element user = doc.createElement("doctor");
            user.setAttribute("id", d.getID());

            Element fName = doc.createElement("firstname");
            fName.setTextContent(d.getFirstName());

            Element lName = doc.createElement("lastname");
            lName.setTextContent(d.getLastName());

            Element spe = doc.createElement("specialization");
            spe.setTextContent(d.getSpecialization());

            Element status = doc.createElement("status");
            status.setTextContent(d.getStatus());

            Element pass = doc.createElement("password");
            pass.setTextContent(d.getPassword() != null ? d.getPassword() : "");

            user.appendChild(fName);
            user.appendChild(lName);
            user.appendChild(spe);
            user.appendChild(status);
            user.appendChild(pass);

            root.appendChild(user);
        }

        saveDoc(doc, docXML);
    }

    public synchronized void saveAdmin(List<Admin> admins) {
        ensureFileExists(adminXML);

        Document doc = loadDocument(adminXML);
        Element root = doc.getDocumentElement();
        root.setTextContent("");

        for (Admin a : admins) {
            Element user = doc.createElement("admin");
            user.setAttribute("id", a.getAdminID());

            Element fName = doc.createElement("firstname");
            fName.setTextContent(a.getFirstName());

            Element lName = doc.createElement("lastname");
            lName.setTextContent(a.getLastName());

            Element pass = doc.createElement("password");
            pass.setTextContent(a.getPassword());

            user.appendChild(fName);
            user.appendChild(lName);
            user.appendChild(pass);

            root.appendChild(user);
        }

        saveDoc(doc, adminXML);
    }


    private void ensureFileExists(String filename) {
        File f = new File(filename);

        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        if (!f.exists()) {
            createEmptyDoc(filename);
        }
    }

    public synchronized List<Schedule> loadSchedules(File schedXML) {
        List<Schedule> list = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(schedXML);
            doc.getDocumentElement().normalize();

            NodeList nodes = doc.getElementsByTagName("schedule");

            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");

            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);

                String scheduleID = e.getAttribute("id");
                // Use getText helper to prevent NullPointerException
                String doctorID = getText(e, "doctorId");
                String doctorName = getText(e, "doctorName"); // Added for UI compatibility
                String dateStr = getText(e, "date");

                LocalDate date = dateStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dateStr, dateFormatter);

                List<Appointment> appointments = new ArrayList<>();
                NodeList apptNodes = e.getElementsByTagName("appointment");

                for (int j = 0; j < apptNodes.getLength(); j++) {
                    Element apptElement = (Element) apptNodes.item(j);
                    String appId = apptElement.getAttribute("id");

                    // Safe extraction for appointment fields
                    String residentID = getText(apptElement, "residentId");
                    String serviceType = getText(apptElement, "purpose");
                    String apptDateStr = getText(apptElement, "date");
                    String startStr = getText(apptElement, "startTime");
                    String endStr = getText(apptElement, "endTime");
                    boolean cancelled = Boolean.parseBoolean(getText(apptElement, "cancelled"));

                    LocalDate apptDate = apptDateStr.isEmpty() ? date : LocalDate.parse(apptDateStr, dateFormatter);
                    LocalTime startTime = startStr.isEmpty() ? LocalTime.NOON : LocalTime.parse(startStr, timeFormatter);
                    LocalTime endTime = endStr.isEmpty() ? LocalTime.NOON.plusHours(1) : LocalTime.parse(endStr, timeFormatter);

                    // Include doctorName in the Appointment constructor if your model was updated
                    Appointment appt = new Appointment(appId, apptDate, residentID, doctorID, doctorName, serviceType, startTime, endTime);
                    if (cancelled) appt.setCancelled(true);

                    appointments.add(appt);
                }

                Schedule schedule = new Schedule(scheduleID, doctorID, date, appointments);
                list.add(schedule);
            }
        } catch (Exception ex) {
            System.err.println("[XML] Error loading schedules: " + ex.getMessage());
            ex.printStackTrace();
        }
        return list;
    }

    public synchronized List<Schedule> loadSchedules() {
        return loadSchedules(new File(this.schedXML));
    }

    public synchronized void saveSchedules(List<Schedule> schedules) {
        Document doc = loadDocument(schedXML);
        Element root = doc.getDocumentElement();
        root.setTextContent("");

        for (Schedule s : schedules) {
            Element sched = doc.createElement("schedule");
            sched.setAttribute("id", s.getScheduleID());

            Element doctor = doc.createElement("doctorId");
            doctor.setTextContent(s.getDoctorID());

            Element date = doc.createElement("date");
            date.setTextContent(s.getDate().toString());

            // container
            Element appointmentsElem = doc.createElement("appointments");

            for (Appointment a : s.getAppointments()) {
                Element appt = doc.createElement("appointment");
                appt.setAttribute("id", a.getAppointmentID());

                Element residentId = doc.createElement("residentId");
                residentId.setTextContent(a.getResidentID());

                Element purpose = doc.createElement("purpose");
                purpose.setTextContent(a.getServiceType());

                Element apptDate = doc.createElement("date");
                apptDate.setTextContent(a.getDate().toString());

                Element startTime = doc.createElement("startTime");
                startTime.setTextContent(a.getStartTime().toString());

                Element endTime = doc.createElement("endTime");
                endTime.setTextContent(a.getEndTime().toString());

                Element cancelled = doc.createElement("cancelled");
                cancelled.setTextContent(String.valueOf(a.isCancelled()));

                appt.appendChild(residentId);
                appt.appendChild(purpose);
                appt.appendChild(apptDate);
                appt.appendChild(startTime);
                appt.appendChild(endTime);
                appt.appendChild(cancelled);

                appointmentsElem.appendChild(appt);
            }

            sched.appendChild(doctor);
            sched.appendChild(date);
            sched.appendChild(appointmentsElem);

            root.appendChild(sched);
        }

        saveDoc(doc, schedXML);
    }


    public synchronized List<Appointment> loadAppointments() {
        List<Appointment> list = new ArrayList<>();

        Document doc = loadDocument(healthXML);

        NodeList nodes = doc.getElementsByTagName("appointment");

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        // Ensure this matches your XML time format (H:mm or HH:mm)
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            try {
                String id = e.getAttribute("id");
                String residentID = getText(e, "residentId");
                String doctorID = getText(e, "doctorId");

                // NEW: Extract the doctorName tag we recently added to saving
                String doctorName = getText(e, "doctorName");

                String dateStr = getText(e, "date");
                String startTimeStr = getText(e, "starttime");
                String endTimeStr = getText(e, "endtime");
                String serviceType = getText(e, "status");

                LocalDate date = LocalDate.parse(dateStr, dateFormatter);
                LocalTime startTime = LocalTime.parse(startTimeStr, timeFormatter);
                LocalTime endTime = LocalTime.parse(endTimeStr, timeFormatter);

                // Updated constructor call to include doctorName
                Appointment appt = new Appointment(id, date, residentID, doctorID, doctorName, serviceType, startTime, endTime);

                // Load statuses
                if ("true".equalsIgnoreCase(getText(e, "cancelled"))) {
                    appt.setCancelled(true);
                }
                if ("true".equalsIgnoreCase(getText(e, "isTaken"))) {
                    appt.setIsTaken(true);
                }

                list.add(appt);
            } catch (Exception ex) {
                System.err.println("[XML] Error loading appointment: " + ex.getMessage());
            }
        }
        return list;
    }

    public synchronized void saveAppointments(List<Appointment> appointments) {

        Document doc = loadHealthCenterDocument();
        Element root = doc.getDocumentElement();

        // clear old entries
        root.setTextContent("");

        for (Appointment a : appointments) {

            Element resident = doc.createElement("resident");

            // resident id in Appointmen
            Element id = doc.createElement("id");
            id.setTextContent(a.getResidentID());
            resident.appendChild(id);


            Element name = doc.createElement("name");
            name.setTextContent("");
            resident.appendChild(name);

            Element contact = doc.createElement("contact");
            contact.setTextContent("");
            resident.appendChild(contact);

            Element date = doc.createElement("date");
            date.setTextContent(String.valueOf(a.getDate()));
            resident.appendChild(date);

            Element startTime = doc.createElement("startTime");
            startTime.setTextContent(String.valueOf(a.getStartTime()));
            resident.appendChild(startTime);

            Element endTime = doc.createElement("endTime");
            endTime.setTextContent(String.valueOf(a.getEndTime()));
            resident.appendChild(endTime);

            Element purpose = doc.createElement("purpose");
            purpose.setTextContent(a.getServiceType());
            resident.appendChild(purpose);

            root.appendChild(resident);
        }

        saveDoc(doc, healthXML);
    }


}
