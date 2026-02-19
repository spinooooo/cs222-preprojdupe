package client.modelmanager;

import model.Appointment;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.LocalDate;
import java.time.LocalTime;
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
                String residentId = getTagValue(apptElement, "residentId"); // optional if server includes it
                String dateStr = getTagValue(apptElement, "date");
                String startStr = getTagValue(apptElement, "startTime");
                String endStr = getTagValue(apptElement, "endTime");
                String purpose = getTagValue(apptElement, "purpose");
                boolean cancelled = Boolean.parseBoolean(getTagValue(apptElement, "cancelled"));

                // Convert strings to LocalDate / LocalTime
                LocalDate date = LocalDate.parse(dateStr); // format: YYYY-MM-DD
                LocalTime startTime = LocalTime.parse(startStr); // format: HH:MM
                LocalTime endTime = LocalTime.parse(endStr);     // format: HH:MM

                Appointment appointment = new Appointment(
                        id,
                        date,
                        residentId,
                        doctorId,
                        purpose,
                        startTime,
                        endTime
                );

                // Override isCancelled since constructor defaults false
                if (cancelled) {
                    appointment.setCancelled(true);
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
}
