package client.modelmanager;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;

public class ClientXMLHandler {
    public void createAppointmentFile(String name, String contact, String month, String day, String year, String start, String end) {
        try {
            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = documentBuilderFactory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element rootElement = doc.createElement("healthcenter");
            doc.appendChild(rootElement);

            Element resident = doc.createElement("resident");
            rootElement.appendChild(resident);

            addNode(doc, resident, "name", name);
            addNode(doc, resident, "contact", contact);


            Element appointment = doc.createElement("appointment");
            resident.appendChild(appointment);

            Element date = doc.createElement("date");
            addNode(doc, date, "month", month);
            addNode(doc, date, "day", day);
            addNode(doc, date, "year", year);
            appointment.appendChild(date);

            Element time = doc.createElement("time");
            addNode(doc, time, "start", start);
            addNode(doc, time, "end", end);
            appointment.appendChild(time);

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();

            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

            DOMSource source = new DOMSource();

            StreamResult result = new StreamResult(new File("client_appointment.xml"));
            transformer.transform(source, result);


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addNode(Document doc , Element parent, String tagName, String data) {
        Element node = doc.createElement(tagName);
        node.appendChild(doc.createTextNode(data));
        parent.appendChild(node);
    }
}
