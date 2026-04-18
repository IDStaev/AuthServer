package bg.sofia.uni.fmi.authserver.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class AuthClient {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 7777;

    public static void main(String[] args) {
        String host = DEFAULT_HOST;
        int port = DEFAULT_PORT;

        for (int i = 0; i < args.length - 1; i++) {
            if ("--host".equals(args[i])) host = args[i + 1];
            if ("--port".equals(args[i])) port = Integer.parseInt(args[i + 1]);
        }

        try (Socket socket = new Socket(host, port);
             BufferedReader serverIn = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
             Scanner userIn = new Scanner(System.in, StandardCharsets.UTF_8)) {

            System.out.println("Connected to AuthServer at " + host + ":" + port);
            System.out.println("Type a command or 'quit' to exit.");

            while (userIn.hasNextLine()) {
                String line = userIn.nextLine().trim();
                if (line.equalsIgnoreCase("quit") || line.equalsIgnoreCase("exit")) {
                    break;
                }
                if (line.isBlank()) continue;

                serverOut.println(line);
                String response = serverIn.readLine();
                if (response == null) {
                    System.out.println("Server closed the connection.");
                    break;
                }

                if (response.startsWith("OK ")) {
                    System.out.println(response.substring(3));
                } else if (response.startsWith("ERR ")) {
                    System.out.println("[Error] " + response.substring(4));
                } else {
                    System.out.println(response);
                }
            }
        } catch (IOException e) {
            System.out.println("Unable to connect to the server. Try again later or contact administrator by providing the logs.");
        }
    }
}
