import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.*;

public class HttpServer {
    void main(String[] args) throws IOException {
        int port_num = 8000;
        ServerSocket port = new ServerSocket(port_num);
        System.out.println("Listening on port: " + port_num);

        while (true) {
            Socket clientSocket = port.accept();
            System.out.println("New Connection from: " + clientSocket.getInetAddress());

            handleRequests(clientSocket);
        }
    }

    void handleRequests(Socket clientSocket) throws IOException {
        BufferedReader reader =
                new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true);

        String request_line = reader.readLine();
        System.out.println("Request: " + request_line);

        String header;
        while ((header = reader.readLine()) != null && !header.isEmpty()) {
            System.out.println("Header: " + header);
        }
        writer.println("HTTP/1.1 200 OK");
        writer.println("Content-Type: text/html");
        writer.println("Content-Length: 20");
        writer.println();
        writer.println("<h1>Hello, World! :3");

        clientSocket.close();
    }
}
