package server;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Request implements Serializable {

    private static final long serialVersion = 1L;

    private String operation;
    private String resouce;
    private Map<String,Object> data;
    private String reqID;

    public Request() {}
    private transient Document xmlDocument;

    public Request(String op, String res, Map<String, Object> data, Document xmlDocument){
        this.operation = op;
        this.resouce = res;
        this.data = data;
        this.xmlDocument = xmlDocument;
    }

    public Request(String op, String res) {
        this.operation = op;
        this.resouce = res;
    }

    public List<String> getList(String tagName) {
        List<String> values = new ArrayList<>();
        if (xmlDocument == null) return values;

        NodeList nodes = xmlDocument.getElementsByTagName(tagName);
        for (int i = 0; i < nodes.getLength(); i++) {
            if (nodes.item(i) != null) {
                values.add(nodes.item(i).getTextContent().trim());
            }
        }
        return values;
    }

    // Add these to server.Request
    public String getString(String key) {
        Object val = data.get(key);
        return (val != null) ? val.toString().trim() : "";
    }

    public int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(getString(key));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    public void setReqID(String reqID) {
        this.reqID = reqID;
    }

    public void setResouce(String resouce) {
        this.resouce = resouce;
    }

    public String getOperation() {
        return operation;
    }

    public String getResouce() {
        return resouce;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public String getReqID() {
        return reqID;
    }



}
