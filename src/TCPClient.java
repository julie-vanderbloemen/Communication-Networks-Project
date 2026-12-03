import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TCPClient {
    private String ipAddress;
    private byte[] data;
    private Socket client;
    private int port = 12000;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private String message;

    public TCPClient(String host) {
        ipAddress = host;
        sendData(getData());
    }

    public void runClient() {
        try {
            connectToServer();
            getStreams();
            processConnection();
        }
        catch (EOFException eofException) {
            System.out.println("Client terminated connection");
        }
        catch (IOException ioException){
            ioException.printStackTrace();
        }
        finally
        {
            closeConnection();
        }
    }

    private void connectToServer() throws IOException {
        System.out.println("Attempting connection");

        client = new Socket(InetAddress.getByAddress(byte[] data), port);

        System.out.println("connected to: " + client.getInetAddress());
    }

    private void getStreams() throws IOException {
        output = new ObjectOutputStream(client.getOutputStream());
        output.flush();

        input = new ObjectInputStream(client.getInputStream());

        System.out.println("got I/O streams");
    }



    private void closeConnection() {
        System.out.println("closing connection");
        try {
            output.close();
            input.close();
            client.close();
        } catch (IOException ioException){
            ioException.printStackTrace();
        }
    }

    private void processConnection() throws IOException {
        do {
           // try{
                //reading bytes sent, converting to string so they can by read by user
                data = input.readAllBytes();
                message = new String (data, StandardCharsets.UTF_8);

                System.out.println(message);
           // }
            //catch(ClassNotFoundException classNotFoundException) {
            //    System.out.println("unknown object type received");
            //}

        }
        while (!message.equals("SERVER>> TERMIATE"));
    }
    //sends 3 letter message to tcp server
    //OR
    //sends 3 letter message to udp server
    private void sendData(byte data) {

        //sending message to tcp server
        try{
            output.writeObject ("CLIENT>>> " + message);
            output.flush();
            System.out.println("CLIENT>>> " + message);
        }
        catch (IOException ioException) {
            System.out.println("error writing object");
        }


        //sending message to udp server
        //
        //
        //
    }


    public byte getData() { return data; }

}
