import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.AbstractMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

public class TCPClient implements Runnable{
    private String ipAddress;
    private int tcpPort = 23645;
    private Socket server;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private BlockingQueue<DatagramPacket> requestQueue;
    private BlockingQueue<Map.Entry<DatagramPacket, String>> responseQueue;


    public TCPClient(String host, BlockingQueue<DatagramPacket> requestQueue,
                     BlockingQueue<Map.Entry<DatagramPacket, String>> responseQueue) {
        ipAddress = host;
        this.requestQueue = requestQueue;
        this.responseQueue = responseQueue;
    }

    @Override
    public void run() {
        try {
            System.out.println("Attempting TCP connection");
            server = new Socket(ipAddress, tcpPort);
            System.out.println("connected to: " + server.getInetAddress());

            output = new ObjectOutputStream(server.getOutputStream());
            output.flush();
            input = new ObjectInputStream(server.getInputStream());
            System.out.println("got I/O streams");

            while (!Thread.currentThread().isInterrupted()) {
                DatagramPacket message = requestQueue.take();
                processConnection(message);
            }

        }catch (IOException | InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
            System.out.println("tcp input and/or output streams failed");
        }
        finally { closeConnection(); }
    }


    private void processConnection(DatagramPacket message) throws IOException, InterruptedException {
        String udpMessage =new String(message.getData(),
                message.getOffset(),
                message.getLength(),
                StandardCharsets.UTF_8
        );

        udpMessage = new StringBuilder(udpMessage).reverse().toString();

        try{
            output.writeObject(udpMessage);
            output.flush();
            System.out.println("Sent to TCP server: " + udpMessage);

            String response = (String) input.readObject();
            System.out.println("Received from TCP server: " + response);

            responseQueue.put(new AbstractMap.SimpleEntry<>(message, response));

        }
        catch(ClassNotFoundException classNotFoundException) {
            System.out.println("unknown object type received");
        }
    }


    public void closeConnection() {
        System.out.println("closing connection");
        try {
            if (output != null) output.close();
            if (input != null) input.close();
            if (server != null) server.close();

            System.out.println("TCP connection has closed");

        } catch (IOException ioException){
            ioException.printStackTrace();
            System.out.println("closing tcp client failed");
        }
    }
}