package client.xml;

import client.model.Appointment;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.time.format.DateTimeFormatter;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class XMLRequestBuilder {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Build XML string for creating a new appointment using DOM
     */
    public static String buildCreateAppointmentRequest(Appointment appointment) {
        try {
            // Create a new DOM document
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.newDocument();

            // Root element <request type="createAppointment">
            Element root = doc.createElement("request");
            root.setAttribute("type", "createAppointment");
            doc.appendChild(root);

            // <appointment>
            Element apptElem = doc.createElement("appointment");
            root.appendChild(apptElem);

            // Child elements
            createElementWithText(doc, apptElem, "date", appointment.getDate().format(DATE_FORMAT));
            createElementWithText(doc, apptElem, "residentID", appointment.getResidentID());
            createElementWithText(doc, apptElem, "doctorID", appointment.getDoctorID());
            createElementWithText(doc, apptElem, "serviceType", appointment.getServiceType());
            createElementWithText(doc, apptElem, "startTime", appointment.getStartTime().format(TIME_FORMAT));
            createElementWithText(doc, apptElem, "endTime", appointment.getEndTime().format(TIME_FORMAT));

            // Convert DOM to string
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));

            return writer.toString();

        } catch (ParserConfigurationException | javax.xml.transform.TransformerException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void createElementWithText(Document doc, Element parent, String tag, String text) {
        Element elem = doc.createElement(tag);
        elem.appendChild(doc.createTextNode(text != null ? text : ""));
        parent.appendChild(elem);
    }
}