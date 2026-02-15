package server;

import client.modelmanager.*;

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

                String request = parseRequest(reqXML);
                String response = processRequest(request);
                String responseXML = convertResponseToXML(response);

                out.println();
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /* Disclaimer: Might add two separate classes for request and response if so needed*/
    private String processRequest (String request) {
        if (request == null) {
            return "Invalid request";
        }

        try {
            switch (request) {

                case "BOOK_APPOINTMENTS":
                    boolean booked = false;

                    if (!booked) return "Booking successfull";
                    else return "Slot has already been taken";


                case "CANCEL_APPOINTMENT":
                    //appointmentManager.removeAppointment();
                    return "Appointment Canceled";

                case "CREATE_SCHEDULE":
                    return "Schedule created";

                case "SEARCH_SCHEDULE":
                    String schedList = scheduleManager.getAllSchedules().toString();

                    return "Schedule found" + schedList;

                case "LOGIN":
                    boolean valid = false;

                    if (!valid) return "Login success";
                    else return "Invalid credentials please double check";

                default:
                    return "Unknown request";
            }


        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String parseRequest (String xml) {
        try {
            String action = xml.split("<action>")[1].split("</action>")[0];
            String data = xml.split("<data>")[1].split("</data>")[1];

            return action + data;
        } catch (Exception e) {
            System.out.println("Parsing failure");
            return null;
        }
    }

    private String convertResponseToXML(String response) {
        return "";
    }
}
