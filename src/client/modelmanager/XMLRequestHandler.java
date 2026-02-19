package client.modelmanager;

import model.Appointment;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.List;

public class XMLRequestHandler {
    /*
    SAMPLE String output nito:
    <request type="BOOK_APPOINTMENT">
        <appointment appID="A102">
            <resident>R001</resident>
            <doctor>D005</doctor>
            <purpose>General Checkup</purpose>
            <isCancelled>false</isCancelled>
            <date>
                <month>FEBRUARY</month>
                <day>18</day>
                <year>2026</year>
            </date>
            <time>
                <start>13:00</start>
                <end>14:00</end>
            </time>
        </appointment>
    </request>
     */
    public String buildCreateAppointmentRequest(Appointment appointment) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "BOOK_APPOINTMENT");
            doc.appendChild(root);

            addNode(doc, root, "residentId", appointment.getResidentID());
            addNode(doc, root, "doctorId", appointment.getDoctorID());
            addNode(doc, root, "date", appointment.getDate().toString());
            addNode(doc, root, "startTime", appointment.getStartTime().toString());
            addNode(doc, root, "endTime", appointment.getEndTime().toString());
            addNode(doc, root, "purpose", appointment.getServiceType());

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));

            return writer.toString().replaceAll("\n|\r", "");

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    /*
    <request type="GET_RES_APPOINTMENTS">
        <residentID>R1234</residentID>
    </request>
     */
    public String buildGetResidentAppointmentsRequest(String residentID) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "GET_RES_APPOINTMENTS");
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

    /*
    <request type="CANCEL_APPOINTMENT">
        <appointmentID>A-1234</appointmentID>
    </request>
     */
    public String buildCancelAppointmentRequest(String appointmentID) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "CANCEL_APPOINTMENT");
            doc.appendChild(root);

            addNode(doc, root, "appointmentID", appointmentID);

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

    /*
    <request type="REMOVE_APPOINTMENT">
        <appointmentID>A-1234</appointmentID>
    </request>
     */
    public String buildRemoveAppointmentRequest(String appointmentID) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "REMOVE_APPOINTMENT");
            doc.appendChild(root);

            addNode(doc, root, "appointmentID", appointmentID);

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

    /*
    Sample output:
    <request type="GET_DOCTOR_SCHEDULE">
        <schedule doctorID="D001">
            <month>2</month>
        </schedule>
    </request>
    */

    public String getDoctorSchedule(String drID, String month){
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "GET_DOCTOR_SCHEDULE");
            doc.appendChild(root);

            Element scheduleElem = doc.createElement("schedule");
            scheduleElem.setAttribute("doctorID", drID);
            root.appendChild(scheduleElem);

            addNode(doc, scheduleElem, "month", month);

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();

            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));

            return writer.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String createDoctorSchedule (String drID, String month, List<String> availablesDays){
        try{
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "CREATE_SCHEDULE");
            doc.appendChild(root);

            Element scheduleElem = doc.createElement("schedule");
            scheduleElem.setAttribute("doctorID", drID);
            root.appendChild(scheduleElem);

            addNode(doc, scheduleElem, "month", month);

            Element daysElem = doc.createElement("availableDays");

            for (String day: availablesDays){
                addNode(doc, daysElem, "day", day);
            }

            scheduleElem.appendChild(daysElem);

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


    /*
    Sample Output:
    <request type="UPDATE_SCHEDULE">
        <schedule doctorID="D001">
            <month>2</month>
            <availableDays>
                <day>1</day>
                <day>2</day>
                <day>8</day>
                <day>22</day>
            </availableDays>
        </schedule>
    </request>

    */
    public String updateDoctorSchedule(String drID, String month, List<String> days){
        try{
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "UPDATE_SCHEDULE");
            doc.appendChild(root);

            Element scheduleElem = doc.createElement("schedule");
            scheduleElem.setAttribute("doctorID", drID);
            root.appendChild(scheduleElem);

            addNode(doc, scheduleElem, "month", month);

            Element daysElem = doc.createElement("availableDays");

            for (String day: days){
                addNode(doc, daysElem, "day", day);
            }

            scheduleElem.appendChild(daysElem);

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();

            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));

            return writer.toString();
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }


    /*
    Sample Output:
    <request type="GET_DOCTORS"/>
    */
    //gets list of doctors from the server
    public String buildDoctorsListResponse() {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "GET_DOCTORS");
            doc.appendChild(root);

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();

            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));

            return writer.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /*
    Sample Output:
    <request type="GET_RESIDENTS"/>
    */

    public String buildResidentsListResponse() {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "GET_RESIDENTS");
            doc.appendChild(root);

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();

            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");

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
