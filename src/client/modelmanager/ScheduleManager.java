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
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            Document doc = dbf.newDocumentBuilder().parse(file);
            NodeList nodes = doc.getElementsByTagName("schedule");

            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                String id = el.getAttribute("id");
                String docId = el.getElementsByTagName("doctorId").item(0).getTextContent();
                String dateStr = el.getElementsByTagName("date").item(0).getTextContent();

                // 1. ADD THIS LINE: Read the name from the new XML tag
                String docName = el.getElementsByTagName("doctorName").item(0).getTextContent();

                boolean isTaken = false;
                NodeList takenNode = el.getElementsByTagName("taken");
                if (takenNode.getLength() > 0) {
                    isTaken = Boolean.parseBoolean(takenNode.item(0).getTextContent());
                }

                if (!isTaken) {
                    List<Appointment> emptyAppts = new ArrayList<>();

                    // 2. Create the schedule using your EXISTING constructor
                    Schedule schedule = new Schedule(id, docId, LocalDate.parse(dateStr), emptyAppts);

                    // 3. ADD THIS LINE: Set the name using the setter since the constructor didn't change
                    schedule.setDoctorName(docName);

                    list.add(schedule);
                }
            }
        } catch (Exception e) {
            // This will trigger if the <doctorName> tag is missing in schedules.xml!
            e.printStackTrace();
        }
        return list;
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