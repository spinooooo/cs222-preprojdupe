package server;

import client.modelmanager.*;
import server.service.*;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable{

    private Socket socket;
    private AppointmentService appointmentService;
    private ScheduleService scheduleService;
    private AdminService adminService;
    private DoctorService doctorService;
    private ResidentService residentService;
    private ServerLogger logger;

    public ClientHandler (Socket socket) {
        this.socket = socket;
        appointmentService = new AppointmentService();
        scheduleService = new ScheduleService();
        adminService = new AdminService();
        doctorService = new DoctorService();
        residentService = new ResidentService();
        logger = ServerLogger.getInstance();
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
        try {
            switch (request.getOperation()) {
                // APPOINTMENT OPERATIONS
                case "BOOK_APPOINTMENT":
                    String resId_book = (String) request.getData().get("residentId");
                    String docId_book = (String) request.getData().get("doctorId");
                    String date_book = (String) request.getData().get("date");
                    String time_book = (String) request.getData().get("time");
                    boolean booked = appointmentService.bookAppointment(
                            resId_book,
                            docId_book,
                            date_book,
                            time_book
                    );
                    logger.log(resId_book, "BOOK_APPOINTMENT",
                            "Doctor: " + docId_book + ", Date: " + date_book + ", Time: " + time_book +
                            " | Status: " + (booked ? "SUCCESS" : "FAILED"));
                    return new Response(booked, booked ? "Booking Successful" : "Slot taken", null);

                case "CANCEL_APPOINTMENT":
                    String appointId_cancel = (String) request.getData().get("appointmentId");
                    boolean cancelled = appointmentService.cancelAppointment(appointId_cancel);
                    logger.log("SYSTEM", "CANCEL_APPOINTMENT",
                            "Appointment ID: " + appointId_cancel + " | Status: " + (cancelled ? "SUCCESS" : "FAILED"));
                    return new Response(cancelled, cancelled ? "Appointment Cancelled" : "Cancellation Failed", null);

                case "REMOVE_APPOINTMENT":
                    String appointId_remove = (String) request.getData().get("appointmentId");
                    appointmentService.deleteAppointment(appointId_remove);
                    logger.log("ADMIN", "REMOVE_APPOINTMENT", "Appointment ID: " + appointId_remove);
                    return new Response(true, "Appointment Removed", null);

                case "GET_RES_APPOINTMENTS":
                    String resId = (String) request.getData().get("residentId");
                    var appointments = appointmentService.getAllAppointments();
                    String appointmentData = appointments.stream()
                            .filter(a -> a.getResidentID().equals(resId))
                            .toString();
                    logger.log(resId, "GET_RES_APPOINTMENTS", "Retrieved " + appointments.size() + " appointments");
                    return new Response(true, "Appointments Retrieved", appointmentData);

                // SCHEDULE OPERATIONS
                case "CREATE_SCHEDULE":
                    String docId_create = (String) request.getData().get("doctorId");
                    String date_create = (String) request.getData().get("date");
                    String time_create = (String) request.getData().get("time");
                    scheduleService.addSchedule(docId_create, date_create, time_create);
                    logger.log("ADMIN", "CREATE_SCHEDULE",
                            "Doctor: " + docId_create + ", Date: " + date_create + ", Time: " + time_create);
                    return new Response(true, "Schedule Created", null);

                case "GET_DOCTOR_SCHEDULE":
                    String docId_get = (String) request.getData().get("doctorId");
                    var allSchedules = scheduleService.getAllSchedules();
                    String scheduleData = allSchedules.stream()
                            .filter(s -> s.getDoctorID().equals(docId_get))
                            .toString();
                    logger.log(docId_get, "GET_DOCTOR_SCHEDULE", "Retrieved schedule for Doctor: " + docId_get);
                    return new Response(true, "Doctor Schedule Retrieved", scheduleData);

                case "UPDATE_SCHEDULE":
                    String scheduleId = (String) request.getData().get("scheduleId");
                    String docId_update = (String) request.getData().get("doctorId");
                    String date_update = (String) request.getData().get("date");
                    String time_update = (String) request.getData().get("time");
                    scheduleService.deleteSchedule(scheduleId);
                    scheduleService.addSchedule(docId_update, date_update, time_update);
                    logger.log("ADMIN", "UPDATE_SCHEDULE",
                            "Schedule ID: " + scheduleId + ", Doctor: " + docId_update +
                            ", New Date: " + date_update + ", New Time: " + time_update);
                    return new Response(true, "Schedule Updated", null);

                case "SEARCH_SCHEDULE":
                    String schedules = scheduleService.getAllSchedules().toString();
                    logger.log("SYSTEM", "SEARCH_SCHEDULE", "Retrieved all schedules");
                    return new Response(true, "Schedules Retrieved", schedules);

                // LOGIN OPERATIONS
                case "LOGIN_RESIDENT":
                    String residentId = (String) request.getData().get("id");
                    String residentPass = (String) request.getData().get("password");
                    var residents = residentService.getAllResidents();
                    boolean validR = residents.stream()
                            .anyMatch(r -> r.getID().equals(residentId) && r.getStatus().equals("ACTIVE"));
                    logger.log(residentId, "LOGIN_RESIDENT",
                            "Status: " + (validR ? "SUCCESS" : "FAILED - Invalid credentials or inactive account"));
                    return new Response(validR, validR ? "Login Successful" : "Invalid Credentials", null);

                case "LOGIN_DOCTOR":
                    String doctorLoginId = (String) request.getData().get("id");
                    String doctorPass = (String) request.getData().get("password");
                    var doctors = doctorService.getAllDoctors();
                    boolean validD = doctors.stream()
                            .anyMatch(d -> d.getID().equals(doctorLoginId) && d.getStatus().equals("ACTIVE"));
                    logger.log(doctorLoginId, "LOGIN_DOCTOR",
                            "Status: " + (validD ? "SUCCESS" : "FAILED - Invalid credentials or inactive account"));
                    return new Response(validD, validD ? "Login Successful" : "Invalid Credentials", null);

                case "LOGIN_ADMIN":
                    String adminId = (String) request.getData().get("id");
                    String adminPass = (String) request.getData().get("password");
                    var admins = adminService.getAllAdmins();
                    boolean validA = admins.stream()
                            .anyMatch(a -> a.getAdminID().equals(adminId));
                    logger.log(adminId, "LOGIN_ADMIN",
                            "Status: " + (validA ? "SUCCESS" : "FAILED - Invalid credentials"));
                    return new Response(validA, validA ? "Login Successful" : "Invalid Credentials", null);

                // ACCOUNT MANAGEMENT OPERATIONS
                case "REGISTER_ACCOUNT":
                    String newResidentName = (String) request.getData().get("name");
                    residentService.addResident(newResidentName, "INACTIVE");
                    logger.log("SYSTEM", "REGISTER_ACCOUNT", "New resident registered: " + newResidentName);
                    return new Response(true, "Account Registered Successfully", null);

                case "ACTIVATE_ACCOUNT":
                    String resIdToActivate = (String) request.getData().get("residentId");
                    var residentList = residentService.getAllResidents();
                    var residentToActivate = residentList.stream()
                            .filter(r -> r.getID().equals(resIdToActivate))
                            .findFirst();
                    if (residentToActivate.isPresent()) {
                        residentToActivate.get().setStatus("ACTIVE");
                        logger.log("ADMIN", "ACTIVATE_ACCOUNT", "Resident ID: " + resIdToActivate + " activated");
                        return new Response(true, "Account Activated", null);
                    }
                    logger.log("ADMIN", "ACTIVATE_ACCOUNT", "FAILED - Resident ID: " + resIdToActivate + " not found");
                    return new Response(false, "Resident Not Found", null);

                case "DEACTIVATE_ACCOUNT":
                    String resIdToDeactivate = (String) request.getData().get("residentId");
                    var residentList2 = residentService.getAllResidents();
                    var residentToDeactivate = residentList2.stream()
                            .filter(r -> r.getID().equals(resIdToDeactivate))
                            .findFirst();
                    if (residentToDeactivate.isPresent()) {
                        residentToDeactivate.get().setStatus("INACTIVE");
                        logger.log("ADMIN", "DEACTIVATE_ACCOUNT", "Resident ID: " + resIdToDeactivate + " deactivated");
                        return new Response(true, "Account Deactivated", null);
                    }
                    logger.log("ADMIN", "DEACTIVATE_ACCOUNT", "FAILED - Resident ID: " + resIdToDeactivate + " not found");
                    return new Response(false, "Resident Not Found", null);

                case "DELETE_ACCOUNT":
                    String resIdToDelete = (String) request.getData().get("residentId");
                    residentService.deleteResident(resIdToDelete);
                    logger.log("ADMIN", "DELETE_ACCOUNT", "Resident ID: " + resIdToDelete + " deleted");
                    return new Response(true, "Account Deleted", null);

                // RETRIEVAL OPERATIONS
                case "GET_DOCTORS":
                    String doctorsList = doctorService.getAllDoctors().toString();
                    logger.log("SYSTEM", "GET_DOCTORS", "Retrieved all doctors");
                    return new Response(true, "Doctors Retrieved", doctorsList);

                case "GET_RESIDENTS":
                    String residentsList = residentService.getAllResidents().toString();
                    logger.log("SYSTEM", "GET_RESIDENTS", "Retrieved all residents");
                    return new Response(true, "Residents Retrieved", residentsList);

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
