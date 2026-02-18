package client.modelmanager;

import client.model.Appointment;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

public class XMLResponseHandler {
    public List<Appointment> getResidentAppointments(String xmlResponse) {

    }

    public boolean isSuccess(String xmlResponse) {

    }


    //parses doctor into array of string
    public List<String[]> getDoctors(String xml) {
        List<String[]> doctors = new ArrayList<>();

        try {
            Document doc = loadXMLFromString(xml);

            NodeList list = doc.getElementsByTagName("doctor");

            for (int i = 0; i < list.getLength(); i++) {
                Element e = (Element) list.item(i);

                String id = e.getElementsByTagName("id").item(0).getTextContent();
                String name = e.getElementsByTagName("name").item(0).getTextContent();

                doctors.add(new String[]{id, name});
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return doctors;
    }

    //parses residents into array of string
    public List<String[]> getResidents(String xml) {
        List<String[]> residents = new ArrayList<>();

        try {
            Document doc = loadXMLFromString(xml);

            NodeList list = doc.getElementsByTagName("resident");

            for (int i = 0; i < list.getLength(); i++) {
                Element e = (Element) list.item(i);

                String id = e.getElementsByTagName("id").item(0).getTextContent();
                String name = e.getElementsByTagName("name").item(0).getTextContent();

                residents.add(new String[]{id, name});
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return residents;
    }

    private Document loadXMLFromString(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new InputSource(new StringReader(xml)));
    }


}
