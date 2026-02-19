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

    private String docXML = "docUsers.xml";
    private String resXML = "resUsers.xml";
    private String schedXML = "schedules.xml";
    private String appointXML = "appointments.xml";

    private Document loadDocument(String filename) {
        try {
            File file = new File(filename);
            if (!file.exists()){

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
            Transformer transformer = TransformerFactory.newInstance().newTransformer();

            transformer.setOutputProperty(OutputKeys.INDENT, "yes");

            transformer.transform(
                    new DOMSource(doc), new StreamResult(new File(filename))
            );
        } catch (TransformerConfigurationException e) {
            throw new RuntimeException(e);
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
            residents.add(new Resident(e.getAttribute("id"),
                    e.getElementsByTagName("firstname").item(0).getTextContent(),
                    e.getElementsByTagName("lastname").item(0).getTextContent(),
                    e.getElementsByTagName("status").item(0).getTextContent()));
        }
        return residents;
    }

    public synchronized List<Doctor> loadDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        Document doc = loadDocument(docXML);

        NodeList nodes = doc.getElementsByTagName("doctor");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            doctors.add(new Doctor(e.getElementsByTagName("firstname").item(0).getTextContent(),
                    e.getElementsByTagName("lastname").item(0).getTextContent(),
                    e.getAttribute("id"),
                    e.getElementsByTagName("specialization").item(0).getTextContent(),
                    e.getElementsByTagName("status").item(0).getTextContent()));
        }
        return doctors;
    }

    public synchronized List<Admin> loadAdmins() {
        List<Admin> admins = new ArrayList<>();
        Document doc = loadDocument(resXML);

        NodeList nodes = doc.getElementsByTagName("resident");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            admins.add(new Admin(e.getAttribute("id"),
                    e.getElementsByTagName("lastname").item(0).getTextContent(),
                    e.getElementsByTagName("firstname").item(0).getTextContent()));
        }
        return admins;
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

            Element status = doc.createElement("status");
            status.setTextContent(r.getStatus());

            user.appendChild(fName);
            user.appendChild(lName);
            user.appendChild(status);

            root.appendChild(user);
        }

        saveDoc(doc, resXML);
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

            user.appendChild(fName);
            user.appendChild(lName);
            user.appendChild(spe);
            user.appendChild(status);

            root.appendChild(user);
        }

        saveDoc(doc, docXML);
    }

    public synchronized void saveAdmin(List<Admin> admins){

        Document doc = loadDocument(docXML);
        Element root = doc.getDocumentElement();

        root.setTextContent(""); // clear file

        for(Admin a : admins){

            Element user = doc.createElement("doctor");
            user.setAttribute("id", a.getAdminID());

            Element fName = doc.createElement("firstname");
            fName.setTextContent(a.getFirstName());

            Element lName = doc.createElement("lastname");
            lName.setTextContent(a.getLastName());

            user.appendChild(fName);
            user.appendChild(lName);

            root.appendChild(user);
        }

        saveDoc(doc, resXML);
    }

    public synchronized List<Schedule> loadSchedules(File schedXML) {
        List<Schedule> list = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(schedXML);
            doc.getDocumentElement().normalize();

            NodeList nodes = doc.getElementsByTagName("schedule");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // adjust if needed

            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);

                String scheduleID = e.getAttribute("id");
                String doctorID = e.getElementsByTagName("doctorId").item(0).getTextContent();
                String dateStr = e.getElementsByTagName("date").item(0).getTextContent();
                LocalDate date = LocalDate.parse(dateStr, formatter);

                // load appointments for this schedule
                List<Appointment> appointments = new ArrayList<>();
                NodeList apptNodes = e.getElementsByTagName("appointment");
                for (int j = 0; j < apptNodes.getLength(); j++) {
                    Element apptElement = (Element) apptNodes.item(j);
                    String appId = apptElement.getAttribute("id");
                    String residentID = apptElement.getElementsByTagName("residentId").item(0).getTextContent();
                    String serviceType = apptElement.getElementsByTagName("purpose").item(0).getTextContent();
                    LocalDate apptDate = LocalDate.parse(apptElement.getElementsByTagName("date").item(0).getTextContent(), formatter);
                    LocalTime startTime = LocalTime.parse(apptElement.getElementsByTagName("startTime").item(0).getTextContent());
                    LocalTime endTime = LocalTime.parse(apptElement.getElementsByTagName("endTime").item(0).getTextContent());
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

        for(int i=0;i<nodes.getLength();i++){

            Element e = (Element) nodes.item(i);
            /**
            list.add(new Appointment(
                    e.getAttribute("id"),
                    e.getElementsByTagName("residentID")
                            .item(0).getTextContent(),
                    e.getElementsByTagName("doctorID")
                            .item(0).getTextContent(),
                    e.getElementsByTagName("date")
                            .item(0).getTextContent(),
                    e.getElementsByTagName("time")
                            .item(0).getTextContent(),
                    e.getElementsByTagName("status")
                            .item(0).getTextContent()
            ));**/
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
                    {"status", a.getStatus()}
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
