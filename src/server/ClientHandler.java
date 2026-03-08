package server;

import client.model.Admin;
import client.model.Appointment;
import client.model.Doctor;
import client.model.Resident;
import org.w3c.dom.NodeList;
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
    private AdminService adminService;
    private DoctorService doctorService;
    private ResidentService residentService;
    private ServerLogger logger;

    public ClientHandler(Socket socket) {
        this.socket = socket;

        appointmentService = new AppointmentService();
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

                // BookAppointmentController requests

                case "BOOK_APPOINTMENT":   // used
                    try {
                        String apptId_book = (String) request.getData().get("appointmentId");
                        String resId_book = (String) request.getData().get("residentId");
                        String serviceType_book = (String) request.getData().get("serviceType");

                        // 1. Process the booking
                        boolean booked = appointmentService.bookAppointment(
                                apptId_book,
                                resId_book,
                                serviceType_book
                        );

                        logger.log(resId_book, "BOOK_APPOINTMENT",
                                "ResID: " + resId_book + ", ServiceType: " + serviceType_book +
                                        " | Status: " + (booked ? "SUCCESS" : "FAILED"));

                        return new Response(booked, booked ? "Booking Successful" : "Slot taken or Error", null);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        return new Response(false, "Server Error: " + ex.getMessage(), null);
                    }

                case "GET_AVAILABLE_SCHEDULES": // used
                    List<Appointment> allAppointments = appointmentService.getAllAppointments();

                    if (allAppointments == null) {
                        return new Response(false,
                                "Error: Cannot find any appointments in database.",
                                null);
                    }

                    List<Appointment> availableAppointments = allAppointments.stream()
                            .filter(a -> !a.isTaken())
                            .toList();

                    String availSchedData = createAppointmentsListData(availableAppointments);

                    logger.log("RESIDENT", "GET_AVAILABLE_SCHEDULES", null);
                    return new Response(true, "Available appointments schedules restored", availSchedData);

                // ShowAppointmentsController requests

                case "GET_RES_APPOINTMENTS": // used
                    String resId = (String) request.getData().get("residentId");

                    var filteredAppointments = appointmentService.getAllAppointments()
                            .stream()
                            .filter(a -> a.getResidentID().equals(resId))
                            .toList();

                    String xmlData = createAppointmentsListData(filteredAppointments);

                    logger.log("RESIDENT", "GET_RES_APPOINTMENTS", null);
                    return new Response(true, "Appointments Retrieved", xmlData);

                case "CANCEL_APPOINTMENT": // used
                    String appointId_cancel = (String) request.getData().get("appointmentId");
                    boolean cancelled = appointmentService.cancelAppointment(appointId_cancel);

                    logger.log("RESIDENT", "CANCEL_APPOINTMENT",
                            "Appointment ID: " + appointId_cancel + " | Status: " + (cancelled ? "SUCCESS" : "FAILED"));
                    return new Response(cancelled, cancelled ? "Appointment Cancelled" : "Cancellation Failed", null);

                // DoctorAppointmentsController requests

                case "GET_DOCTOR_BOOKED": //  used
                    String docId_getDocAppts = (String) request.getData().get("doctorId");

                    List<Appointment> filteredAppointments_getDocAppts = appointmentService.getAllAppointments()
                            .stream()
                            .filter(a -> docId_getDocAppts.equals(a.getDoctorID()))
                            .filter(Appointment::isTaken)
                            .toList();

                    String docApptsData = createAppointmentsListData(filteredAppointments_getDocAppts);

                    logger.log("DOCTOR", "GET_DOCTOR_BOOKED", null);
                    return new Response(true, "Assigned appointments to doctor retrieved", docApptsData);

                //  DoctorScheduleControllerRequests

                // Inside processRequest(Request request) switch block

                case "CREATE_SCHEDULE":
                case "CREATE_APPOINTMENT_SLOT":
                    // 1. Extract data from the XML request map
                    String date_create = (String) request.getData().get("date");
                    String doc_name_create = (String) request.getData().get("doctorName");
                    String docId_create = (String) request.getData().get("doctorId");
                    String start_time_create = (String) request.getData().get("startTime");
                    String end_time_create = (String) request.getData().get("endTime");

                    // 2. Call the service (this will now show "1 usage")
                    // Inside your switch case in the Server handler
                    String serviceType_create = (String) request.getData().get("serviceType"); // Add this

                    boolean createSchedSuccess = appointmentService.createAppointmentSchedule(
                            date_create,
                            doc_name_create,
                            docId_create,
                            start_time_create,
                            end_time_create,
                            serviceType_create // Pass it here
                    );

                    // 3. Log and return a single Response
                    logger.log(docId_create, "CREATE_SCHEDULE",
                            "Status: " + (createSchedSuccess ? "SUCCESS" : "FAILED"));

                    return new Response(
                            createSchedSuccess,
                            createSchedSuccess ? "Schedule Created" : "Cannot Create Schedule",
                            null
                    );

                case "DELETE_SCHEDULE":
                    String idToRemove = (String) request.getData().get("appointmentId");

                    if (idToRemove == null) {
                        return new Response(false, "Error: Missing appointmentId", null);
                    }

                    // Call service to delete the specific slot (This creates the 'Usage' in your screenshot)
                    boolean isRemoved = appointmentService.deleteAppointmentSchedule(idToRemove);

                    logger.log("SYSTEM", "DELETE_SCHEDULE",
                            "Appt ID: " + idToRemove + " | Status: " + (isRemoved ? "SUCCESS" : "FAILED"));

                    return new Response(
                            isRemoved,
                            isRemoved ? "Schedule slot removed" : "Cannot delete slot (might be already booked)",
                            null
                    );

                case "GET_DOCTOR_SCHEDULED": // used
                    String docId_getSched = (String) request.getData().get("doctorId");

                    List<Appointment> filteredAppointments_getDocSched = appointmentService.getAllAppointments()
                            .stream()
                            .filter(a -> docId_getSched.equals(a.getDoctorID()))
                            .toList();

                    String docSchedData = createAppointmentsListData(filteredAppointments_getDocSched);

                    logger.log(docId_getSched, "GET_DOCTOR_SCHEDULED", "Retrieved schedule for Doctor: " + docId_getSched);
                    return new Response(true, "Doctor Schedule Retrieved", docSchedData);

                case "GET_DOCTOR": // used
                    String docId_getDoc = (String) request.getData().get("doctorId");
                    Doctor doctor = doctorService.getDoctorById(docId_getDoc);

                    StringBuilder doctorData = new StringBuilder();

                    doctorData.append("<doctor id='").append(docId_getDoc).append("'>");
                    doctorData.append("<firstName>").append(doctor.getFirstName()).append("</firstName>");
                    doctorData.append("<lastName>").append(doctor.getLastName()).append("</lastName>");
                    doctorData.append("<middleName>").append(doctor.getMiddleName()).append("</middleName>");
                    doctorData.append("<specialization>").append(doctor.getSpecialization()).append("</specialization>");
                    doctorData.append("<status>").append(doctor.getStatus()).append("</status>");
                    doctorData.append("<password>").append(doctor.getPassword()).append("</password>");
                    doctorData.append("<gender>").append(doctor.getGender()).append("</gender>");
                    doctorData.append("<address>").append(doctor.getAddress()).append("</address>");
                    doctorData.append("<phone>").append(doctor.getPhone()).append("</phone>");
                    doctorData.append("<dob>").append(doctor.getDob()).append("</dob>");
                    doctorData.append("</doctor>");

                    String doctorStr = doctorData.toString();

                    logger.log(docId_getDoc, "GET_DOCTOR", "Retrieved doctor: " + docId_getDoc);
                    return new Response(true, "Doctor Retrieved", doctorStr);


                // LOGIN OPERATIONS
                case "LOGIN_RESIDENT": // used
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


                case "LOGIN_DOCTOR": // used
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

                case "LOGIN_ADMIN": // used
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
                case "REGISTER_RESIDENT_ACCOUNT": // used
                    String newResidentName = (String) request.getData().get("name");
                    String dob = (String) request.getData().get("dob");
                    String gender = (String) request.getData().get("gender");
                    String address = (String) request.getData().get("address");
                    String contact = (String) request.getData().get("contact");
                    String password = (String) request.getData().get("password");
                    Resident newResident = residentService.addResident(newResidentName, password, "INACTIVE", gender, address, contact, dob);
                    if (newResidentName == null || newResidentName.isBlank()
                            || dob == null || gender == null
                            || address == null || contact == null) {
                        return new Response(false, "Missing registration fields", null);
                    }

                    //Return password + ID inside data
                    String data =
                            "<residentId>" + newResident.getID() + "</residentId>";

                    logger.log("SYSTEM", "REGISTER_RESIDENT_ACCOUNT", "New resident registered: " + newResidentName);
                    return new Response(true, "Account Registered Successfully", data);

                case "REGISTER_DOCTOR_ACCOUNT": // used
                    String newDoctorName = (String) request.getData().get("name");
                    String dobDoc = (String) request.getData().get("dob");
                    String genderDoc = (String) request.getData().get("gender");
                    String addressDoc = (String) request.getData().get("address");
                    String contactDoc = (String) request.getData().get("contact");
                    String specialtyDoc = (String) request.getData().get("specialty");
                    String passwordDoc = (String) request.getData().get("password");

                    Doctor newDoctor = doctorService.addDoctor(newDoctorName, passwordDoc, "INACTIVE", genderDoc, addressDoc, contactDoc, dobDoc, specialtyDoc);
                    if (newDoctorName == null || newDoctorName.isBlank()
                            || dobDoc == null || genderDoc == null
                            || addressDoc == null || contactDoc == null) {
                        return new Response(false, "Missing registration fields", null);
                    }

                    //Return password + ID inside data
                    String dataDoc =
                            "<doctorId>" + newDoctor.getID() + "</doctorId>";

                    logger.log("SYSTEM", "REGISTER_RESIDENT_ACCOUNT", "New resident registered: " + newDoctorName);
                    return new Response(true, "Account Registered Successfully", dataDoc);

                case "REGISTER_ADMIN_ACCOUNT":
                    String newAdminFirstName = (String) request.getData().get("firstName");
                    String newAdminLastName = (String) request.getData().get("lastName");
                    String newAdminPassword = (String) request.getData().get("password");

                    Admin admin = adminService.addAdmin(newAdminFirstName, newAdminLastName, newAdminPassword);

                    String dataAdmin = "<adminId>" + admin.getAdminID() + "</adminId>";

                    logger.log("SYSTEM", "REGISTER_ADMIN_ACCOUNT", newAdminFirstName+ " " + newAdminLastName);
                    return new Response(true, "Account Registered Successfully", dataAdmin);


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

                case "ENABLE_DOCTOR": // needs to be redone. xmlHandler must not be used here. make it use a service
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

                case "DISABLE_DOCTOR": // needs to be redone. xmlHandler must not be used here. make it use a service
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

                case "UPDATE_DOCTOR_NAME": // used
                    String doctorId = (String) request.getData().get("doctorId");
                    String firstname = (String) request.getData().get("firstname");
                    String lastname = (String) request.getData().get("lastname");
                    String middleName = (String) request.getData().get("middleName");

                    boolean ok = doctorService.updateDoctorName(doctorId, firstname, lastname, middleName);

                    logger.log(doctorId, "UPDATE_DOCTOR_NAME",
                            "New Name: " + firstname + " " + lastname + " | Status: " + (ok ? "SUCCESS" : "FAILED"));

                    return new Response(
                            ok,
                            ok ? "Doctor name updated" : "Doctor not found",
                            null);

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

    private String createAppointmentsListData(List<Appointment> origList) {
        StringBuilder appointmentListData = new StringBuilder();

        appointmentListData.append("<appointments>");

        for (Appointment a : origList) {
            appointmentListData.append("<appointment id=\"");
            appointmentListData.append(a.getAppointmentID()).append("\">");
            appointmentListData.append("<date>").append(a.getDate()).append("</date>");
            appointmentListData.append("<residentId>").append(a.getResidentID()).append("</residentId>");
            appointmentListData.append("<doctorId>").append(a.getDoctorID()).append("</doctorId>");
            appointmentListData.append("<doctorName>").append(a.getDoctorName()).append("</doctorName>");
            appointmentListData.append("<serviceType>").append(a.getServiceType()).append("</serviceType>");
            appointmentListData.append("<startTime>").append(a.getStartTime()).append("</startTime>");
            appointmentListData.append("<endTime>").append(a.getEndTime()).append("</endTime>");
            appointmentListData.append("<isTaken>").append(a.isTaken()).append("</isTaken>");
            appointmentListData.append("</appointment>");
        }

        appointmentListData.append("</appointments>");

        return appointmentListData.toString();
    }
}
