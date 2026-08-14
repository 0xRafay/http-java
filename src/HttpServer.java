import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/*
 * An Http Server, it waits for incoming requests from a browser,
 * and accepts any connection that comes its way.
 * with the exception being an https request.
 * It can only handle one user at a time
 */
public class HttpServer {
    void main(String[] args) throws IOException {

        final int port_num = 8000;
        final String ip_address = "192.168.1.12";

        ServerSocket port = new ServerSocket();

        port.bind(new InetSocketAddress(ip_address, port_num));
        System.out.println("Listening on port: " + port_num);

        //noinspection InfiniteLoopStatement
        while (true) {
            Socket clientSocket = port.accept();
            System.out.println("New Connection from: " + clientSocket.getInetAddress());

            PushbackInputStream rawInput = new PushbackInputStream(clientSocket.getInputStream());

            if (isHttps(rawInput)) {
                System.out.println("Rejecting Https Connection!");
                clientSocket.close();
                continue;
            } else {
                handleRequests(clientSocket, rawInput);
            }
        }
    }

    void handleRequests(Socket clientSocket, PushbackInputStream rawInput) throws IOException {

        BufferedReader reader = new BufferedReader(new InputStreamReader(rawInput));

        PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true);

        OutputStream out = clientSocket.getOutputStream();

        String request_line = reader.readLine();
        System.out.println("Request: " + request_line);

        try {
            String[] parts = request_line.split(" ");
            String path = parts[1];

            if (path.equals("/favicon.ico")) {
                System.out.println("Ignoring favicon request");
                clientSocket.close();
                return;
            }
            if (path.equals("/")) {
                path = "/index.html";
            }
            Path filePath = Paths.get("src/web", path.substring(1));

            String header;
            while ((header = reader.readLine()) != null && !header.isEmpty()) {
                System.out.println("Header: " + header);
                // switch cases possibly..
            }
            byte[] content = Files.readAllBytes(filePath);
            String mimeType = Files.probeContentType(filePath);
            writer.println("HTTP/1.1 200 OK");
            writer.println("Content-Type: " + mimeType);
            writer.println("Content-Length: " + content.length);
            writer.println();
            writer.flush(); /* why use flush?
                         * Currently all the data inside println is sitting inside a buffer on the server
                         * it hasnt been sent yet, so instead of us directly writing to the user,
                         * we first make a buffer and then send all the data in one go.
                         * and that is done throught the .flush()
                         */

            out.write(content);
            out.flush(); // doesnt do much as of now

            clientSocket.close();
        } catch (IOException e) {
            System.out.println("File not found: " + e.getMessage());
            String errorMessage = "<h1>404 - File Not Found</h1>";

            writer.println("HTTP/1.1 404 Not Found");
            writer.println("Content-Type: text/html");
            writer.println("Content-Length: " + errorMessage.getBytes().length);
            writer.println();
            writer.println(errorMessage);
            writer.flush();

            clientSocket.close();
        }
    }

    Boolean isHttps(PushbackInputStream rawInput) {
        try {
            int first_byte = rawInput.read();

            if (first_byte == -1) {
                return false;
            }
            rawInput.unread(first_byte);

            return first_byte == 0x16;
        } catch (IOException e) {
            return false;
        }
    }
}
