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

    public ClientHandler (Socket socket) {
        this.socket = socket;
        appointmentService = new AppointmentService();
        scheduleService = new ScheduleService();
        adminService = new AdminService();
        doctorService = new DoctorService();
        residentService = new ResidentService();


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
                    boolean booked = appointmentService.bookAppointment(
                            (String) request.getData().get("residentId"),
                            (String) request.getData().get("doctorId"),
                            (String) request.getData().get("date"),
                            (String) request.getData().get("time")
                    );
                    return new Response(booked, booked ? "Booking Successful" : "Slot taken", null);

                case "CANCEL_APPOINTMENT":
                    boolean cancelled = appointmentService.cancelAppointment(
                            (String) request.getData().get("appointmentId")
                    );
                    return new Response(cancelled, cancelled ? "Appointment Cancelled" : "Cancellation Failed", null);

                case "REMOVE_APPOINTMENT":
                    appointmentService.deleteAppointment((String) request.getData().get("appointmentId"));
                    return new Response(true, "Appointment Removed", null);

                case "GET_RES_APPOINTMENTS":
                    String resId = (String) request.getData().get("residentId");
                    var appointments = appointmentService.getAllAppointments();
                    String appointmentData = appointments.stream()
                            .filter(a -> a.getResidentID().equals(resId))
                            .toString();
                    return new Response(true, "Appointments Retrieved", appointmentData);

                // SCHEDULE OPERATIONS
                case "CREATE_SCHEDULE":
                    scheduleService.addSchedule(
                            (String) request.getData().get("doctorId"),
                            (String) request.getData().get("date"),
                            (String) request.getData().get("time")
                    );
                    return new Response(true, "Schedule Created", null);

                case "GET_DOCTOR_SCHEDULE":
                    var allSchedules = scheduleService.getAllSchedules();
                    String doctorId = (String) request.getData().get("doctorId");
                    String scheduleData = allSchedules.stream()
                            .filter(s -> s.getDoctorID().equals(doctorId))
                            .toString();
                    return new Response(true, "Doctor Schedule Retrieved", scheduleData);

                case "UPDATE_SCHEDULE":
                    String scheduleId = (String) request.getData().get("scheduleId");
                    scheduleService.deleteSchedule(scheduleId);
                    scheduleService.addSchedule(
                            (String) request.getData().get("doctorId"),
                            (String) request.getData().get("date"),
                            (String) request.getData().get("time")
                    );
                    return new Response(true, "Schedule Updated", null);

                case "SEARCH_SCHEDULE":
                    String schedules = scheduleService.getAllSchedules().toString();
                    return new Response(true, "Schedules Retrieved", schedules);

                // LOGIN OPERATIONS
                case "LOGIN_RESIDENT":
                    String residentId = (String) request.getData().get("id");
                    String residentPass = (String) request.getData().get("password");
                    var residents = residentService.getAllResidents();
                    boolean validR = residents.stream()
                            .anyMatch(r -> r.getID().equals(residentId) && r.getStatus().equals("ACTIVE"));
                    return new Response(validR, validR ? "Login Successful" : "Invalid Credentials", null);

                case "LOGIN_DOCTOR":
                    String doctorLoginId = (String) request.getData().get("id");
                    String doctorPass = (String) request.getData().get("password");
                    var doctors = doctorService.getAllDoctors();
                    boolean validD = doctors.stream()
                            .anyMatch(d -> d.getID().equals(doctorLoginId) && d.getStatus().equals("ACTIVE"));
                    return new Response(validD, validD ? "Login Successful" : "Invalid Credentials", null);

                case "LOGIN_ADMIN":
                    String adminId = (String) request.getData().get("id");
                    String adminPass = (String) request.getData().get("password");
                    var admins = adminService.getAllAdmins();
                    boolean validA = admins.stream()
                            .anyMatch(a -> a.getAdminID().equals(adminId));
                    return new Response(validA, validA ? "Login Successful" : "Invalid Credentials", null);

                // ACCOUNT MANAGEMENT OPERATIONS
                case "REGISTER_ACCOUNT":
                    String newResidentName = (String) request.getData().get("name");
                    residentService.addResident(newResidentName, "INACTIVE");
                    return new Response(true, "Account Registered Successfully", null);

                case "ACTIVATE_ACCOUNT":
                    String resIdToActivate = (String) request.getData().get("residentId");
                    var residentList = residentService.getAllResidents();
                    var residentToActivate = residentList.stream()
                            .filter(r -> r.getID().equals(resIdToActivate))
                            .findFirst();
                    if (residentToActivate.isPresent()) {
                        residentToActivate.get().setStatus("ACTIVE");
                        return new Response(true, "Account Activated", null);
                    }
                    return new Response(false, "Resident Not Found", null);

                case "DEACTIVATE_ACCOUNT":
                    String resIdToDeactivate = (String) request.getData().get("residentId");
                    var residentList2 = residentService.getAllResidents();
                    var residentToDeactivate = residentList2.stream()
                            .filter(r -> r.getID().equals(resIdToDeactivate))
                            .findFirst();
                    if (residentToDeactivate.isPresent()) {
                        residentToDeactivate.get().setStatus("INACTIVE");
                        return new Response(true, "Account Deactivated", null);
                    }
                    return new Response(false, "Resident Not Found", null);

                case "DELETE_ACCOUNT":
                    String resIdToDelete = (String) request.getData().get("residentId");
                    residentService.deleteResident(resIdToDelete);
                    return new Response(true, "Account Deleted", null);

                // RETRIEVAL OPERATIONS
                case "GET_DOCTORS":
                    String doctorsList = doctorService.getAllDoctors().toString();
                    return new Response(true, "Doctors Retrieved", doctorsList);

                case "GET_RESIDENTS":
                    String residentsList = residentService.getAllResidents().toString();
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
