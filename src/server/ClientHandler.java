package server;

import client.modelmanager.*;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable{

    private Socket socket;
    private AppointmentManager appointmentManager;
    private ScheduleManager scheduleManager;
    private AdminManager adminManager;
    private DoctorManager doctorManager;
    private ResidentManager residentManager;

    public ClientHandler (Socket socket) {
        this.socket = socket;
        appointmentManager = new AppointmentManager();
        adminManager = new AdminManager();
        scheduleManager = new ScheduleManager();
        doctorManager = new DoctorManager();
        residentManager = new ResidentManager();
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );
                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true
                );
                ){
            String reqXML;
            while ((reqXML = in.readLine()) != null) {
                    Request request = parseRequest(reqXML);
                    Response response = processRequest(request);
                    String resXML = convertResponseToXML(response);
                out.println(resXML);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Response processRequest(Request request) {
        if (request == null) {
            return new Response(false, "Invalid format", null);
        }
            /* TODO: Needed fixes for this method
            * 1. Calling of the Manager Classes in the appointments and schedules
            * 2. CASE USER_LOGIN  */
        try {
            switch (request.getOperation()) {
                case "BOOK_APPOINTMENT":
                    boolean booked = appointmentManager.addAppointment(request.getData());
                return new Response(booked, booked ? "Booking Successful" : "Slot taken", null);

                case "CANCEL_APPOINTMENT":
                    appointmentManager.removeAppointment(request.getData());
                    return new Response(true, "Appointment Cancelled", null);

                case "CREATE_SCHEDULE":
                    return new Response(true, "Schedule Created", null);

                case "SEARCH_SCHEDULE":
                    String schedules = scheduleManager.findScheduleById(request.getData());
                    return new Response(true, "Schedules Retrieved", schedules);

                case "LOGIN":
                    boolean valid = false;
                    return new Response(valid, valid ? "Login Successful" : "Invalid Credentials", null);

                default:
                    return new Response(false, "Unknown Request Action", null);


            }

        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Server Error: " + e.getMessage(), null);
        }
    }

    private Request parseRequest(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            InputSource is = new InputSource(new StringReader(xml));
            Document doc = builder.parse(is);

            Element root = doc.getDocumentElement();

            String action = root.getAttribute("type"); // gets createAppointment
            String data = root.getTextContent(); // or parse appointment node properly

            return new Request(action, data);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String convertResponseToXML (Response response) {
        return "<response>" +
                "<success>" + response.isSuccess() + "</success>" +
                "<message>" + response.getMessage() + "</message>" +
                "<data>" + response.getData() + "</data>" +
                "</response>";
    }
}
