package client.modelmanager;

import model.Appointment;
import model.Schedule;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ScheduleManager {
    private List<Schedule> schedules;

    public ScheduleManager() {

        this.schedules = new ArrayList<>();
    }

    public void addSchedule(Schedule schedule) {

        if (findScheduleById(schedule.getScheduleID()).isEmpty()) {
            schedules.add(schedule);
        } else {
            System.out.println("Error: Schedule ID already exists.");
        }
    }


    public List<Schedule> getSchedulesByDay(String day) {

        if (day == null || day.isBlank()) {
            return getAllSchedules();
        }

        DayOfWeek selectedDay;

        try {
            selectedDay = DayOfWeek.valueOf(day.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid day format: " + day);
            return new ArrayList<>();
        }

        return schedules.stream()
                .filter(schedule ->
                        schedule.getDate().getDayOfWeek().equals(selectedDay))
                .collect(Collectors.toList());
    }

    public Optional<Schedule> findScheduleById(String id) {
        return schedules.stream().filter(s -> s.getScheduleID().equals(id)).findFirst();
    }
    public String findScheduleById(java.util.Map<String, Object> data) {
        String id = String.valueOf(data.get("scheduleID"));
        Optional<Schedule> result = findScheduleById(id);

        return result.map(Schedule::getScheduleID).orElse("Schedule Not Found");
    }

    public List<Schedule> getAllSchedules() {
        return new ArrayList<>(schedules);
    }

    // Method to load only available schedules
    // Inside ScheduleManager.java

    public List<Schedule> loadSchedulesFromXML() {
        List<Schedule> list = new ArrayList<>();
        try {
            File file = new File("res/schedules.xml");
            if (!file.exists()) return list;

            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            NodeList nodes = doc.getElementsByTagName("schedule");

            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                String id = el.getAttribute("id");

                // Inside your loading loop
                NodeList nameList = el.getElementsByTagName("doctorName");
                String docName = (nameList.getLength() > 0) ? nameList.item(0).getTextContent() : "Unknown Doctor";

                // SAFE EXTRACTION: Check if tags exist before calling getTextContent()
                String docId = getSafeText(el, "doctorId", "Unknown ID");
                String dateStr = getSafeText(el, "date", LocalDate.now().toString());

                // ... (Your existing logic for isTaken and takenSlots) ...

                Schedule schedule = new Schedule(id, docId, LocalDate.parse(dateStr), new ArrayList<>());
                schedule.setDoctorName(docName);
                list.add(schedule);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ADD THIS HELPER to the bottom of ScheduleManager
    private String getSafeText(Element el, String tagName, String defaultValue) {
        NodeList nl = el.getElementsByTagName(tagName);
        if (nl.getLength() > 0 && nl.item(0) != null) {
            return nl.item(0).getTextContent();
        }
        return defaultValue;
    }

    private List<String> getTakenSlots() {
        List<String> takenScheduleIds = new ArrayList<>();
        try {
            File file = new File("res/appointments.xml");
            if (!file.exists()) return takenScheduleIds;

            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            Document doc = dbf.newDocumentBuilder().parse(file);
            NodeList appointmentNodes = doc.getElementsByTagName("appointment");

            for (int i = 0; i < appointmentNodes.getLength(); i++) {
                Element el = (Element) appointmentNodes.item(i);
                NodeList isTakenNode = el.getElementsByTagName("isTaken");
                if (isTakenNode.getLength() > 0) {
                    boolean isTaken = Boolean.parseBoolean(isTakenNode.item(0).getTextContent());
                    if (isTaken) {
                        // Mark this appointment's doctor/date combination as taken
                        // For now, we just track that something is taken
                        takenScheduleIds.add("taken");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return takenScheduleIds;
    }

    // Method to "flip the switch" on a schedule
    public void markScheduleAsTaken(String scheduleId, boolean status) {
        try {
            File file = new File("res/schedules.xml");
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            NodeList nodes = doc.getElementsByTagName("schedule");

            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                if (el.getAttribute("id").equals(scheduleId)) {
                    NodeList takenTags = el.getElementsByTagName("taken");
                    if (takenTags.getLength() > 0) {
                        takenTags.item(0).setTextContent(String.valueOf(status));
                    } else {
                        Element taken = doc.createElement("taken");
                        taken.setTextContent(String.valueOf(status));
                        el.appendChild(taken);
                    }
                }
            }
            // Save XML
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.transform(new DOMSource(doc), new StreamResult(file));
        } catch (Exception e) { e.printStackTrace(); }
    }


}