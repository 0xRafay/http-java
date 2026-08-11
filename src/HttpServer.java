import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.PushbackInputStream;
import java.net.*;
import java.util.Date;

public class HttpServer {
    void main(String[] args) throws IOException {
        int port_num = 8000;
        ServerSocket port = new ServerSocket();
        port.bind(new InetSocketAddress("192.168.1.12", 8000));
        System.out.println("Listening on port: " + port_num);

        while (true) {
            /* it doesnt not handle it in any way.
             * It doesnt reject the request, but it also doesnt accept it
             */
            Socket clientSocket = port.accept();
            System.out.println("New Connection from: " + clientSocket.getInetAddress());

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

        clientSocket.setSoTimeout(5000);

        InputStream rawInput = clientSocket.getInputStream();
        PushbackInputStream pushBackStream = new PushbackInputStream(rawInput, 1);

        int first_byte = pushBackStream.read();
        if (first_byte == 0x16) {
            System.out.println("Https connection Detected!");
            handleHttps(clientSocket);
            return;
        }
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

        /* readLine */
        /* a helper function to read data coming from the browser,
         * you could say, when the browser makes a request.
         * it sends some data + headers, we are currenctly parsing those headers
         */
        // also the fact that im not parsing the optional body(data)
        // that might come from the browser
        String request_line = reader.readLine();
        System.out.println("Request: " + request_line);

        String header;
        // this is looping headers after the request line
        // we are not actually doing anything with the header rn *shrug*
        while ((header = reader.readLine()) != null && !header.isEmpty()) {
            System.out.println("Header: " + header);
        }
        Date today = new Date();
        // TODO: Write a better implementation, so i can write big big html file :)
        String body = "<h1>Hello, World! :3</h1>" + "<h1>Todays date: </h1>" + today;

        writer.println("HTTP/1.1 200 OK");
        writer.println("Content-Type: text/html");
        // this actually affects the browsers behavior
        writer.println("Content-Length: " + body.getBytes().length);
        writer.println();
        writer.println(body);

        clientSocket.close();
    }

    void handleHttps(Socket clientSocket) throws IOException {
        String redirect =
                "HTTP/1.1 302 Found\r\n"
                        + "Location: http://192.168.1.12:8000/\r\n"
                        + "Connection: close\r\n"
                        + "Content-Length: 0\r\n"
                        + "\r\n";
        OutputStream out = clientSocket.getOutputStream();
        out.write(redirect.getBytes());
        out.flush();
        clientSocket.close();
    }
}
