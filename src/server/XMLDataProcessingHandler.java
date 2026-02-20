package server;

import model.*;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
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
import java.io.StringReader;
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
    private String appointXML = BASE + "appointments.xml";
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
            Document apptDoc = loadDocument(appointXML);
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
            saveDoc(apptDoc, appointXML);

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
                String doctorID = e.getElementsByTagName("doctorId").item(0).getTextContent();
                String dateStr = e.getElementsByTagName("date").item(0).getTextContent();
                LocalDate date = LocalDate.parse(dateStr, dateFormatter);

                // load appointments for this schedule
                List<Appointment> appointments = new ArrayList<>();
                NodeList apptNodes = e.getElementsByTagName("appointment");
                for (int j = 0; j < apptNodes.getLength(); j++) {
                    Element apptElement = (Element) apptNodes.item(j);
                    String appId = apptElement.getAttribute("id");
                    String residentID = apptElement.getElementsByTagName("residentId").item(0).getTextContent();
                    String serviceType = apptElement.getElementsByTagName("purpose").item(0).getTextContent();
                    LocalDate apptDate = LocalDate.parse(apptElement.getElementsByTagName("date").item(0).getTextContent(), dateFormatter);
                    LocalTime startTime = LocalTime.parse(apptElement.getElementsByTagName("startTime").item(0).getTextContent(), timeFormatter);
                    LocalTime endTime = LocalTime.parse(apptElement.getElementsByTagName("endTime").item(0).getTextContent(), timeFormatter);
                    boolean cancelled = Boolean.parseBoolean(apptElement.getElementsByTagName("cancelled").item(0).getTextContent());

                    Appointment appt = new Appointment(appId, apptDate, residentID, doctorID, serviceType, startTime, endTime);
                    if (cancelled) appt.setCancelled(true);

                    appointments.add(appt);
                }

                Schedule schedule = new Schedule(scheduleID, doctorID, date, appointments);
                list.add(schedule);
            }

        } catch (Exception ex) {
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


    public synchronized List<Appointment> loadAppointments(){

        List<Appointment> list = new ArrayList<>();

        Document doc = loadDocument(appointXML);

        NodeList nodes = doc.getElementsByTagName("appointment");

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");

        for(int i=0;i<nodes.getLength();i++){

            Element e = (Element) nodes.item(i);
            try {
                String id = e.getAttribute("id");
                String residentID = getText(e, "residentId");
                String doctorID = getText(e, "doctorId");
                String dateStr = getText(e, "date");
                String startTimeStr = getText(e, "starttime");
                String endTimeStr = getText(e, "endtime");
                String serviceType = getText(e, "status");

                LocalDate date = LocalDate.parse(dateStr, dateFormatter);
                LocalTime startTime = LocalTime.parse(startTimeStr, timeFormatter);
                LocalTime endTime = LocalTime.parse(endTimeStr, timeFormatter);

                // Correct constructor: id, date, residentID, doctorID, serviceType, startTime, endTime
                Appointment appt = new Appointment(id, date, residentID, doctorID, serviceType, startTime, endTime);

                // Load cancelled status if present
                String cancelledStr = getText(e, "cancelled");
                if ("true".equalsIgnoreCase(cancelledStr)) {
                    appt.setCancelled(true);
                }

                // Load isTaken status if present
                String isTakenStr = getText(e, "isTaken");
                if ("true".equalsIgnoreCase(isTakenStr)) {
                    appt.setIsTaken(true);
                }

                list.add(appt);
            } catch (Exception ex) {
                System.err.println("[XML] Error loading appointment: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        return list;
    }

    public synchronized void saveAppointments(List<Appointment> appointments){

        Document doc = loadDocument(appointXML);
        Element root = doc.getDocumentElement();
        root.setTextContent("");

        for(Appointment a : appointments){

            Element appt = doc.createElement("appointment");
            appt.setAttribute("id", a.getAppointmentID());

            String[][] fields = {
                    {"residentId", a.getResidentID()},
                    {"doctorId", a.getDoctorID()},
                    {"date", String.valueOf(a.getDate())},
                    {"starttime", String.valueOf(a.getStartTime())},
                    {"endtime", String.valueOf(a.getEndTime())},
                    {"status", a.getServiceType()},
                    {"cancelled", String.valueOf(a.isCancelled())},
                    {"isTaken", String.valueOf(a.isTaken())}
            };

            for(String[] f : fields){
                Element el = doc.createElement(f[0]);
                el.setTextContent(f[1]);
                appt.appendChild(el);
            }

            root.appendChild(appt);
        }

        saveDoc(doc, appointXML);
    }



}
