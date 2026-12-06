import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer implements Runnable{
    private final int TCP_PORT = 12001;
    private final int DELAY = 1000;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private volatile boolean found;

    public TCPServer()
    {
        found = false;
    }

    public void run()
    {
        try (ServerSocket server = new ServerSocket(TCP_PORT, 100))
        {
            System.out.println("start TCP Server run");
            server.setSoTimeout(DELAY);
            while (!found) {
                try (Socket connection = server.accept()) // wait for a connection for DELAY ms
                {
                    // set up input & output stream for objects
                    output = new ObjectOutputStream(connection.getOutputStream());
                    output.flush(); // flush output buffer to send header information
                    input = new ObjectInputStream(connection.getInputStream());

                    String inputMessage;
                    do // process messages sent from client
                    {
                        try
                        {
                            inputMessage = (String) input.readObject(); // read new message
                            System.out.println("Message read.");
                        }
                        catch (ClassNotFoundException e) //input not a string
                        {
                            System.out.println("Message not read.");
                            inputMessage = ""; //ensure loops
                        }
                    } while (inputMessage.isEmpty());

                    // process connection
                    try // send object to client
                    {
                        output.writeObject(validateAndCompute(inputMessage));
                        output.flush(); // flush output to client
                    } catch (Exception e) {
                        System.err.println("Could not send TCP message to client");
                    }
                } catch (IOException e) {
                    System.err.println("Could not send receive TCP message from client");
                    found = false;
                }
                finally {
                    //  close connection
                    try {
                        output.close(); // close output stream
                        input.close(); // close input stream
                    } catch (Exception e) {
                        System.err.println("Could not close TCP Server connection");
                    }

                }
            }
        }
        catch (IOException e) {
            System.err.println("Could not create TCP Server socket");
        }

    }

    public void foundResult()
    {
        found = true;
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
