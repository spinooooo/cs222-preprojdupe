package server;

import server.service.AdminService;
import server.service.AppointmentService;
import server.service.DoctorService;
import server.service.ResidentService;

public class IdGenerator {
    private static AppointmentService appointmentService = new AppointmentService();
    private static DoctorService doctorService = new DoctorService();
    private static ResidentService residentService = new ResidentService();
    private static AdminService adminService = new AdminService();

    public static synchronized String generateResidentId() {
        String lastId = residentService.getLastResidentId();

        int next = 1;
        if (lastId != null) {
            int num = Integer.parseInt(lastId.substring(2));
            next = num + 1;
        }

        return String.format("r-%04d", next);
    }

    public static synchronized String generateDoctorId() {
        String lastId = doctorService.getLastDoctorId();

        int next = 1;
        if (lastId != null) {
            int num = Integer.parseInt(lastId.substring(2));
            next = num + 1;
        }

        return String.format("d-%04d", next);
    }

    public static synchronized String generateAdminId() {
        String lastId = adminService.getLastAdminId();

        int next = 1;
        if (lastId != null) {
            int num = Integer.parseInt(lastId.substring(2));
            next = num + 1;
        }

        return String.format("a-%04d", next);
    }

    public static synchronized String generateAppointmentId() {
        String lastId = appointmentService.getLastAppointmentId();

        int next = 1;
        if (lastId != null) {
            int num = Integer.parseInt(lastId.substring(2));
            next = num + 1;
        }

        return String.format("r-%04d", next);
    }
}