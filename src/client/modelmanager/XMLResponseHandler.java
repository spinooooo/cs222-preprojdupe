package client.modelmanager;

import model.Appointment;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class XMLResponseHandler {

    public List<Appointment> getResidentAppointments(String xmlResponse) {

        List<Appointment> appointments = new ArrayList<>();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            InputSource is = new InputSource(new StringReader(xmlResponse));
            Document doc = builder.parse(is);

            doc.getDocumentElement().normalize();

            // Get all <appointment> elements
            NodeList appointmentNodes = doc.getElementsByTagName("appointment");

            for (int i = 0; i < appointmentNodes.getLength(); i++) {

                Element apptElement = (Element) appointmentNodes.item(i);

                String id = apptElement.getAttribute("id");
                String doctorId = getTagValue(apptElement, "doctorId");
                String residentId = getTagValue(apptElement, "residentId");
                String dateStr = getTagValue(apptElement, "date");
                String startStr = getTagValue(apptElement, "startTime");
                String endStr = getTagValue(apptElement, "endTime");
                String purpose = getTagValue(apptElement, "purpose");
                boolean cancelled = Boolean.parseBoolean(getTagValue(apptElement, "cancelled"));
                boolean isTaken = Boolean.parseBoolean(getTagValue(apptElement, "isTaken"));

                // Convert strings to LocalDate / LocalTime
                LocalDate date = LocalDate.parse(dateStr);
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");
                LocalTime startTime = LocalTime.parse(startStr, timeFormatter);
                LocalTime endTime = LocalTime.parse(endStr, timeFormatter);

                Appointment appointment = new Appointment(
                        id,
                        date,
                        residentId,
                        doctorId,
                        purpose,
                        startTime,
                        endTime
                );

                if (cancelled) {
                    appointment.setCancelled(true);
                }

                if (isTaken) {
                    appointment.setIsTaken(true);
                }

                appointments.add(appointment);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return appointments;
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
                String first = e.getElementsByTagName("firstname").item(0).getTextContent();
                String last = e.getElementsByTagName("lastname").item(0).getTextContent();
                String specialization = e.getElementsByTagName("specialization").item(0).getTextContent();
                String status = e.getElementsByTagName("status").item(0).getTextContent();

                // Combine first and last name
                String fullName = first + " " + last;

                // Return as: [ID, Name, Specialization, Status]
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

    //
    public String getGeneratedPassword(String xmlResponse) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xmlResponse)));
            doc.getDocumentElement().normalize();
            NodeList nl = doc.getElementsByTagName("generatedPassword");
            if (nl.getLength() == 0) return null;
            return nl.item(0).getTextContent().trim();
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
