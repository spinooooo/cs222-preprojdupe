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
            // create new DOM document. this is required para makagawa ng xml obj string
            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = documentBuilderFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            // this makes <request type="createAppointment"> na kilangan ni server to know which method to use
            Element rootElement = doc.createElement("request");
            rootElement.setAttribute("type", "BOOK_APPOINTMENT");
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
