package client.xml;

import client.model.Appointment;
import client.model.Doctor;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import server.DateParser;
import server.TimeParser;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class XMLResponseHandler {

    public List<Appointment> getResidentAppointments(String xmlResponse) {
        List<Appointment> resApptsList = new ArrayList<>();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputSource is = new InputSource(new StringReader(xmlResponse));
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            NodeList appointmentNodes = doc.getElementsByTagName("appointment");

            for (int i = 0; i < appointmentNodes.getLength(); i++) {
                Element apptElement = (Element) appointmentNodes.item(i);

                String id = apptElement.getAttribute("id");
                String dateStr = getTagValue(apptElement, "date");
                String residentId = getTagValue(apptElement, "residentId");
                String doctorName = getTagValue(apptElement, "doctorName");
                String doctorId = getTagValue(apptElement, "doctorId");
                String serviceType = getTagValue(apptElement, "serviceType");
                String startStr = getTagValue(apptElement, "startTime");
                String endStr = getTagValue(apptElement, "endTime");
                String isTakenStr = getTagValue(apptElement, "isTaken");

                LocalDate date = DateParser.parse(dateStr);
                LocalTime startTime = TimeParser.parse(startStr);
                LocalTime endTime = TimeParser.parse(endStr);
                boolean isTaken = Boolean.parseBoolean(isTakenStr);

                // 2. CALL THE UPDATED 8-PARAMETER CONSTRUCTOR
                Appointment appointment = new Appointment(
                        id,
                        date,
                        residentId,
                        doctorId,
                        doctorName, // Pass the name here
                        serviceType,
                        startTime,
                        endTime,
                        isTaken
                );

                resApptsList.add(appointment);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return resApptsList;
    }


    public boolean isSuccess(String xmlResponse) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            InputSource is = new InputSource(new StringReader(xmlResponse));
            Document doc = builder.parse(is);

            String successText = doc.getElementsByTagName("success")
                    .item(0)
                    .getTextContent();

            return Boolean.parseBoolean(successText);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String getTagValue(Element parent, String tagName) {
        NodeList nodeList = parent.getElementsByTagName(tagName);
        if (nodeList.getLength() == 0) return "";
        return nodeList.item(0).getTextContent();
    }

    public List<Appointment> parseListOfAppointments(String response) {
        List<Appointment> openAppointments = new ArrayList<>();

        try {
            Document doc = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(new InputSource(new StringReader(response)));

            NodeList nodes = doc.getElementsByTagName("appointment");

            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);

                String id = e.getAttribute("id");
                String dateString = getTagValue(e, "date");
                String residentId = getTagValue(e, "residentId");
                String doctorId = getTagValue(e, "doctorId");
                String doctorName = getTagValue(e, "doctorName");
                String serviceType = getTagValue(e, "serviceType");
                String startStr = getTagValue(e, "startTime");
                String endStr = getTagValue(e, "endTime");
                String isTakenStr = getTagValue(e, "isTaken");

                // parse strings that need to be parsed
                LocalDate date = LocalDate.parse(dateString);
                LocalTime startTime = LocalTime.parse(startStr);
                LocalTime endTime = LocalTime.parse(endStr);
                boolean isTaken = Boolean.parseBoolean(isTakenStr);

                openAppointments.add(new Appointment(
                        id,
                        date,
                        residentId,
                        doctorId,
                        doctorName,
                        serviceType,
                        startTime,
                        endTime,
                        isTaken
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return openAppointments;
    }
    public Doctor parseDoctor(String xmlDoctor) {
        try {
            Document doc = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(new InputSource(new StringReader(xmlDoctor)));

            Element doctorEl = (Element) doc.getElementsByTagName("doctor").item(0);
            if (doctorEl == null) return null;

            String id = doctorEl.getAttribute("id");

            String firstName = getTagValue(doctorEl, "firstName");
            String lastName = getTagValue(doctorEl, "lastName");
            String middleName = getTagValue(doctorEl, "middleName");
            String specialization = getTagValue(doctorEl, "specialization");
            String status = getTagValue(doctorEl, "status");
            String password = getTagValue(doctorEl, "password");
            String gender = getTagValue(doctorEl, "gender");
            String address = getTagValue(doctorEl, "address");
            String phone = getTagValue(doctorEl, "phone");
            String dobStr = getTagValue(doctorEl, "dob");

            LocalDate dob = LocalDate.parse(dobStr);
            return new Doctor(
                    firstName,
                    lastName,
                    middleName,
                    id,
                    specialization,
                    status,
                    password,
                    gender,
                    address,
                    phone,
                    dob
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    // New: parse list of <doctor> elements into List<String[]>

    public List<String[]> getDoctors(String xmlResponse) {
        List<String[]> list = new ArrayList<>();

        try {
            Document doc = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(new InputSource(new StringReader(xmlResponse)));

            NodeList nodes = doc.getElementsByTagName("doctor");

            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);

                String id = e.getAttribute("id");

                // Using a safe approach for inner tags
                String first = getTagValue(e, "firstname");
                String last = getTagValue(e, "lastname");
                String specialization = getTagValue(e, "specialization");
                String status = getTagValue(e, "status");

                String fullName = (first + " " + last).trim();
                if (fullName.isEmpty()) fullName = "Unknown Doctor";

                list.add(new String[]{id, fullName, specialization, status});
            }

            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    // parse list of <resident> elements into List<String[]>

    public List<String[]> getResidents(String xml) {
        List<String[]> list = new ArrayList<>();

        try {
            Document doc = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(new InputSource(new StringReader(xml)));

            NodeList nodes = doc.getElementsByTagName("resident");

            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);

                String id = e.getAttribute("id");
                String first = e.getElementsByTagName("firstname").item(0).getTextContent();
                String last = e.getElementsByTagName("lastname").item(0).getTextContent();
                String status = e.getElementsByTagName("status").item(0).getTextContent();

                list.add(new String[]{
                        id,
                        first + " " + last,
                        status
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    //parse <residentId>R-0001</residentId> if server returns it

    public String getResidentId(String xmlResponse) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xmlResponse)));
            doc.getDocumentElement().normalize();
            NodeList nl = doc.getElementsByTagName("residentId");
            if (nl.getLength() == 0) return null;
            return nl.item(0).getTextContent();
        } catch (Exception e) {
            return null;
        }
    }

    public String getDoctorId(String xmlResponse) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xmlResponse)));
            doc.getDocumentElement().normalize();
            NodeList nl = doc.getElementsByTagName("doctorId");
            if (nl.getLength() == 0) return null;
            return nl.item(0).getTextContent();
        } catch (Exception e) {
            return null;
        }
    }

    public String getAdminId(String xmlResponse) {
        try {
            Document doc = DocumentBuilderFactory
                    .newInstance()
                    .newDocumentBuilder()
                    .parse(new InputSource(
                            new StringReader(xmlResponse)));
            doc.getDocumentElement().normalize();
            NodeList nl = doc.getElementsByTagName("adminId");
            if (nl.getLength() == 0) return null;
            return nl.item(0).getTextContent();
        } catch (Exception e) {
            return null;
        }
    }
    //parse <message>...</message> if present

    public String getMessage(String xmlResponse) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xmlResponse)));
            doc.getDocumentElement().normalize();
            NodeList nl = doc.getElementsByTagName("message");
            if (nl.getLength() == 0) return null;
            return nl.item(0).getTextContent();
        } catch (Exception e) {
            return null;
        }
    }

    public String extractDoctorId(String xmlResponse) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xmlResponse)));
            doc.getDocumentElement().normalize();
            NodeList nl = doc.getElementsByTagName("doctorId");
            if (nl.getLength() == 0) return null;
            return nl.item(0).getTextContent().trim();
        } catch (Exception e) {
            return null;
        }
    }

    public String extractAdminId(String xmlResponse) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xmlResponse)));
            doc.getDocumentElement().normalize();
            NodeList nl = doc.getElementsByTagName("adminId");
            if (nl.getLength() == 0) return null;
            return nl.item(0).getTextContent().trim();
        } catch (Exception e) {
            return null;
        }
    }

    // Helper: generic parser that collects child element text values (in document order)
    private List<String[]> parseElementList(String xmlResponse, String tagName) throws Exception {
        List<String[]> result = new ArrayList<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        InputSource is = new InputSource(new StringReader(xmlResponse));
        Document doc = builder.parse(is);
        doc.getDocumentElement().normalize();

        NodeList nodes = doc.getElementsByTagName(tagName);
        for (int i = 0; i < nodes.getLength(); i++) {
            Element el = (Element) nodes.item(i);
            NodeList children = el.getChildNodes();
            List<String> values = new ArrayList<>();

            for (int j = 0; j < children.getLength(); j++) {
                Node n = children.item(j);
                if (n.getNodeType() == Node.ELEMENT_NODE) {
                    values.add(n.getTextContent());
                }
            }

            result.add(values.toArray(new String[0]));
        }

        return result;
    }
}
