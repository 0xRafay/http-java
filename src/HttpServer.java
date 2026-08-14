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

        while (true) {
            Socket clientSocket = port.accept();
            System.out.println("New Connection from: " + clientSocket.getInetAddress());

            PushbackInputStream rawInput = new PushbackInputStream(clientSocket.getInputStream());

            if (isHttps(rawInput)) {
                System.out.println("Rejecting Https Connection!");
                clientSocket.close();
                continue;
            }
            /*
             * this is where the other magic happens
             */
            handleRequests(clientSocket);
        }
    }

    /* So, a handle request func...
     * It takes the Socket(the thing that the user browser is connected to)
     * as an argument. and is wary of any errors that come its way, with the IOException
     */
    void handleRequests(Socket clientSocket) throws IOException {

        /* Initializations */

        /* we need to get streams of bytes from the user.
         * one way or another, it doesnt stop there,
         * we also have to convert those bytes to a character representation
         * like, in raw bytes a basic hello text would look like: 72 101 108 108 111
         */
        /* fyi: 'bytes' are what we get back from getInputStream,
         * but in reality, data is transmitted in binary format.
         * its just that this function converts it to a more.. sophisticated format
         *
         * and then we convert it to.. a bit more.. sophisticated format
         */
        BufferedReader reader =
                new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

        /* ok, so we also need to send some information back to the user
         * once they do get accepted, that is..
         * again, it does the same thing as above, but in reverse..
         */
        PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true);

        OutputStream out = clientSocket.getOutputStream();

        /* readLine */
        /* a helper function to read data coming from the browser,
         * you could say, when the browser makes a request.
         * it sends some data + headers, we are currenctly parsing those headers
         */
        // also the fact that im not parsing the optional body(data)
        // that might come from the browser
        String request_line = reader.readLine();
        System.out.println("Request: " + request_line);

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
        Path filPath = Paths.get("web", path.substring(1));

        String header;
        // this is looping headers after the request line
        // we are not actually doing anything with the header rn *shrug*
        while ((header = reader.readLine()) != null && !header.isEmpty()) {
            System.out.println("Header: " + header);
            // switch cases possibly..
        }
        byte[] content = Files.readAllBytes(filPath);

        writer.println("HTTP/1.1 200 OK");
        writer.println("Content-Type: text/html");
        writer.println("Content-Length: " + content.length);
        writer.println();
        writer.flush();

        out.write(content);
        out.flush();

        clientSocket.close();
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
