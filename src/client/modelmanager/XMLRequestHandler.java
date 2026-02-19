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
    public String buildDoctorsListRequest() {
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

    public String buildResidentsListRequest() {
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

    // --- Doctor CRUD / enable-disable builders ---
    // doctorData expected order: [id, name, email, phone, specialty] (adjust if your UI differs)
    public String buildDoctorCreateRequest(String[] doctorData) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "CREATE_DOCTOR");
            doc.appendChild(root);

            Element doctor = doc.createElement("doctor");
            addNode(doc, doctor, "id", safe(doctorData,0));
            addNode(doc, doctor, "name", safe(doctorData,1));
            addNode(doc, doctor, "email", safe(doctorData,2));
            addNode(doc, doctor, "phone", safe(doctorData,3));
            addNode(doc, doctor, "specialty", safe(doctorData,4));
            root.appendChild(doctor);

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

    public String buildDoctorUpdateRequest(String[] doctorData) {
        try {
            // same fields as create; server expected to identify by id
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "UPDATE_DOCTOR");
            doc.appendChild(root);

            Element doctor = doc.createElement("doctor");
            addNode(doc, doctor, "id", safe(doctorData,0));
            addNode(doc, doctor, "name", safe(doctorData,1));
            addNode(doc, doctor, "email", safe(doctorData,2));
            addNode(doc, doctor, "phone", safe(doctorData,3));
            addNode(doc, doctor, "specialty", safe(doctorData,4));
            root.appendChild(doctor);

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

    public String buildDoctorDeleteRequest(String doctorId) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "DELETE_DOCTOR");
            doc.appendChild(root);

            addNode(doc, root, "doctorId", doctorId);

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

    public String buildDoctorEnableRequest(String doctorId) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "ENABLE_DOCTOR");
            doc.appendChild(root);

            addNode(doc, root, "doctorId", doctorId);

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

    public String buildDoctorDisableRequest(String doctorId) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "DISABLE_DOCTOR");
            doc.appendChild(root);

            addNode(doc, root, "doctorId", doctorId);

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

    // --- Resident CRUD / enable-disable builders ---
    // residentData expected order: [id, name, email, phone, address] (adjust if needed)
    public String buildResidentCreateRequest(String[] residentData) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "CREATE_RESIDENT");
            doc.appendChild(root);

            Element resident = doc.createElement("resident");
            addNode(doc, resident, "id", safe(residentData,0));
            addNode(doc, resident, "name", safe(residentData,1));
            addNode(doc, resident, "email", safe(residentData,2));
            addNode(doc, resident, "phone", safe(residentData,3));
            addNode(doc, resident, "address", safe(residentData,4));
            root.appendChild(resident);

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

    public String buildResidentUpdateRequest(String[] residentData) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "UPDATE_RESIDENT");
            doc.appendChild(root);

            Element resident = doc.createElement("resident");
            addNode(doc, resident, "id", safe(residentData,0));
            addNode(doc, resident, "name", safe(residentData,1));
            addNode(doc, resident, "email", safe(residentData,2));
            addNode(doc, resident, "phone", safe(residentData,3));
            addNode(doc, resident, "address", safe(residentData,4));
            root.appendChild(resident);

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

    public String buildResidentDeleteRequest(String residentId) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "DELETE_RESIDENT");
            doc.appendChild(root);

            addNode(doc, root, "residentId", residentId);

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

    public String buildResidentEnableRequest(String residentId) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "ENABLE_RESIDENT");
            doc.appendChild(root);

            addNode(doc, root, "residentId", residentId);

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

    public String buildResidentDisableRequest(String residentId) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("request");
            root.setAttribute("type", "DISABLE_RESIDENT");
            doc.appendChild(root);

            addNode(doc, root, "residentId", residentId);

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

    // small helper to avoid index OOB
    private String safe(String[] arr, int idx) {
        if (arr == null) return "";
        if (idx < 0 || idx >= arr.length) return "";
        return arr[idx] == null ? "" : arr[idx];
    }

    private void addNode(Document doc , Element parent, String tagName, String data) {
        Element node = doc.createElement(tagName);
        node.appendChild(doc.createTextNode(data));
        parent.appendChild(node);
    }
}
