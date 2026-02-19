package server;

import model.Admin;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ServerMain {
    public static void main(String[] args) {
        int port = 6767;

        XMLDataProcessingHandler xml = new XMLDataProcessingHandler();

        // Seed admin if none exists
        if (xml.loadAdmins().isEmpty()) {
            List<Admin> admins = new ArrayList<>();
            admins.add(new Admin("a-1", "Admin", "System", "Password"));
            xml.saveAdmin(admins);
            System.out.println("Seeded default admin: a-1");
        }

        HealthServer healthServer = new HealthServer(port);
        new Thread(healthServer).start();
    }

}
