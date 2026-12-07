import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class TCPServer implements Runnable{
    private final int TCP_PORT = 23645;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private Socket connection;
    private volatile boolean found;

    public TCPServer()
    {
        found = false;
    }

    public void run()
    {
        while (!found) {
            try (ServerSocket server = new ServerSocket(TCP_PORT, 100)) {
                System.out.println("Start TCP Server run.");

                connection = server.accept(); // wait for a connection for DELAY ms
                System.out.println("TCP Handshake complete.");

                // set up input & output stream for objects
                output = new ObjectOutputStream(connection.getOutputStream());
                output.flush(); // flush output buffer to send header information
                input = new ObjectInputStream(connection.getInputStream());

                while (!found) {
                    String inputMessage;
                    try {
                        inputMessage = (String) input.readObject(); // read new message
                        System.out.println("TCP message received: "+ inputMessage);
                    } catch (ClassNotFoundException e) //input not a string
                    {
                        System.out.println("Message not read.");
                        inputMessage = ""; //ensure loops
                    }
                    // send message
                    String outputMessage = validateAndCompute(inputMessage);
                    System.out.println("TCP message sending: "+outputMessage);
                    output.writeObject(outputMessage);
                    output.flush(); // flush output to client
                }
            } catch (IOException e) {
                if(!found) {
                    System.err.println("TCP connection failed");
                }
                try {
                    if (connection != null)
                        connection.close();
                } catch (IOException closeE) {
                    System.err.println("Socket failed to close.");
                }

            }
        }
    }

    public void foundResultAndClose()
    {
        found = true;

        //  close connection
        try {
            output.close();
            input.close();
            connection.close();
        } catch (Exception e) {
            System.err.println("Could not close TCP Server connection");
        }
    }

    private String validateAndCompute(String letters)
    {
        if (letters.matches(".*[aeiou].*"))
        {
            return "0";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < letters.length(); i++) {
            sb.append((int) letters.charAt(i) - 41);
            sb.append(",");
        }
        return sb.deleteCharAt(sb.length()-1).toString(); //remove last comma
    }
}
