package server;

import model.Admin;
import client.config.ServerConfig;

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
        // Load configuration to get the server port
        ServerConfig config = new ServerConfig();
        ServerConfig.ServerProfile activeProfile = config.getActiveProfile();
        int port = activeProfile.getPort();

        System.out.println("====================================");
        System.out.println("Configuration loaded from: config/server-profiles.properties");
        System.out.println("Active Profile: " + activeProfile.getName());
        System.out.println("Configured Port: " + port);
        System.out.println("====================================");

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
