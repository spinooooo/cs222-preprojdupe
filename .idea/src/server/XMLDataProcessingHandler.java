package server;

import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.swing.text.Document;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import java.io.IOException;

public class XMLDataProcessingHandler {

    static void main(String[] args) {
        try {
            DocumentBuilderFactory DFactory = DocumentBuilderFactory.newDefaultInstance();
            DocumentBuilder DBuilder = DFactory.newDocumentBuilder();

            Document document = (Document) DBuilder.parse("");
            NodeList nodeList = (NodeList) document;
            //mate why u no have get tagbyname

            for (int i = 0; i < nodeList.getLength(); i++) {
                Node node = nodeList.item(i);
            }

        } catch (ParserConfigurationException e) {

        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (SAXException e) {
            throw new RuntimeException(e);
        }
    }
    public void parsertest ()  {

        try {
            TransformerFactory allSpark = TransformerFactory.newInstance();
            Transformer optimumPride = allSpark.newTransformer();
        } catch (TransformerConfigurationException e) {
            throw new RuntimeException(e);
        }


    }
}
