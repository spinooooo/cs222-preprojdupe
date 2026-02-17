package server;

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

public class XMLDataProcessingHandler {

    private static final String dir = "";

    private Document loadDocument(String filename) {
        try {

            File file = new File(dir + filename);

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            return builder.parse(file);
        } catch (ParserConfigurationException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (SAXException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveDocument (Document doc, String filename) {
        try {
            TransformerFactory tFactory = TransformerFactory.newInstance();
            Transformer transformer = tFactory.newTransformer();

            transformer.setOutputProperty(OutputKeys.INDENT, "yes");

            DOMSource source = new DOMSource(doc);

            StreamResult result = new StreamResult(new File(dir + filename));

            transformer.transform(source, result);
        } catch (TransformerConfigurationException e) {
            throw new RuntimeException(e);
        } catch (TransformerException e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized void addResident(String name, String contact) {
        Document doc = loadDocument("healthcenter.xml");
        Element resident = doc.createElement("resident");

        Element nameElement = doc.createElement("name");
        nameElement.setTextContent(name);
        resident.appendChild(nameElement);

        Element contactElement = doc.createElement("contact");
        contactElement.setTextContent(contact);
        resident.appendChild(contactElement);

        doc.getDocumentElement().appendChild(resident);
        saveDocument(doc, "healthcenter.xml");
    }

    public synchronized void deleteResident(String nameToDelete) {
        Document doc = loadDocument("healthcenter.xml");
        NodeList residents = doc.getElementsByTagName("resident");

        for (int i = 0; i < residents.getLength(); i++) {
            Node residentNode = residents.item(i);

            if (residentNode.getNodeType() == Node.ELEMENT_NODE) {
                Element residentElement = (Element) residentNode;
                String name = residentElement.getElementsByTagName("name").item(0).getTextContent();

                if (name.equalsIgnoreCase(nameToDelete)) {
                    residentNode.getParentNode().removeChild(residentNode);
                }
            }
        }

        saveDocument(doc, "healthcenter.xml");
    }

    public synchronized  void updateResidentContact(String nameToFind, String newContact) {
        Document doc = loadDocument("healthcenter.xml");
        NodeList residents = doc.getElementsByTagName("resident");

        for (int i = 0; i < residents.getLength(); i++) {
            Element resident = (Element) residents.item(i);
            String name = resident.getElementsByTagName("name").item(0).getTextContent();

            if (name.equalsIgnoreCase(nameToFind)) {
                resident.getElementsByTagName("contact").item(0).setTextContent(newContact);
                break;
            }
        }

        saveDocument(doc, "healthcenter.xml");
    }

    public synchronized  String viewAllResidents() {
        Document doc = loadDocument("healthcenter.xml");
        NodeList residents = doc.getElementsByTagName("name");
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < residents.getLength(); i++) {
            sb.append(residents.item(i).getTextContent()).append(", ");
        }

        return sb.toString();

    }

    public synchronized void addAppointment(String residentName, String month, String day, String year, String start, String end) {
        Document doc = loadDocument("healthcenter.xml");
        NodeList residents = doc.getElementsByTagName("resident");

        for (int i = 0; i < residents.getLength(); i++) {

            Element resident = (Element) residents.item(i);
            String name = resident.getElementsByTagName("name").item(0).getTextContent();

            if (name.equalsIgnoreCase(residentName)) {

                Element appointment = doc.createElement("appointment");

                Element date = doc.createElement("date");
                date.appendChild(createSimpleElement(doc, "month", month));
                date.appendChild(createSimpleElement(doc, "day", day));
                date.appendChild(createSimpleElement(doc, "year",  year));
                appointment.appendChild(date);

                Element time = doc.createElement("time");
                time.appendChild(createSimpleElement(doc, "start", start));
                time.appendChild(createSimpleElement(doc, "end", start));
                appointment.appendChild(appointment);
                break;
            }
        }

        saveDocument(doc, "healthcenter.xml");
    }

    private Element createSimpleElement(Document doc, String tagName, String value) {
        Element node = doc.createElement(tagName);
        node.setTextContent(value);
        return node;
    }

    public void mergeClientXML(String clientXmlString) {
        try {
            DocumentBuilderFactory dcFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dcFactory.newDocumentBuilder();
            Document clientDoc = builder.parse(new InputSource(new StringReader(clientXmlString)));

            Node clientResident = clientDoc.getElementsByTagName("resident").item(0);

            if (clientResident != null) {
                Document mainDoc = builder.parse(new File("healthcenter.xml"));
                Node mainRoot = mainDoc.getDocumentElement();
                Node importedNode = mainDoc.importNode(clientResident, true);

                mainRoot.appendChild(importedNode);

                saveDocument(mainDoc, "healthcenter.xml");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
