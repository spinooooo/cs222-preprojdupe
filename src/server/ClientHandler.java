package server;

import client.modelmanager.*;
import model.Appointment;
import model.Doctor;
import model.Resident;
import model.Schedule;
import model.Admin;
import org.w3c.dom.NodeList;
import server.repo.AdminRepo;
import server.repo.DoctorRepo;
import server.service.*;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientHandler implements Runnable{

    private Socket socket;
    private AppointmentService appointmentService;
    private ScheduleService scheduleService;
    private AdminService adminService;
    private DoctorService doctorService;
    private ResidentService residentService;
    private ServerLogger logger;

    public ClientHandler(Socket socket) {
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
                System.out.println("SERVER RECEIVED: " + reqXML);

                Request request = parseRequest(reqXML);
                Response response = processRequest(request);

                String resXML = convertResponseToXML(response);
                System.out.println("SERVER SENT: " + resXML);

                out.println(resXML);

            }



        } catch (IOException e) {
            System.out.println("[ClientHandler] Client disconnected: " + e.getMessage());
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
                    try {
                        String resId_book = (String) request.getData().get("residentId");
                        String docName_book = (String) request.getData().get("doctorName");
                        String date_book = (String) request.getData().get("date");
                        String start_time_book = (String) request.getData().get("startTime");
                        String end_time_book = (String) request.getData().get("endTime");
                        String purpose_book = (String) request.getData().get("purpose");
                        String scheduleId = (String) request.getData().get("scheduleId");

                        // 1. Process the booking
                        boolean booked = appointmentService.bookAppointment(
                                resId_book, docName_book, date_book,
                                start_time_book, end_time_book, purpose_book, scheduleId
                        );

                        // 2. THE FIX: If booking worked, update schedules.xml immediately
                        if (booked && scheduleId != null) {
                            scheduleService.markSlotAsTaken(scheduleId);
                        }

                        logger.log(resId_book, "BOOK_APPOINTMENT",
                                "Doctor: " + docName_book + ", Date: " + date_book +
                                        " | Status: " + (booked ? "SUCCESS" : "FAILED"));

                        return new Response(booked, booked ? "Booking Successful" : "Slot taken or Error", null);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        return new Response(false, "Server Error: " + ex.getMessage(), null);
                    }

                case "CANCEL_APPOINTMENT":
                    String appointId_cancel = (String) request.getData().get("appointmentId");
                    boolean cancelled = appointmentService.cancelAppointment(appointId_cancel);

                    if (cancelled) {
                        // THE FIX: Also clear it from the schedule file
                        scheduleService.removeAppointmentFromSchedule(appointId_cancel);
                    }

                    logger.log("SYSTEM", "CANCEL_APPOINTMENT",
                            "Appointment ID: " + appointId_cancel + " | Status: " + (cancelled ? "SUCCESS" : "FAILED"));
                    return new Response(cancelled, cancelled ? "Appointment Cancelled" : "Cancellation Failed", null);

                case "REMOVE_APPOINTMENT":
                    // 1. Pull BOTH IDs from the request data map
                    String idToRemove = (String) request.getData().get("appointmentId");
                    String resIdToRemove = (String) request.getData().get("residentId");

                    // 2. Safety check: ensure neither is null
                    if (idToRemove == null || resIdToRemove == null) {
                        return new Response(false, "Error: Missing appointmentId or residentId", null);
                    }

                    // 3. Delete using BOTH arguments to match your Service's requirements
                    boolean isRemoved = appointmentService.deleteAppointment(resIdToRemove, idToRemove);

                    if (isRemoved) {
                        // 4. Clean up the schedule file
                        scheduleService.removeAppointmentFromSchedule(idToRemove);
                    }

                    logger.log("SYSTEM", "REMOVE_APPOINTMENT",
                            "Appt ID: " + idToRemove + " | Res ID: " + resIdToRemove + " | Status: " + (isRemoved ? "SUCCESS" : "FAILED"));

                    return new Response(isRemoved, isRemoved ? "Appointment Removed" : "Remove Failed", null);


                case "GET_RES_APPOINTMENTS":
                    String resId = (String) request.getData().get("residentId");

                    var filteredAppointments = appointmentService.getAllAppointments()
                            .stream()
                            .filter(a -> a.getResidentID().equals(resId))
                            .toList();

                    StringBuilder xmlData = new StringBuilder();
                    xmlData.append("<appointments>");

                    for (Appointment a : filteredAppointments) {
                        xmlData.append("<appointment id=\"")
                                .append(a.getAppointmentID())
                                .append("\">");

                        xmlData.append("<residentId>").append(a.getResidentID()).append("</residentId>");
                        xmlData.append("<doctorId>").append(a.getDoctorID()).append("</doctorId>");
                        xmlData.append("<date>").append(a.getDate()).append("</date>");
                        xmlData.append("<startTime>").append(a.getStartTime()).append("</startTime>");
                        xmlData.append("<endTime>").append(a.getEndTime()).append("</endTime>");
                        xmlData.append("<purpose>").append(a.getServiceType()).append("</purpose>");
                        xmlData.append("<cancelled>").append(a.isCancelled()).append("</cancelled>");

                        xmlData.append("</appointment>");
                    }

                    xmlData.append("</appointments>");

                    return new Response(true, "Appointments Retrieved", xmlData.toString());


                // SCHEDULE OPERATIONS
                case "GET_SCHEDULES":

                    List<Schedule> schedulesList =
                            scheduleService.getAllSchedules();

                    if (schedulesList == null) {
                        return new Response(false,
                                "Error: No schedules found",
                                null);
                    }

                    StringBuilder schedListData =
                            new StringBuilder();

                    schedListData.append("<schedules>");

                    // for each indiv. schedule stored
                    for (Schedule s : schedulesList) {
                        schedListData.append("<schedule id=\"")
                                .append(s.getScheduleID())
                                .append("\">");

                        schedListData.append("<doctorId>").append(s.getDoctorID()).append("</doctorId>");
                        schedListData.append("<doctorName>").append(s.getDoctorName()).append("</doctorName>");
                        schedListData.append("<date>").append(s.getDate()).append("</date>");
                        schedListData.append("<taken>").append(s.isTaken()).append("</taken>");

                        schedListData.append("</schedule>");
                    }

                    schedListData.append("</schedules>");

                    logger.log("RESIDENT", "GET_SCHEDULES", null);

                    return new Response(
                            true,
                            "Schedules Retrieved",
                            schedListData.toString()
                    );

                case "CREATE_SCHEDULE":
                    String docId_create = (String) request.getData().get("doctorId");
                    String date_create = (String) request.getData().get("date");
                    String time_create = (String) request.getData().get("time");

                    Schedule created = scheduleService.addSchedule(docId_create, date_create, time_create);

                    if (created == null) {
                        return new Response(false, "Schedule already exists for that date", null);
                    }

                    logger.log("ADMIN", "CREATE_SCHEDULE",
                            "Doctor: " + docId_create + ", Date: " + date_create + ", Time: " + time_create);
                    return new Response(true, "Schedule Created", null);

                case "GET_DOCTOR_SCHEDULE":
                    String docId_get = (String) request.getData().get("doctorId");
                    var allSchedules = scheduleService.getAllSchedules();
                    String scheduleData = allSchedules.stream()
                            .filter(s -> s.getDoctorID().equals(docId_get))
                            .map(s -> s.getDate().toString()) // "YYYY-MM-DD"
                            .distinct()
                            .sorted()
                            .reduce((a, b) -> a + "," + b)
                            .orElse("");
                    logger.log(docId_get, "GET_DOCTOR_SCHEDULE", "Retrieved schedule for Doctor: " + docId_get);
                    return new Response(true, "Doctor Schedule Retrieved", scheduleData);

                case "UPDATE_SCHEDULE": {
                    String docId = (String) request.getData().get("doctorId");
                    int year = Integer.parseInt((String) request.getData().get("year"));
                    int month = Integer.parseInt((String) request.getData().get("month"));

                    // delete existing schedules for that month
                    scheduleService.deleteByDoctorAndMonth(docId, year, month);

                    List<String> dayList = request.getList("day");

                    boolean success = dayList != null && !dayList.isEmpty();

                    if (success) {
                        for (String d : dayList) {
                            int day = Integer.parseInt(d.trim());
                            String date = String.format("%04d-%02d-%02d", year, month, day);

                            Schedule newSched = scheduleService.addSchedule(docId, date, "08:00-17:00");
                            if (newSched == null) success = false;
                        }
                    }

                    return new Response(
                            success,
                            success ? "Schedule Updated Successfully" : "Schedule Update Failed",
                            null
                    );
                }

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
                            .anyMatch(r ->
                                    r.getID().equals(residentId) &&
                                            r.getPassword().equals(residentPass) &&
                                            r.getStatus().equals("ACTIVE")
                            );

                    logger.log(residentId, "LOGIN_RESIDENT",
                            "Status: " + (validR ? "SUCCESS" : "FAILED - Invalid credentials or inactive account"));

                    return new Response(validR, validR ? "Login Successful" : "Invalid Credentials", null);


                case "LOGIN_DOCTOR":
                    String doctorLoginId = (String) request.getData().get("id");
                    String doctorPass = (String) request.getData().get("password");
                    var doctors = doctorService.getAllDoctors();
                    boolean validD = doctors.stream()
                            .anyMatch(d -> d.getID().equals(doctorLoginId) &&
                                    d.getPassword().equals(doctorPass) &&
                                    d.getStatus().equals("ACTIVE"));
                    logger.log(doctorLoginId, "LOGIN_DOCTOR",
                            "Status: " + (validD ? "SUCCESS" : "FAILED - Invalid credentials or inactive account"));
                    return new Response(validD, validD ? "Login Successful" : "Invalid Credentials or Inactive Account", null);

                case "LOGIN_ADMIN":
                    String adminId = (String) request.getData().get("id");
                    String adminPass = (String) request.getData().get("password");

                    var admins = adminService.getAllAdmins();

                    boolean validA = admins.stream().anyMatch(a ->
                            a.getAdminID().equals(adminId) &&
                                    a.getPassword().equals(adminPass)
                    );

                    logger.log(adminId, "LOGIN_ADMIN",
                            "Status: " + (validA ? "SUCCESS" : "FAILED - Invalid credentials"));

                    for (var a : admins) {
                        System.out.println("-> " + a.getAdminID() + " / " + a.getPassword());
                    }


                    return new Response(validA,
                            validA ? "Login Successful" : "Invalid Credentials",null);

                // ACCOUNT MANAGEMENT OPERATIONS
                case "REGISTER_RESIDENT_ACCOUNT":
                    String newResidentName = (String) request.getData().get("name");
                    String dob = (String) request.getData().get("dob");
                    String gender = (String) request.getData().get("gender");
                    String address = (String) request.getData().get("address");
                    String contact = (String) request.getData().get("contact");
                    String generatedPassword = PasswordGenerator.generateResidentPassword();
                    Resident newResident = residentService.addResident(newResidentName, generatedPassword, "INACTIVE", gender, address, contact, dob);
                    if (newResidentName == null || newResidentName.isBlank()
                            || dob == null || gender == null
                            || address == null || contact == null) {
                        return new Response(false, "Missing registration fields", null);
                    }

                    //Return password + ID inside data
                    String data =
                            "<residentId>" + newResident.getID() + "</residentId>" +
                                    "<generatedPassword>" + generatedPassword + "</generatedPassword>";

                    logger.log("SYSTEM", "REGISTER_RESIDENT_ACCOUNT", "New resident registered: " + newResidentName);
                    return new Response(true, "Account Registered Successfully", data);

                case "REGISTER_DOCTOR_ACCOUNT":
                    String newDoctorName = (String) request.getData().get("name");
                    String dobDoc = (String) request.getData().get("dob");
                    String genderDoc = (String) request.getData().get("gender");
                    String addressDoc = (String) request.getData().get("address");
                    String contactDoc = (String) request.getData().get("contact");
                    String specialtyDoc = (String) request.getData().get("specialty");
                    String generatedPasswordDoc = PasswordGenerator.generateResidentPassword();
                    Doctor newDoctor = doctorService.addDoctor(newDoctorName, generatedPasswordDoc, "INACTIVE", genderDoc, addressDoc, contactDoc, dobDoc, specialtyDoc);
                    if (newDoctorName == null || newDoctorName.isBlank()
                            || dobDoc == null || genderDoc == null
                            || addressDoc == null || contactDoc == null) {
                        return new Response(false, "Missing registration fields", null);
                    }

                    //Return password + ID inside data
                    String dataDoc =
                            "<residentId>" + newDoctor.getID() + "</residentId>" +
                                    "<generatedPassword>" + generatedPasswordDoc + "</generatedPassword>";

                    logger.log("SYSTEM", "REGISTER_RESIDENT_ACCOUNT", "New resident registered: " + newDoctorName);
                    return new Response(true, "Account Registered Successfully", dataDoc);

                case "ACTIVATE_ACCOUNT":
                    String resIdToActivate = (String) request.getData().get("residentId");

                    List<Resident> residentList = residentService.getAllResidents();

                    boolean isUpdated = false;

                    for (Resident r : residentList) {
                        if (r.getID().equals(resIdToActivate)) {
                            r.setStatus("ACTIVE");
                            isUpdated = true;
                            break;
                        }
                    }

                    if (isUpdated) {
                        // SAVE BACK TO XML
                        residentService.saveAllResidents(residentList);

                        logger.log("ADMIN", "ACTIVATE_ACCOUNT",
                                "Resident ID: " + resIdToActivate + " activated");

                        return new Response(true, "Account Activated", null);
                    }

                    return new Response(false, "Resident Not Found", null);


                case "DEACTIVATE_ACCOUNT":
                    String resIdToDeactivate = (String) request.getData().get("residentId");
                    List<Resident> residentList2 = residentService.getAllResidents();

                    boolean isUpdated2 = false;

                    for (Resident r : residentList2) {
                        if (r.getID().equals(resIdToDeactivate)) {
                            r.setStatus("INACTIVE");
                            isUpdated2 = true;
                            break;
                        }
                    }

                    if (isUpdated2) {
                        // SAVE BACK TO XML
                        residentService.saveAllResidents(residentList2);

                        logger.log("ADMIN", "ACTIVATE_ACCOUNT",
                                "Resident ID: " + resIdToDeactivate + " deactivated");

                        return new Response(true, "Account Deactivated", null);
                    }

                    return new Response(false, "Resident Not Found", null);

                case "DELETE_ACCOUNT":
                    String resIdToDelete = (String) request.getData().get("residentId");
                    residentService.deleteResident(resIdToDelete);
                    logger.log("ADMIN", "DELETE_ACCOUNT", "Resident ID: " + resIdToDelete + " deleted");
                    return new Response(true, "Account Deleted", null);

                // RETRIEVAL OPERATIONS
                case "GET_DOCTORS":
                    List<Doctor> drs = doctorService.getAllDoctors();
                    System.out.println("SERVER GET_DOCTORS size=" + drs.size());
                    StringBuilder docXml = new StringBuilder();
                    docXml.append("<doctors>");

                    for (Doctor d : drs) {
                        docXml.append("<doctor id=\"").append(d.getID()).append("\">");
                        docXml.append("<firstname>").append(d.getFirstName()).append("</firstname>");
                        docXml.append("<lastname>").append(d.getLastName()).append("</lastname>");
                        docXml.append("<specialization>").append(d.getSpecialization()).append("</specialization>");
                        docXml.append("<status>").append(d.getStatus()).append("</status>");
                        docXml.append("</doctor>");
                    }

                    docXml.append("</doctors>");

                    logger.log("SYSTEM", "GET_DOCTORS", "Retrieved all doctors");
                    return new Response(true, "Doctors Retrieved", docXml.toString());


                case "GET_RESIDENTS":
                    List<Resident> res = residentService.getAllResidents();
                    System.out.println("SERVER GET_RESIDENTS size=" + res.size());

                    StringBuilder resXml = new StringBuilder();
                    resXml.append("<residents>");
                    for (var r : res) {
                        resXml.append("<resident id=\"").append(r.getID()).append("\">")
                                .append("<firstname>").append(r.getFirstName()).append("</firstname>")
                                .append("<lastname>").append(r.getLastName()).append("</lastname>")
                                .append("<status>").append(r.getStatus()).append("</status>")
                                .append("</resident>");
                    }
                    resXml.append("</residents>");

                    System.out.println("SERVER GET_RESIDENTS xml=" + resXml); // debug
                    return new Response(true, "Residents Retrieved", resXml.toString());

                case "PROMOTE_TO_ADMIN":
                    String resIdToAdmin = (String) request.getData().get("residentId");
                    List<Resident> residentListAdmin = residentService.getAllResidents();

                    boolean isAdminPromoted = false;
                    String newAdminId = null;

                    for (Resident r : residentListAdmin) {
                        if (r.getID().equals(resIdToAdmin)) {
                            // Create new admin with proper admin ID format
                            Admin newAdmin = adminService.addAdmin(
                                    r.getFirstName() + " " + r.getLastName(),
                                    r.getPassword()
                            );
                            newAdminId = newAdmin.getAdminID();

                            // Remove from residents
                            residentService.deleteResident(resIdToAdmin);
                            isAdminPromoted = true;
                            break;
                        }
                    }

                    if (isAdminPromoted) {
                        String responseData = "<adminId>" + newAdminId + "</adminId>";
                        logger.log("ADMIN", "PROMOTE_TO_ADMIN", "Resident ID: " + resIdToAdmin + " promoted to Admin ID: " + newAdminId);
                        return new Response(true, "Resident Promoted to Admin", responseData);
                    }

                    return new Response(false, "Resident Not Found", null);

                case "ENABLE_DOCTOR":
                    String docIdToEnable = (String) request.getData().get("doctorId");
                    List<Doctor> doctorListEnable = doctorService.getAllDoctors();

                    boolean isDoctorEnabled = false;

                    for (Doctor d : doctorListEnable) {
                        if (d.getID().equals(docIdToEnable)) {
                            d.setStatus("ACTIVE");
                            isDoctorEnabled = true;
                            break;
                        }
                    }

                    if (isDoctorEnabled) {
                        // Save back to XML
                        XMLDataProcessingHandler xmlHandler = new XMLDataProcessingHandler();
                        xmlHandler.saveDoctors(doctorListEnable);
                        logger.log("ADMIN", "ENABLE_DOCTOR", "Doctor ID: " + docIdToEnable + " enabled");
                        return new Response(true, "Doctor Enabled", null);
                    }

                    return new Response(false, "Doctor Not Found", null);

                case "DISABLE_DOCTOR":
                    String docIdToDisable = (String) request.getData().get("doctorId");
                    List<Doctor> doctorListDisable = doctorService.getAllDoctors();

                    boolean isDoctorDisabled = false;

                    for (Doctor d : doctorListDisable) {
                        if (d.getID().equals(docIdToDisable)) {
                            d.setStatus("INACTIVE");
                            isDoctorDisabled = true;
                            break;
                        }
                    }

                    if (isDoctorDisabled) {
                        // Save back to XML
                        XMLDataProcessingHandler xmlHandler = new XMLDataProcessingHandler();
                        xmlHandler.saveDoctors(doctorListDisable);
                        logger.log("ADMIN", "DISABLE_DOCTOR", "Doctor ID: " + docIdToDisable + " disabled");
                        return new Response(true, "Doctor Disabled", null);
                    }

                    return new Response(false, "Doctor Not Found", null);

                case "UPDATE_DOCTOR_NAME": {
                    String doctorId = (String) request.getData().get("doctorId");
                    String firstname = (String) request.getData().get("firstname");
                    String lastname = (String) request.getData().get("lastname");

                    boolean ok = doctorService.updateDoctorName(doctorId, firstname, lastname);

                    logger.log(doctorId, "UPDATE_DOCTOR_NAME",
                            "New Name: " + firstname + " " + lastname + " | Status: " + (ok ? "SUCCESS" : "FAILED"));

                    return new Response(ok, ok ? "Doctor name updated" : "Doctor not found", null);
                }

                case "UPDATE_DOCTOR_SPECIALIZATION": {
                    String doctorId = (String) request.getData().get("doctorId");
                    String specialization = (String) request.getData().get("specialization");

                    boolean ok = doctorService.updateDoctorSpecialization(doctorId, specialization);

                    logger.log(doctorId, "UPDATE_DOCTOR_SPECIALIZATION",
                            "New Specialization: " + specialization + " | Status: " + (ok ? "SUCCESS" : "FAILED"));

                    return new Response(ok, ok ? "Doctor specialization updated" : "Doctor not found", null);

                }
                case "UPDATE_RESIDENT_NAME": {
                    String resIdUpdate = (String) request.getData().get("residentId");
                    String newName = (String) request.getData().get("name");

                    boolean ok = residentService.updateResidentName(resIdUpdate, newName);

                    logger.log(resIdUpdate, "UPDATE_RESIDENT_NAME",
                            "New Name: " + newName + " | Status: " + (ok ? "SUCCESS" : "FAILED"));

                    return new Response(ok, ok ? "Resident name updated" : "Resident not found", null);
                }
                default:
                    return new Response(false, "Unknown Request Action", null);

            }

        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Server Error: " + e.getMessage(), null);
        }
    }

    private String getTagValue(Document doc, String tag) {
        NodeList nodes = doc.getElementsByTagName(tag);
        if (nodes.getLength() == 0) return null;
        return nodes.item(0).getTextContent().trim();
    }

    private Request parseRequest(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            InputSource is = new InputSource(new StringReader(xml));
            Document doc = builder.parse(is);

            Element root = doc.getDocumentElement();
            String type = root.getAttribute("type");

            Map<String, Object> data = new HashMap<>();

            NodeList children = root.getChildNodes();
            for (int i = 0; i < children.getLength(); i++) {
                if (children.item(i) instanceof Element element) {
                    data.put(element.getTagName(), element.getTextContent().trim());
                }
            }

            return new Request(type, null, data, doc);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String convertResponseToXML(Response response) {
        return "<response>" +
                "<success>" + response.isSuccess() + "</success>" +
                "<message>" + response.getMessage() + "</message>" +
                (response.getData() != null
                        ? "<data>" + response.getData() + "</data>"
                        : "") +
                "</response>";
    }
}
