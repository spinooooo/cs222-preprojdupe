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

        // Ensure we are checking against the list we loaded from XML
        return schedules.stream()
                .filter(schedule -> schedule.getDate().getDayOfWeek().equals(selectedDay))
                .collect(Collectors.toList());
    }

    public Optional<Schedule> findScheduleById(String id) {
        return schedules.stream().filter(s -> s.getScheduleID().equals(id)).findFirst();
    }

    public List<Schedule> getAllSchedules() {
        return new ArrayList<>(schedules);
    }

    /**
     * FIX: Targeted the correct XML tags (<schedule>) and implemented safe text extraction
     * to prevent the NullPointer crashes you were experiencing.
     */
    public List<Schedule> loadSchedulesFromXML() {
        List<Schedule> list = new ArrayList<>();
        try {
            File file = new File("res/schedules.xml");
            if (!file.exists()) {
                System.out.println("DEBUG: schedules.xml not found at " + file.getAbsolutePath());
                return list;
            }

            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            doc.getDocumentElement().normalize();

            // CHANGE: Search for <schedule> tags, NOT <resident>
            NodeList nodes = doc.getElementsByTagName("schedule");

            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);

                String schedId = el.getAttribute("id");
                String doctorId = getSafeText(el, "doctorId", "Unknown ID");
                String doctorName = getSafeText(el, "doctorName", "Unknown Doctor");
                String dateStr = getSafeText(el, "date", LocalDate.now().toString());

                // Safe parsing for taken status
                boolean isTaken = Boolean.parseBoolean(getSafeText(el, "taken", "false"));

                // Create the schedule object (assuming list of appointments is handled elsewhere or empty for now)
                Schedule schedule = new Schedule(schedId, doctorId, LocalDate.parse(dateStr), new ArrayList<>());
                schedule.setDoctorName(doctorName);

                if (!isTaken) {
                    list.add(schedule);
                }
            }

            // CRITICAL: Update class-level list so getSchedulesByDay() has data to filter
            this.schedules = list;
            System.out.println("DEBUG: Loaded " + list.size() + " available schedules.");

        } catch (Exception e) {
            System.err.println("Error loading XML: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    private String getSafeText(Element el, String tagName, String defaultValue) {
        NodeList nl = el.getElementsByTagName(tagName);
        if (nl.getLength() > 0 && nl.item(0) != null) {
            String text = nl.item(0).getTextContent();
            return (text != null) ? text.trim() : defaultValue;
        }
        return defaultValue;
    }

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
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.transform(new DOMSource(doc), new StreamResult(file));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}