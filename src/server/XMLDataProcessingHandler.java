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
        Document doc = loadDocument(resXML);

        NodeList nodes = doc.getElementsByTagName("resident");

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

        saveDoc(doc, resXML);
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

    public synchronized List<Schedule> loadSchedules(){

        List<Schedule> list = new ArrayList<>();

        Document doc = loadDocument(schedXML);

        NodeList nodes = doc.getElementsByTagName("schedule");

        for(int i=0;i<nodes.getLength();i++){

            Element e = (Element) nodes.item(i);

            list.add(new Schedule(
                    e.getAttribute("id"),
                    e.getElementsByTagName("doctorId")
                            .item(0).getTextContent(),
                    e.getElementsByTagName("date")
                            .item(0).getTextContent(),
                    e.getElementsByTagName("time").toString()
                            .item(0).getTextContent()
            ));
        }

        return list;
    }

    public synchronized void saveSchedules(List<Schedule> schedules){

        Document doc = loadDocument(schedXML);
        Element root = doc.getDocumentElement();
        root.setTextContent("");

        for(Schedule s : schedules){

            Element sched = doc.createElement("schedule");
            sched.setAttribute("id", s.getScheduleID());

            Element doctor = doc.createElement("doctorId");
            doctor.setTextContent(s.getDoctorID());

            Element date = doc.createElement("date");
            date.setTextContent(s.getDate().toString());

            Element appointment = doc.createElement("appointment");
            appointment.setTextContent(s.getAppointments().toString());

            sched.appendChild(doctor);
            sched.appendChild(date);
            sched.appendChild(appointment);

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
