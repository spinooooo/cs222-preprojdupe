package client.modelmanager;

import client.model.Appointment;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.LocalTime;

public class ClientXMLHandler {
    public String createAppointmentFile(Appointment appointment) {
        try {
            // create new DOM document. this is required para makagawa ng xml obj string
            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = documentBuilderFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            // this makes <request type="createAppointment"> na kilangan ni server to know which method to use
            Element rootElement = doc.createElement("request");
            rootElement.setAttribute("type", "createAppointment");
            doc.appendChild(rootElement);

            // basically create an appointment object (aka element) and sets the appointmentID as its value to make it unique
            Element appointmentElem = doc.createElement("appointment");
            appointmentElem.setAttribute("appID", appointment.getAppointmentID());
            rootElement.appendChild(appointmentElem);

            addNode(doc, appointmentElem, "resident", appointment.getResidentID());
            addNode(doc, appointmentElem, "doctor", appointment.getDoctorID());
            addNode(doc, appointmentElem, "purpose", appointment.getServiceType());
            addNode(doc, appointmentElem, "isCancelled", String.valueOf(appointment.isCancelled()));

            // turn LocalDate obj to string
            LocalDate fullDate = appointment.getDate();
            String month = String.valueOf(fullDate.getMonth());
            String day = String.valueOf(fullDate.getDayOfMonth());
            String year = String.valueOf(fullDate.getYear());

            // add element date to appointment seperated into other values related to date
            Element date = doc.createElement("date");
            addNode(doc, date, "month", month);
            addNode(doc, date, "day", day);
            addNode(doc, date, "year", year);
            appointmentElem.appendChild(date);

            // add time and basically same sa date thing here
            String start = String.valueOf(appointment.getStartTime());
            String end = String.valueOf(appointment.getEndTime());

            Element time = doc.createElement("time");
            addNode(doc, time, "start", start);
            addNode(doc, time, "end", end);
            appointmentElem.appendChild(time);

            // when finished creating the xml, turn into string using this sectikon
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();

            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));

            return writer.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getResidentAppointments(String residentID) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "getResAppointments");
            doc.appendChild(root);

            addNode(doc, root, "residentID", residentID);

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();

            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");


            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));

            return writer.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void addNode(Document doc , Element parent, String tagName, String data) {
        Element node = doc.createElement(tagName);
        node.appendChild(doc.createTextNode(data));
        parent.appendChild(node);
    }
}
