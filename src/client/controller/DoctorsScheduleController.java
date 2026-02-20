    package client.controller;
    
    import client.connection.ClientConnection;
    import client.modelmanager.ScheduleManager;
    import client.modelmanager.XMLRequestHandler;
    import client.view.MainFrameDoctor.AvailabilityCellMarker;
    import client.view.MainFrameDoctor.MainFrameDoctor;
    import client.view.LoginForm;
    import org.w3c.dom.Document;
    import org.w3c.dom.Element;
    import org.w3c.dom.NodeList;
    import org.xml.sax.InputSource;
    
    import javax.swing.*;
    import javax.swing.table.DefaultTableModel;
    
    import javax.xml.parsers.DocumentBuilder;
    import javax.xml.parsers.DocumentBuilderFactory;
    import java.awt.*;
    import java.io.StringReader;
    import java.time.YearMonth;
    import java.util.*;
    import java.util.List;
    
    public class DoctorsScheduleController {

        private final Set<String> createDays = new HashSet<>();
        private final Set<String> editDays = new HashSet<>();

        MainFrameDoctor view;
        ClientConnection connection;
        XMLRequestHandler xmlHandler;
        ScheduleManager scheduleManager;
        String drID;
    
    
        public DoctorsScheduleController(MainFrameDoctor view,
                                         ScheduleManager scheduleManager,
                                         ClientConnection connection,
                                         XMLRequestHandler xmlHandler,
                                         String drID) {
    
            this.view = view;
            this.scheduleManager = scheduleManager;
            this.connection = connection;
            this.xmlHandler = xmlHandler;
            this.drID = drID;

            view.getCreateSchedCalendar().setDefaultRenderer(Object.class, new AvailabilityCellMarker(createDays));
            view.getEditSchedCalendar().setDefaultRenderer(Object.class, new AvailabilityCellMarker(editDays));

            initHomeProfile();
            initListeners();
        }
    
    
        private void initListeners() {
    
            view.getLogoutButton().addActionListener(e -> logout());

            view.getCreateSchedDate().addActionListener(e -> {
                int month = view.getCreateSchedDate().getSelectedIndex() + 1;
                YearMonth ym = YearMonth.of(2026, month);

                if (doctorHasScheduleForMonth(2026, month)) {
                    JOptionPane.showMessageDialog(
                            view,
                            "A schedule already exists for this month.\nRedirecting to Edit Schedule...",
                            "Schedule Exists",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    goToEditScheduleMonth(month);
                    return;
                }

                createDays.clear();
                DefaultTableModel model = (DefaultTableModel) view.getCreateSchedCalendar().getModel();
                view.generateCalendar(model, ym);
                view.getCreateSchedCalendar().repaint();
            });

            view.getEditSchedCalendar().addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    JTable table = view.getEditSchedCalendar();
                    int row = table.rowAtPoint(e.getPoint());
                    int col = table.columnAtPoint(e.getPoint());

                    if (col == 0 || col == 6) {
                        Toolkit.getDefaultToolkit().beep();
                        return;
                    }

                    Object value = table.getValueAt(row, col);
                    if (value != null && !value.toString().isBlank()) {
                        toggleEdit(table, value.toString());
                    }
                }
            });

            view.getCreateSchedCalendar().addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    JTable table = view.getCreateSchedCalendar();
                    int row = table.rowAtPoint(e.getPoint());
                    int col = table.columnAtPoint(e.getPoint());

                    if (col == 0 || col == 6) {
                        Toolkit.getDefaultToolkit().beep();
                        return;
                    }

                    Object value = table.getValueAt(row, col);
                    if (value != null && !value.toString().isBlank()) {
                        toggleCreate(table, value.toString());
                    }
                }
            });
    
    
            view.getEditDate().addActionListener(e -> {
                int month = view.getEditDate().getSelectedIndex() + 1;
                YearMonth ym = YearMonth.of(2026, month);
    
                DefaultTableModel model =
                        (DefaultTableModel) view.getEditSchedCalendar().getModel();
    
                view.generateCalendar(model, ym);
    
                loadScheduleForEdit(ym);
            });
    
    
    
            view.getCreateSchedSaveBtn().addActionListener(e -> saveSchedule());
    
    
            view.getCreateSchedCancelBtn().addActionListener(e -> {
                createDays.clear();
                view.getCreateSchedCalendar().repaint();
            });
    
            view.getEditSaveBtn().addActionListener(e -> updateSchedule());
    
            view.getEditCancelBtn().addActionListener(e -> {
                editDays.clear();
                view.getEditSchedCalendar().repaint();
            });
    
            view.getCreateSchedCalendar().setCellSelectionEnabled(true);
            view.getCreateSchedCalendar().setRowSelectionAllowed(false);
            view.getCreateSchedCalendar().setColumnSelectionAllowed(false);
    
            view.getEditSchedCalendar().setCellSelectionEnabled(true);
            view.getEditSchedCalendar().setRowSelectionAllowed(false);
            view.getEditSchedCalendar().setColumnSelectionAllowed(false);

            view.getEditName().addActionListener(e -> editDoctorName());
            view.getEditSpecialization().addActionListener(e -> editDoctorSpecialization());

        }
    
        private void toggleAvailability(JTable table, String day) {
            if (createDays.contains(day)) {
                createDays.remove(day);
            } else {
                createDays.add(day);
            }
            table.repaint();
        }
    
        private void refreshCalendar(YearMonth month) {
            DefaultTableModel model =
                    (DefaultTableModel) view.getCreateSchedCalendar().getModel();
    
            model.setRowCount(0);
    
            int firstDay = month.atDay(1).getDayOfWeek().getValue() % 7;
            int days = month.lengthOfMonth();
    
            Object[] week = new Object[7];
            int day = 1;
    
            for (int i = 0; i < firstDay; i++) week[i] = "";
    
            for (int i = firstDay; i < 7; i++) week[i] = day++;
            model.addRow(week);
    
            while (day <= days) {
                week = new Object[7];
                for (int i = 0; i < 7 && day <= days; i++) {
                    week[i] = day++;
                }
                model.addRow(week);
            }
        }
    
        private void saveSchedule() {
    
            if (createDays.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Please Select at least one available day",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
    
            try {
                if (!connection.connect()) {
                    JOptionPane.showMessageDialog(null,
                            "Unable to connect to server.",
                            "Connection Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
    
                int monthIndex = view.getCreateSchedDate().getSelectedIndex() + 1;
    
                List<String> daysList = new ArrayList<>(createDays);
                Collections.sort(daysList);
    
                // Example fixed time block for availability
                String timeBlock = "08:00-17:00";
    
                boolean allOk = true;
    
                for (String dayStr : daysList) {
                    int day = Integer.parseInt(dayStr);
    
                    // build ISO date: 2026-MM-DD
                    String date = String.format("2026-%02d-%02d", monthIndex, day);
    
                    String xmlRequest = xmlHandler.buildSchedule(drID, date, timeBlock);
    
                    connection.send(xmlRequest);
    
                    String response = connection.receive();
                    if (!responseSuccess(response)) {
                        allOk = false;
                    }
    
                }
    
                if (allOk) {
                    JOptionPane.showMessageDialog(null,
                            "Schedule saved successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(null,
                            "Failed to save schedule (one or more days).",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
    
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Error connecting to server.",
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE);
            } finally {
                connection.disconnect();
            }
        }

        private void loadScheduleForEdit(YearMonth ym) {
            try {
                if (!connection.connect()) {
                    JOptionPane.showMessageDialog(view,
                            "Unable to connect to server.",
                            "Connection Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String xmlRequest = xmlHandler.getDoctorScheduleEntries(drID);
                connection.send(xmlRequest);

                String response = connection.receive();

                editDays.clear();

                String data = extractTagValue(response, "data");
                if (data != null && !data.isBlank()) {
                    for (String dateStr : data.split(",")) {
                        dateStr = dateStr.trim();
                        if (dateStr.isEmpty()) continue;

                        String[] parts = dateStr.split("-");
                        if (parts.length != 3) continue;

                        int year = Integer.parseInt(parts[0]);
                        int month = Integer.parseInt(parts[1]);
                        int day = Integer.parseInt(parts[2]);

                        if (year == ym.getYear() && month == ym.getMonthValue()) {
                            editDays.add(String.valueOf(day));
                        }
                    }
                }

                view.getEditSchedCalendar().repaint();

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                connection.disconnect();
            }
        }

        private void initHomeProfile() {
            // placeholders first
            setHomeUI("-", "-", "-", "-", "-");

            try {
                if (!connection.connect()) return;

                String req = "<request type=\"GET_DOCTORS\"/>";
                connection.send(req);

                String res = connection.receive();

                String data = extractTagValue(res, "data"); // <doctors>...</doctors>
                if (data == null || data.isBlank()) return;

                DoctorProfile p = parseDoctorFromDoctorsXml(data, drID);
                if (p == null) return;

                setHomeUI(p.id, p.name, p.specialization, p.status, drID);

            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                connection.disconnect();
            }
        }

        private void setHomeUI(String id, String name, String specialization, String status, String doctorId) {
            // Welcome label (optional)
            if (view.getWelcomeMsg() != null) {
                view.getWelcomeMsg().setText("Welcome Dr. " + safe(name));
            }

            // ONLY ONE TEXTPANE: infoDoc
            JTextPane pane = view.getInfoDoc();
            if (pane != null) {
                pane.setEditable(false);
                pane.setContentType("text/plain");

                String text =
                        "DOCTOR INFORMATION\n\n" +
                                "ID: " + safe(id) + "\n" +
                                "Name: " + safe(name) + "\n" +
                                "Specialization: " + safe(specialization) + "\n" +
                                "Status: " + safe(status);

                pane.setText(text);
                pane.setCaretPosition(0);
            }
        }

        private String safe(String s) {
            return (s == null || s.isBlank()) ? "-" : s;
        }

        private DoctorProfile parseDoctorFromDoctorsXml(String doctorsXml, String targetDoctorId) {
            try {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();

                Document doc = builder.parse(new InputSource(new StringReader(doctorsXml)));

                NodeList list = doc.getElementsByTagName("doctor");
                for (int i = 0; i < list.getLength(); i++) {
                    Element d = (Element) list.item(i);

                    String id = d.getAttribute("id");
                    if (!targetDoctorId.equals(id)) continue;

                    String first = getChildText(d, "firstname");
                    String last  = getChildText(d, "lastname");
                    String spec  = getChildText(d, "specialization");
                    String status = getChildText(d, "status"); // ✅ included in GET_DOCTORS

                    DoctorProfile p = new DoctorProfile();
                    p.id = id;
                    p.name = (first + " " + last).trim();
                    p.specialization = spec;
                    p.status = status;

                    return p;
                }
                return null;

            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        private String getChildText(Element parent, String tag) {
            NodeList nodes = parent.getElementsByTagName(tag);
            if (nodes.getLength() == 0 || nodes.item(0) == null) return "";
            return nodes.item(0).getTextContent().trim();
        }

        private static class DoctorProfile {
            String id;
            String name;
            String specialization;
            String status;
        }

        private void editDoctorName() {
            String newFirst = JOptionPane.showInputDialog(view, "Enter new First Name:");
            if (newFirst == null) return; // cancelled
            newFirst = newFirst.trim();
            if (newFirst.isEmpty()) {
                JOptionPane.showMessageDialog(view, "First name cannot be empty.");
                return;
            }

            String newLast = JOptionPane.showInputDialog(view, "Enter new Last Name:");
            if (newLast == null) return;
            newLast = newLast.trim();

            try {
                if (!connection.connect()) {
                    JOptionPane.showMessageDialog(view, "Unable to connect to server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String req = xmlHandler.buildUpdateDoctorNameRequest(drID, newFirst, newLast);
                connection.send(req);

                String res = connection.receive();
                boolean ok = responseSuccess(res);

                JOptionPane.showMessageDialog(view,
                        ok ? "Name updated successfully!" : "Failed to update name.",
                        ok ? "Success" : "Error",
                        ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

                if (ok) initHomeProfile(); // refresh infoDoc

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(view, "Error updating doctor name.", "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                connection.disconnect();
            }
        }

        private void editDoctorSpecialization() {
            String newSpec = JOptionPane.showInputDialog(view, "Enter new Specialization:");
            if (newSpec == null) return;
            newSpec = newSpec.trim();

            if (newSpec.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Specialization cannot be empty.");
                return;
            }

            try {
                if (!connection.connect()) {
                    JOptionPane.showMessageDialog(view, "Unable to connect to server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String req = xmlHandler.buildUpdateDoctorSpecializationRequest(drID, newSpec);
                connection.send(req);

                String res = connection.receive();
                boolean ok = responseSuccess(res);

                JOptionPane.showMessageDialog(view,
                        ok ? "Specialization updated successfully!" : "Failed to update specialization.",
                        ok ? "Success" : "Error",
                        ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

                if (ok) initHomeProfile(); // refresh infoDoc

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(view, "Error updating specialization.", "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                connection.disconnect();
            }
        }

        //
        private String extractTagValue(String xml, String tag) {
            if (xml == null) return null;
            String open = "<" + tag + ">";
            String close = "</" + tag + ">";
            int s = xml.indexOf(open);
            int e = xml.indexOf(close);
            if (s == -1 || e == -1) return null;
            return xml.substring(s + open.length(), e).trim();
        }
    
        private boolean doctorHasScheduleForMonth(int year, int month) {
            try {
                if (!connection.connect()) return false;
    
                String req = xmlHandler.getDoctorScheduleEntries(drID);
                connection.send(req);
                String res = connection.receive();
    
                String data = extractTagValue(res, "data"); // "2026-03-05,2026-03-12,..."
                if (data == null || data.isBlank()) return false;
    
                String[] dates = data.split(",");
                for (String d : dates) {
                    d = d.trim();
                    if (d.isEmpty()) continue;
    
                    String[] parts = d.split("-");
                    if (parts.length != 3) continue;
    
                    int y = Integer.parseInt(parts[0]);
                    int m = Integer.parseInt(parts[1]);
    
                    if (y == year && m == month) {
                        return true;
                    }
                }
                return false;
    
            } catch (Exception ex) {
                ex.printStackTrace();
                return false;
            } finally {
                connection.disconnect();
            }
        }

        private void updateSchedule() {

            if (editDays.isEmpty()) {
                JOptionPane.showMessageDialog(view,
                        "Please select at least one available day",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                if (!connection.connect()) {
                    JOptionPane.showMessageDialog(view,
                            "Unable to connect to server.",
                            "Connection Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int monthIndex = view.getEditDate().getSelectedIndex() + 1;

                List<String> daysList = new ArrayList<>(editDays);
                Collections.sort(daysList);

                boolean allOk = true;

                for (String dayStr : daysList) {

                    int day = Integer.parseInt(dayStr);

                    String date = String.format("2026-%02d-%02d", monthIndex, day);

                    String xmlRequest = xmlHandler.updateDoctorSchedule(drID, 2026, monthIndex, daysList);

                    connection.send(xmlRequest);

                    String response = connection.receive();

                    if (!responseSuccess(response)) {
                        allOk = false;
                    }
                }

                if (allOk) {
                    JOptionPane.showMessageDialog(view,
                            "Schedule updated successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(view,
                            "Failed to update schedule.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                connection.disconnect();
            }
        }
    
        //Helper method for successful response
        private boolean responseSuccess(String responseXml) {
            if (responseXml == null) return false;
            try {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document doc = builder.parse(new InputSource(new StringReader(responseXml)));
    
                String successText = doc.getElementsByTagName("success")
                        .item(0).getTextContent();
    
                return Boolean.parseBoolean(successText.trim());
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }
    
        private String responseData(String responseXml) {
            if (responseXml == null) return null;
            try {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document doc = builder.parse(new InputSource(new StringReader(responseXml)));
    
                NodeList data = doc.getElementsByTagName("data");
                if (data.getLength() == 0) return null;
                return data.item(0).getTextContent().trim();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
    
        private void logout() {
            int confirm = JOptionPane.showConfirmDialog(
                    view,
                    "Are you sure you want to logout?",
                    "Logout",
                    JOptionPane.YES_NO_OPTION
            );
    
            if (confirm != JOptionPane.YES_OPTION) return;
    
            // disconnect
            try { connection.disconnect(); } catch (Exception ignored) {}
    
            // close doctor window
            view.dispose();
    
            // open login window again
            SwingUtilities.invokeLater(() -> {
                LoginForm loginView = new LoginForm();
    
                ClientConnection loginConn = new ClientConnection("localhost", 6767);
                XMLRequestHandler xmlHandler = new XMLRequestHandler();
    
                new LoginController(loginView, loginConn, xmlHandler);
    
                loginView.pack();
                loginView.setLocationRelativeTo(null);
                loginView.setVisible(true);
            });
        }
        private void toggleCreate(JTable table, String day) {
            if (!createDays.add(day)) createDays.remove(day);
            table.repaint();
        }



        private void toggleEdit(JTable table, String day) {
            if (!editDays.add(day)) editDays.remove(day);
            table.repaint();
        }

        private void goToEditScheduleMonth(int monthIndex1to12) {
            view.getScheduleTabs().setSelectedIndex(1); // Edit tab
            view.getEditDate().setSelectedIndex(monthIndex1to12 - 1);
        }
    
    }
