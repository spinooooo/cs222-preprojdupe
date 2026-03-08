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
    import java.time.LocalDate;
    import java.time.Year;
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

                YearMonth ym = (YearMonth) view.getCreateSchedDateComboBox().getSelectedItem();
                if (ym == null) return;

                int month = ym.getMonthValue();

                if (doctorHasScheduleForMonth(ym)) {
                    JOptionPane.showMessageDialog(
                            view,
                            "A schedule already exists for this month.\nRedirecting to Edit Schedule...",
                            "Schedule Exists",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    goToEditScheduleMonth(ym);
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
                        return;
                    }

                    Object value = table.getValueAt(row, col);
                    if (value != null && !value.toString().isBlank()) {
                        String dayStr = value.toString();

                        YearMonth ym = (YearMonth) view.getEditScheduleAppointmentComboBox().getSelectedItem();
                        if (isPastDate(ym, dayStr)) {
                            showPastDateWarning();
                            return;
                        }

                        toggleEdit(table, dayStr);

                        YearMonth selectedYm = (YearMonth) view.getEditScheduleAppointmentComboBox().getSelectedItem();
                        LocalDate selectedDate = selectedYm.atDay(Integer.parseInt(dayStr));
                        String selectedDateString = selectedDate.toString();

                        view.getSelectedDayLabel().setText("Selected Date to Edit: " + selectedDateString);

                        loadTimeslotsForEdit(selectedDate);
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
                        return;
                    }

                    Object value = table.getValueAt(row, col);
                    if (value != null && !value.toString().isBlank()) {
                        String dayStr = value.toString();

                        YearMonth ym = (YearMonth) view.getCreateSchedDateComboBox().getSelectedItem();
                        if (isPastDate(ym, dayStr)) {
                            showPastDateWarning();
                            return;
                        }

                        toggleAvailability(table, dayStr);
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
                YearMonth ym = (YearMonth) view.getEditScheduleAppointmentComboBox().getSelectedItem();
                if (ym != null) {
                    loadScheduleForEdit(ym);
                }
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
            // 1. Get all selected times and the SELECTED SERVICE TYPE
            List<String> selectedTimes = new ArrayList<>();
            for (JCheckBox box : view.getCreateSchedTimeCheckBoxes()) {
                if (box.isSelected()) {
                    selectedTimes.add(box.getText());
                }
            }

            // Get the purpose/service type from your new dropdown
            String selectedService = (String) view.getServiceTypeDropdown().getSelectedItem();

            if (createDays.isEmpty() || selectedTimes.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Select days and time slots!");
                return;
            }

            try {
                if (!connection.connect()) return;

                YearMonth selectedMonth = (YearMonth) view.getCreateSchedDateComboBox().getSelectedItem();
                if (selectedMonth == null) {
                    JOptionPane.showMessageDialog(view, "Please select a month.");
                    return;
                }

                int monthIndex = selectedMonth.getMonthValue();
                int year = selectedMonth.getYear();

                List<String> validCreateDays = new ArrayList<>();
                for (String day : createDays) {
                    if (!isPastDate(selectedMonth, day)) {
                        validCreateDays.add(day);
                    }
                }

                if (validCreateDays.isEmpty()) {
                    JOptionPane.showMessageDialog(view, "All selected dates are before today.", "Invalid Dates", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String dName = view.getWelcomeMsg().getText()
                        .replace("Welcome Dr. ", "")
                        .replace("Welcome ", "")
                        .trim();

                // 3. NESTED LOOPS: Pass the 6th parameter (selectedService) here
                for (String day : validCreateDays) {
                    String date = String.format("%04d-%02d-%02d", year, monthIndex, Integer.parseInt(day));

                    for (String timeRange : selectedTimes) {
                        String[] parts = timeRange.split(" - ");


                        String selectedPurpose = view.getServiceTypeDropdown().getSelectedItem().toString(); //

                        String xmlRequest = xmlRequestHandler.buildCreateAppointmentScheduleRequest(
                                drID,
                                dName,
                                date,
                                parts[0].trim(),
                                parts[1].trim(),
                                selectedPurpose // This is the 6th missing parameter!
                        );

                        connection.send(xmlRequest);
                        connection.receive();

                        System.out.println("Saved slot: " + date + " " + timeRange + " (" + selectedService + ")");
                    }
                }

                JOptionPane.showMessageDialog(view, "All schedules saved successfully!");
                fetchAppointments();

                YearMonth selectedEditMonth = (YearMonth) view.getEditScheduleAppointmentComboBox().getSelectedItem();
                if (selectedEditMonth != null) {
                    loadScheduleForEdit(selectedEditMonth);
                }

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

            LocalDate today = LocalDate.now();

            for (Appointment a : docAppointments) {

                if (YearMonth.from(a.getDate()).equals(ym)
                        && !a.getDate().isBefore(today)) {

                    String dayStr = String.valueOf(a.getDate().getDayOfMonth());
                    editDays.add(dayStr);

                    String dateStr = a.getDate().toString();
                    String timeStr = a.getStartTime() + "-" + a.getEndTime();
                    editAppointmentsMap.put(dateStr + "|" + timeStr, a.getAppointmentID());
                }
            }


            view.getEditSchedCalendar().repaint();
        }

        private void loadTimeslotsForEdit(LocalDate date) {
            // uncheck muna lahat ng timeslots
            for (JCheckBox box : view.getEditSchedTimeCheckBoxes()) {
                box.setSelected(false);
            }

            List<Appointment> appointments = appointmentManager.getDoctorScheduledAppointments();

            for (Appointment a : appointments) {
                if (a.getDate().equals(date)) {
                    String slot = a.getStartTime() + " - " + a.getEndTime();

                    for (JCheckBox box : view.getEditSchedTimeCheckBoxes()) {
                        if (box.getText().equals(slot)) {
                            box.setSelected(true);
                        }
                    }
                }
            }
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

        private boolean doctorHasScheduleForMonth(YearMonth ym) {
            List<Appointment> appointments = appointmentManager.getDoctorScheduledAppointments();
            if (appointments == null || appointments.isEmpty() || ym == null) return false;

            for (Appointment a : appointments) {
                if (YearMonth.from(a.getDate()).equals(ym)) {
                    return true;
                }
            }
            return false;
        }

        private void updateSchedule() {
            // 1. Validation
            if (editDays.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Please select at least one available day", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // GET THE SERVICE TYPE FROM THE UI
            String selectedService = (String) view.getServiceTypeDropdown().getSelectedItem();

            try {
                if (!connection.connect()) {
                    JOptionPane.showMessageDialog(view, "Unable to connect to server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                YearMonth ym = (YearMonth) view.getEditScheduleAppointmentComboBox().getSelectedItem();
                if (ym == null) return;

                int year = ym.getYear();
                int monthIndex = ym.getMonthValue();

                String doctorName = view.getWelcomeMsg().getText()
                        .replace("Welcome Dr. ", "")
                        .replace("Welcome ", "")
                        .trim();

                // Filter valid days
                List<String> validDays = new ArrayList<>();
                for (String day : editDays) {
                    if (!isPastDate(ym, day)) {
                        validDays.add(day);
                    }
                }

                if (validDays.isEmpty()) {
                    JOptionPane.showMessageDialog(view, "You cannot edit schedules for dates before today.", "Invalid Dates", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Set<String> selectedSlots = new HashSet<>();
                for (JCheckBox box : view.getEditSchedTimeCheckBoxes()) {
                    if (box.isSelected()) {
                        selectedSlots.add(box.getText().replace(" ", "")); // Format: HH:mm-HH:mm
                    }
                }

                if (selectedSlots.isEmpty()) {
                    JOptionPane.showMessageDialog(view, "Please select at least one time slot.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                boolean allOk = true;

                for (String dayStr : validDays) {
                    int day = Integer.parseInt(dayStr);
                    String dateStr = String.format("%04d-%02d-%02d", year, monthIndex, day);

                    Set<String> existingSlots = new HashSet<>();
                    Map<String,String> slotToAppointmentId = new HashMap<>();

                    for (String key : editAppointmentsMap.keySet()) {
                        if (key.startsWith(dateStr + "|")) {
                            String slot = key.split("\\|")[1];
                            existingSlots.add(slot);
                            slotToAppointmentId.put(slot, editAppointmentsMap.get(key));
                        }
                    }

                    // --- FIXED: Creates new slots with the 6th parameter ---
                    for (String slot : selectedSlots) {
                        if (!existingSlots.contains(slot)) {
                            String[] times = slot.split("-");

                            // PASSING selectedService AS THE 6th ARGUMENT
                            String request = xmlRequestHandler.buildCreateAppointmentScheduleRequest(
                                    drID,
                                    doctorName,
                                    dateStr,
                                    times[0],
                                    times[1],
                                    selectedService
                            );

                            connection.send(request);
                            if (!xmlResponseHandler.isSuccess(connection.receive())) {
                                allOk = false;
                            }
                        }
                    }

                    // Deletes removed slots (Logic remains the same)
                    for (String slot : existingSlots) {
                        if (!selectedSlots.contains(slot)) {
                            String appointmentId = slotToAppointmentId.get(slot);
                            if (appointmentId == null) continue;

                            String request = xmlRequestHandler.buildDeleteAppointmentScheduleRequest(appointmentId);
                            connection.send(request);
                            if (!xmlResponseHandler.isSuccess(connection.receive())) {
                                allOk = false;
                            }
                        }
                    }
                }

                if (allOk) {
                    JOptionPane.showMessageDialog(view, "Schedule updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    fetchAppointments();
                } else {
                    JOptionPane.showMessageDialog(view, "Some schedule changes could not be saved.", "Warning", JOptionPane.WARNING_MESSAGE);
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

        private void goToEditScheduleMonth(YearMonth ym) {
            if (ym == null) return;

            view.getScheduleTabs().setSelectedIndex(1); // Edit tab
            view.getEditScheduleAppointmentComboBox().setSelectedItem(ym);
        }

        //helper methods for selecting past date
        private boolean isPastDate(YearMonth ym, String dayStr) {
            try {
                if (ym == null || dayStr == null || dayStr.isBlank()) return false;

                int day = Integer.parseInt(dayStr.trim());
                java.time.LocalDate selectedDate = ym.atDay(day);

                return selectedDate.isBefore(java.time.LocalDate.now());
            } catch (Exception e) {
                return false;
            }
        }


        private void showPastDateWarning() {
            JOptionPane.showMessageDialog(
                    view,
                    "You cannot create or edit a schedule for a date before today.",
                    "Invalid Date",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
