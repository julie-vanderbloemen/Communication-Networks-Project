import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer implements Runnable{
    private final int TCP_PORT = 12001;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private ServerSocket server;
    private Socket connection;
    private volatile boolean found;

    public TCPServer()
    {
        found = false;
    }

    public void run()
    {
        try {
            server = new ServerSocket(TCP_PORT, 100);

            while (!found)
            {
                try
                {
                    // wait for a connection
                    connection = server.accept(); // allow server to accept connection

                    // get input & output streams
                    // set up output stream for objects
                    output = new ObjectOutputStream(connection.getOutputStream());
                    output.flush(); // flush output buffer to send header information

                    // set up input stream for objects
                    input = new ObjectInputStream(connection.getInputStream());

                    String inputMessage;
                    do // process messages sent from client
                    {
                        inputMessage = (String) input.readObject(); // read new message
                    } while (inputMessage.isEmpty());

                    // process connection
                    try // send object to client
                    {
                        output.writeObject(validateAndCompute(inputMessage));
                        output.flush(); // flush output to client
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }

                }
                finally
                {
                    //  close connection
                    try
                    {
                        output.close(); // close output stream
                        input.close(); // close input stream
                        connection.close(); // close socket
                    }
                    catch (IOException e)
                    {
                        e.printStackTrace();
                    }

                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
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
