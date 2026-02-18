package server;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServerLogger {
    private static ServerLogger instance;
    private PrintWriter writer;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MMM-dd HH:mm:ss");

    private ServerLogger () {
        try {
            writer = new PrintWriter(new FileWriter("server.txt", true), true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static synchronized ServerLogger getInstance() {
        if (instance == null) {
            instance = new ServerLogger();
        }
        return instance;
    }

    public synchronized void log (String user, String operation, String dataAffected) {
        String ts = LocalDateTime.now().format(formatter);
        String logMsg = String.format(
                "[%s] USER: %s | OPERATION %s | DATA %s",
                ts, user, operation, dataAffected
        );

        System.out.println(logMsg);

        if (writer != null) {
            writer.println(logMsg);
        }
    }

}
