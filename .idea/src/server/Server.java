package server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDate;

public class Server {
    static void main() {

        int port = 6767;
        LocalDate today = LocalDate.now(); // today's time getter

        try (
                ServerSocket serverSocket = new ServerSocket(port);
                Socket socket = serverSocket.accept();
                BufferedReader streamRdr = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter streamWtr = new PrintWriter(socket.getOutputStream(), true);
                ) {


            streamWtr.println();

            // Things here chu chu chu
            // Plan ko here ilagay ung logs and timestamps

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
