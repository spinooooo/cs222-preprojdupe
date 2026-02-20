package client.controller;

import client.view.MainFrameDoctor.MainFrameDoctor;
import model.Appointment;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.swing.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DoctorAppointmentsController {

    private MainFrameDoctor view;
    private String doctorName;
    private List<Appointment> allAppointments = new ArrayList<>();

    private static final String HEALTHCENTER_XML_PATH = "res/healthcenter.xml";

    public DoctorAppointmentsController(MainFrameDoctor view, String doctorName) {
        this.view = view;
        this.doctorName = doctorName;

        initializeListeners();
        loadAppointmentsFromFile();
    }

    private void initializeListeners() {
        // Listen to appointment date combo box changes
        view.getAppointmentDate().addActionListener(e -> {
            String selectedMonthText = (String) view.getAppointmentDate().getSelectedItem();
            String monthYear = convertMonthToYearMonth(selectedMonthText);
            populateAppointmentsList(monthYear);

            // Update the label to show selected month
            if (view.getAppointmentListLabel() != null) {
                view.getAppointmentListLabel().setText("List of Appointments for " + selectedMonthText + ":");
            }
        });
    }

    private String convertMonthToYearMonth(String monthText) {
        // Convert "February 2026" to "2026-02"
        if (monthText == null || monthText.isEmpty()) {
            return "2026-02";
        }

        String[] parts = monthText.split(" ");
        if (parts.length != 2) {
            return "2026-02";
        }

        String monthName = parts[0];
        String year = parts[1];

        int monthNum = getMonthNumber(monthName);
        return String.format("%s-%02d", year, monthNum);
    }

    private int getMonthNumber(String monthName) {
        switch (monthName.toLowerCase()) {
            case "january": return 1;
            case "february": return 2;
            case "march": return 3;
            case "april": return 4;
            case "may": return 5;
            case "june": return 6;
            case "july": return 7;
            case "august": return 8;
            case "september": return 9;
            case "october": return 10;
            case "november": return 11;
            case "december": return 12;
            default: return 2;
        }
    }

    private void loadAppointmentsFromFile() {
        try {
            File xmlFile = new File(HEALTHCENTER_XML_PATH);

            if (!xmlFile.exists()) {
                System.err.println("healthcenter.xml file not found at: " + xmlFile.getAbsolutePath());
                return;
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlFile);

            // Parse all appointments from the file
            allAppointments = parseAppointmentsFromDocument(doc);
            System.out.println("Loaded " + allAppointments.size() + " appointments from healthcenter.xml");

            // Initialize the list with February 2026 (current month)
            populateAppointmentsList("2026-02");

            // Update label to show current selected month
            Object selectedMonth = view.getAppointmentDate().getSelectedItem();
            if (selectedMonth != null && view.getAppointmentListLabel() != null) {
                view.getAppointmentListLabel().setText("List of Appointments for " + selectedMonth + ":");
            }

        } catch (Exception e) {
            System.err.println("Error loading appointments from file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private List<Appointment> parseAppointmentsFromDocument(Document doc) {
        List<Appointment> appointments = new ArrayList<>();
        try {
            NodeList appointmentNodes = doc.getElementsByTagName("appointment");
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

            for (int i = 0; i < appointmentNodes.getLength(); i++) {
                // Get appointment ID from attribute
                String appointmentId = appointmentNodes.item(i).getAttributes()
                        .getNamedItem("id").getNodeValue();

                // Extract data from XML elements
                String residentId = getElementValue(appointmentNodes.item(i), "residentId");
                String doctorNameValue = getElementValue(appointmentNodes.item(i), "doctorName");
                String dateStr = getElementValue(appointmentNodes.item(i), "date");
                String startTimeStr = getElementValue(appointmentNodes.item(i), "startTime");
                String endTimeStr = getElementValue(appointmentNodes.item(i), "endTime");
                String status = getElementValue(appointmentNodes.item(i), "status");

                // Parse date and time
                LocalDate date = LocalDate.parse(dateStr, dateFormatter);
                LocalTime startTime = LocalTime.parse(startTimeStr, timeFormatter);
                LocalTime endTime = LocalTime.parse(endTimeStr, timeFormatter);

                // Create Appointment with all required parameters
                Appointment appointment = new Appointment(
                        appointmentId,
                        date,
                        residentId,
                        "", // doctorID - empty for now
                        doctorNameValue,
                        status,
                        startTime,
                        endTime
                );

                appointments.add(appointment);
            }
        } catch (Exception e) {
            System.err.println("Error parsing appointments from document: " + e.getMessage());
            e.printStackTrace();
        }
        return appointments;
    }

    private String getElementValue(org.w3c.dom.Node node, String tagName) {
        try {
            org.w3c.dom.NodeList elements = ((org.w3c.dom.Element) node).getElementsByTagName(tagName);
            if (elements.getLength() > 0) {
                return elements.item(0).getTextContent();
            }
        } catch (Exception e) {
            System.err.println("Error getting element value for tag: " + tagName);
        }
        return "";
    }

    private void populateAppointmentsList(String monthYear) {
        try {
            DefaultListModel<String> namesModel = new DefaultListModel<>();
            DefaultListModel<String> datesModel = new DefaultListModel<>();

            // Filter appointments for the selected month (monthYear format: "2026-02")
            for (Appointment appointment : allAppointments) {
                if (appointment.getDate() != null) {
                    String appointmentMonthYear = String.format("%04d-%02d",
                            appointment.getDate().getYear(),
                            appointment.getDate().getMonthValue());

                    // Check if this appointment is for the logged-in doctor and in the correct month
                    if (appointmentMonthYear.equals(monthYear) &&
                        appointment.getDoctorName() != null &&
                        appointment.getDoctorName().equals(doctorName)) {

                        // Display resident ID as the name for now (can be improved with resident lookup)
                        String displayName = appointment.getResidentID();
                        namesModel.addElement(displayName);

                        String timeStr = appointment.getStartTime() != null ?
                                appointment.getStartTime().toString() : "N/A";
                        datesModel.addElement(appointment.getDate() + " " + timeStr);
                    }
                }
            }

            view.getNamesList().setModel(namesModel);
            view.getDateList().setModel(datesModel);

            // Log debug info
            if (namesModel.size() == 0) {
                System.out.println("No appointments found for doctor: " + doctorName + " in month: " + monthYear);
                System.out.println("Total appointments loaded: " + allAppointments.size());
                for (Appointment a : allAppointments) {
                    System.out.println("  - Appointment: " + a.getAppointmentID() +
                                     ", Doctor: " + a.getDoctorName() +
                                     ", Date: " + a.getDate() +
                                     ", Resident: " + a.getResidentID());
                }
            }

        } catch (Exception e) {
            System.err.println("Error populating appointments: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Appointment> getAllAppointments() {
        return allAppointments;
    }

    public void refreshAppointments() {
        loadAppointmentsFromFile();
    }
}






