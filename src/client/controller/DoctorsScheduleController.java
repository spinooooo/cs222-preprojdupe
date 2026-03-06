    package client.controller;
    
    import client.connection.ClientConnection;
    import client.modelmanager.AppointmentManager;
    import client.xml.XMLRequestHandler;
    import client.xml.XMLResponseHandler;
    import client.view.AvailabilityCellMarker;
    import client.view.MainFrameDoctor;
    import client.view.LoginForm;
    import model.Appointment;
    import model.Doctor;
    import org.w3c.dom.Element;
    import org.w3c.dom.NodeList;
    import javax.swing.*;
    import javax.swing.table.DefaultTableModel;
    import java.awt.*;
    import java.awt.event.ActionListener;
    import java.time.YearMonth;
    import java.util.*;
    import java.util.List;
    
    public class DoctorsScheduleController {

        private final Set<String> createDays = new HashSet<>();
        private final Set<String> editDays = new HashSet<>();

        // <date|timeslot, appointmentId>, used to map an existing timeslot to an Appointment
        private Map<String, String> editAppointmentsMap = new HashMap<>();

        MainFrameDoctor view;
        ClientConnection connection;
        XMLRequestHandler xmlRequestHandler;
        XMLResponseHandler xmlResponseHandler;
        AppointmentManager appointmentManager;
        String drID;


        public DoctorsScheduleController(MainFrameDoctor view,
                                         ClientConnection connection,
                                         XMLRequestHandler xmlHandler,
                                         String drID) {

            this.view = view;
            this.appointmentManager = new AppointmentManager();
            this.connection = connection;
            this.xmlRequestHandler = xmlHandler;
            this.xmlResponseHandler = new XMLResponseHandler();
            this.drID = drID;

            view.getCreateSchedCalendar().setDefaultRenderer(Object.class, new AvailabilityCellMarker(createDays));
            view.getEditSchedCalendar().setDefaultRenderer(Object.class, new AvailabilityCellMarker(editDays));

            fetchDoctor();
            fetchAppointments();
            initListeners();
        }

        private void fetchAppointments() {
            try {
                if (!connection.connect()) {
                    JOptionPane.showMessageDialog(view, "Could not connect to server");
                    return;
                }

                String xmlRequest = xmlRequestHandler
                        .buildGetDoctorScheduledAppointmentsRequest(drID);
                connection.send(xmlRequest);
                String xmlResponse = connection.receive();

                List<Appointment> appointments = xmlResponseHandler.parseListOfAppointments(xmlResponse);
                appointmentManager.setDoctorScheduledAppointments(appointments);

                // update ung laman ng editDays since naiba
                editDays.clear();
                YearMonth currentMonth = (YearMonth) view.getEditScheduleAppointmentComboBox().getSelectedItem();
                for (Appointment a : appointments) {
                    if (a.getDate().getYear() == currentMonth.getYear()
                            && a.getDate().getMonthValue() == currentMonth.getMonthValue()) {
                        editDays.add(String.valueOf(a.getDate().getDayOfMonth()));
                    }
                }
                view.getEditSchedCalendar().repaint();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(view, "Failed to fetch appointments.", "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                connection.disconnect();
            }
        }

        private void fetchDoctor() {
            try {
                if  (!connection.connect()) {
                    JOptionPane.showMessageDialog(view, "Could not connect to server");
                    return;
                }

                // Build request to get doctor info by ID
                String xmlRequest = xmlRequestHandler.buildGetDoctorRequest(drID);
                connection.send(xmlRequest);
                String xmlResponse = connection.receive();

                // Parse doctor info from XML
                Doctor doctor = xmlResponseHandler.parseDoctor(xmlResponse);

                if (doctor == null) {
                    JOptionPane.showMessageDialog(view, "Failed to fetch doctor information.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update home UI with fetched info
                setHomeUI(
                        doctor.getID(),
                        doctor.getFullName(),
                        doctor.getSpecialization(),
                        doctor.getStatus()
                );

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(view, "Error fetching doctor information.", "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                connection.disconnect();
            }
        }


        private void initListeners() {
    
            view.getLogoutButton().addActionListener(e -> logout());

            view.getCreateSchedDateComboBox().addActionListener(e -> {
                int month = view.getCreateSchedDateComboBox().getSelectedIndex() + 1;
                int year = java.time.Year.now().getValue();
                YearMonth ym = YearMonth.of(year, month);

                if (doctorHasScheduleForMonth(year, month)) {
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
                        String dayStr = value.toString();
                        toggleEdit(table, dayStr);

                        // Load timeslots for that date
                        YearMonth ym = (YearMonth) view.getEditScheduleAppointmentComboBox().getSelectedItem();
                        int year = ym.getYear();
                        int month = ym.getMonthValue();
                        String dateStr = String.format("%04d-%02d-%02d", year, month, Integer.parseInt(dayStr));

                        Set<String> existingSlots = new HashSet<>();
                        for (String key : editAppointmentsMap.keySet()) {
                            if (key.startsWith(dateStr + "|")) {
                                existingSlots.add(key.split("\\|")[1]); // HH:MM-HH:MM part
                            }
                        }

                        for (JCheckBox box : view.getEditSchedTimeCheckBoxes()) {
                            // pre-select boxes that exist
                            box.setSelected(existingSlots.contains(box.getText()));

                            // Remove previous listeners to avoid duplicates
                            for (ActionListener al : box.getActionListeners()) {
                                box.removeActionListener(al);
                            }

                            // Attach new listener to track changes
                            box.addActionListener(ev -> {
                                // Nothing to store in a map now — selected state will be read in updateSchedule()
                            });
                        }
                    }
                }
            });

    
            view.getEditScheduleAppointmentComboBox().addActionListener(e -> {
                YearMonth ym = (YearMonth) view.getEditScheduleAppointmentComboBox().getSelectedItem();
    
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

            // calendar properties setup
            view.getCreateSchedCalendar().setCellSelectionEnabled(true);
            view.getCreateSchedCalendar().setRowSelectionAllowed(false);
            view.getCreateSchedCalendar().setColumnSelectionAllowed(false);
            view.getEditSchedCalendar().setCellSelectionEnabled(true);
            view.getEditSchedCalendar().setRowSelectionAllowed(false);
            view.getEditSchedCalendar().setColumnSelectionAllowed(false);

            view.getEditName().addActionListener(e -> editDoctorName());

        }
    
        private void toggleAvailability(JTable table, String day) {
            if (createDays.contains(day)) {
                createDays.remove(day);
            } else {
                createDays.add(day);
            }
            table.repaint();
        }
    
        private void saveSchedule() {
            // null check for days he wants to make a schedule for
            if (createDays.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Please Select at least one available day",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            // get all the selected times slots Doctor wants to make for schedule
            List<String> selectedTimes = new ArrayList<>();
            for (JCheckBox box : view.getCreateSchedTimeCheckBoxes()) {
                if (box.isSelected()) {
                    selectedTimes.add(box.getText());
                }
            }
            // null selected time check
            if (selectedTimes.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Please select at least one time slot");
                return;
            }

            try {
                if (!connection.connect()) {
                    JOptionPane.showMessageDialog(view,"Could not connect to server");
                    return;
                }
                int monthIndex = view.getCreateSchedDateComboBox().getSelectedIndex() + 1; // plus one becus index starts at 0
                int year =( (YearMonth) Objects.requireNonNull(view.getCreateSchedDateComboBox().getSelectedItem())).getYear();
                String dName = view.getWelcomeMsg().getText().replace("Welcome Dr. ", "").trim();

                // for every one of the days, make an appointment for every timeslot selected
                for (String dayStr : createDays) {
                    String date = String.format("%04d-%02d-%02d", year, monthIndex , Integer.parseInt(dayStr));
                    for (String time : selectedTimes) {
                        String xmlRequest = xmlRequestHandler.buildCreateAppointmentScheduleRequest(drID, dName, date, time);
                        connection.send(xmlRequest);
                        String response = connection.receive();
                        if (!xmlResponseHandler.isSuccess(response)) {
                            JOptionPane.showMessageDialog(view, xmlResponseHandler.getMessage(response));
                            return;
                        }
                    }
                }
                JOptionPane.showMessageDialog(view, "Schedule saved successfully!");
                createDays.clear();
                uncheckTimeSlots();
                view.getCreateSchedCalendar().repaint();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                connection.disconnect();
            }
        }

        private void uncheckTimeSlots() {
            for (JCheckBox box : view.getCreateSchedTimeCheckBoxes()) {
                box.setSelected(false);
            }
        }

        private void loadScheduleForEdit(YearMonth ym) {
            editDays.clear();
            editAppointmentsMap.clear();

            List<Appointment> docAppointments = appointmentManager.getDoctorScheduledAppointments();
            appointmentManager.setDoctorScheduledAppointments(docAppointments);

            for (Appointment a : docAppointments) {
                if (a.getDate().getYear() == ym.getYear()
                        &&  a.getDate().getMonthValue() == ym.getMonthValue()) {

                    String dayStr = String.valueOf(a.getDate().getDayOfMonth());
                    editDays.add(dayStr);

                    String dateStr = a.getDate().toString();
                    String timeStr = a.getStartTime().toString() + "-" + a.getEndTime().toString();
                    editAppointmentsMap.put(dateStr+"|"+timeStr, a.getAppointmentID());
                }
            }

            view.getEditSchedCalendar().repaint();
        }

        private void setHomeUI(String id, String name, String specialization, String status) {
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

        private String getChildText(Element parent, String tag) {
            NodeList nodes = parent.getElementsByTagName(tag);
            if (nodes.getLength() == 0 || nodes.item(0) == null) return "";
            return nodes.item(0).getTextContent().trim();
        }

        private void editDoctorName() {
            try {
                // Confirm and get First Name
                int confirmFirst = JOptionPane.showConfirmDialog(view, "Do you want to change your First Name?", "Edit Name", JOptionPane.YES_NO_OPTION);
                String newFirst = null;
                if (confirmFirst == JOptionPane.YES_OPTION) {
                    newFirst = JOptionPane.showInputDialog(view, "Enter new First Name:");
                    if (newFirst != null) newFirst = newFirst.trim();
                    if (newFirst == null || newFirst.isEmpty()) {
                        JOptionPane.showMessageDialog(view, "First name cannot be empty.", "Warning", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                // Confirm and get Last Name
                int confirmLast = JOptionPane.showConfirmDialog(view, "Do you want to change your Last Name?", "Edit Name", JOptionPane.YES_NO_OPTION);
                String newLast = null;
                if (confirmLast == JOptionPane.YES_OPTION) {
                    newLast = JOptionPane.showInputDialog(view, "Enter new Last Name:");
                    if (newLast != null) newLast = newLast.trim();
                    if (newLast == null || newLast.isEmpty()) {
                        JOptionPane.showMessageDialog(view, "Last name cannot be empty.", "Warning", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                // Confirm and get Middle Name
                int confirmMiddle = JOptionPane.showConfirmDialog(view, "Do you want to change your Middle Name?", "Edit Name", JOptionPane.YES_NO_OPTION);
                String newMiddle = null;
                if (confirmMiddle == JOptionPane.YES_OPTION) {
                    newMiddle = JOptionPane.showInputDialog(view, "Enter new Middle Name:");
                    if (newMiddle != null) newMiddle = newMiddle.trim();
                }

                // If nothing to update, skip
                if (newFirst == null && newLast == null && newMiddle == null) {
                    return;
                }

                // Connect and send update
                if (!connection.connect()) {
                    JOptionPane.showMessageDialog(view, "Unable to connect to server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Build request with only the parts that changed
                String req = xmlRequestHandler.buildUpdateDoctorNameRequest(drID, newFirst, newLast, newMiddle);
                connection.send(req);

                String res = connection.receive();
                boolean ok = xmlResponseHandler.isSuccess(res);

                JOptionPane.showMessageDialog(view,
                        ok ? "Name updated successfully!" : "Failed to update name.",
                        ok ? "Success" : "Error",
                        ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

                // Refresh home UI with new info
                if (ok) fetchDoctor();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(view, "Error updating doctor name.", "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                connection.disconnect();
            }
        }
    
        private boolean doctorHasScheduleForMonth(int year, int month) {
            List<Appointment> appointments = appointmentManager.getDoctorScheduledAppointments();
            if(appointments == null || appointments.isEmpty()) return false;

            for (Appointment a : appointments) {
                if (a.getDate().getYear() == year && a.getDate().getMonthValue() == month) return true;
            }
            return false;
        }

        private void updateSchedule() {
            // null check if user didn't select a day in edit schedule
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
                YearMonth ym = (YearMonth) view.getEditScheduleAppointmentComboBox().getSelectedItem();
                int year = ym.getYear();
                int monthIndex = ym.getMonthValue();

                boolean allOk = true;
                for (String dayStr : editDays) {
                    int day = Integer.parseInt(dayStr);
                    String dateStr = String.format("%04d-%02d-%02d", year, monthIndex, day);

                    Set<String> existingTimes = new HashSet<>();
                    for (String key : editAppointmentsMap.keySet()) {
                        if (key.startsWith(dateStr+"|")) {
                            String slotLabel = key.split("\\|")[1];
                            existingTimes.add(slotLabel);
                        }
                    }

                    Set<String> userSelectedTimes = new HashSet<>();
                    for (JCheckBox box : view.getEditSchedTimeCheckBoxes()) {
                        if (box.isSelected()) {
                            userSelectedTimes.add(box.getText());
                        }
                    }

// CREATE new appointments (selected but not existing)
                    for (String slotLabel : userSelectedTimes) {
                        if (!existingTimes.contains(slotLabel)) {
                            String xmlRequest = xmlRequestHandler.buildCreateAppointmentScheduleRequest(
                                    drID,
                                    view.getWelcomeMsg().getText().replace("Welcome Dr. ", "").trim(),
                                    dateStr,
                                    slotLabel
                            );
                            connection.send(xmlRequest);
                            String response = connection.receive();
                            if (!xmlResponseHandler.isSuccess(response)) allOk = false;
                        }
                    }

// DELETE removed appointments (existing but no longer selected)
                    for (String slotLabel : existingTimes) {
                        if (!userSelectedTimes.contains(slotLabel)) {
                            String xmlRequest = xmlRequestHandler
                                    .buildDeleteAppointmentScheduleRequest(
                                            editAppointmentsMap.get(slotLabel)
                            );
                            connection.send(xmlRequest);
                            String response = connection.receive();
                            if (!xmlResponseHandler.isSuccess(response)) allOk = false;
                        }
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
    
                ClientConnection loginConn = new ClientConnection(6767);
                loginConn.setHostIP(connection.getHostIP());
                XMLRequestHandler xmlHandler = new XMLRequestHandler();
    
                new LoginController(loginView, loginConn, xmlHandler);
    
                loginView.pack();
                loginView.setLocationRelativeTo(null);
                loginView.setVisible(true);
            });
        }

        private void toggleEdit(JTable table, String day) {
            if (!editDays.add(day)) editDays.remove(day);
            table.repaint();
        }

        private void goToEditScheduleMonth(int monthIndex1to12) {
            view.getScheduleTabs().setSelectedIndex(1); // Edit tab
            view.getEditScheduleAppointmentComboBox().setSelectedIndex(monthIndex1to12 - 1);
        }
    
    }
