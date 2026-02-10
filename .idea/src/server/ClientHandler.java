package server;

import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable{

    private Socket socket;

    public ClientHandler (Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );
                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true
                );
                ){
            String reqXML = in.readLine();

            //

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
