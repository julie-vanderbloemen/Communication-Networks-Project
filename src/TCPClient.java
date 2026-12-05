import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;

public class TCPClient implements Runnable{
    private String ipAddress;
    private Socket client;
    private int udpPort = 12000;
    private int tcpPort = 12001;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private BlockingQueue<DatagramPacket> queue;
    private DatagramSocket udpSocket;


    public TCPClient(String host, BlockingQueue<DatagramPacket> queue, DatagramSocket udpSocket) {
        ipAddress = host;
        this.queue = queue;
        this.udpSocket = udpSocket;
    }

    @Override
    public void run() {
        try {
            System.out.println("Attempting connection");
            client = new Socket(ipAddress, tcpPort);
            System.out.println("connected to: " + client.getInetAddress());

            output = new ObjectOutputStream(client.getOutputStream());
            output.flush();
            input = new ObjectInputStream(client.getInputStream());
            System.out.println("got I/O streams");

            while (true) {
                DatagramPacket message = queue.take();
                processConnection(message);
            }

        }catch (IOException | InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        finally { closeConnection(); }
    }


    private void processConnection(DatagramPacket message) throws IOException {

            try{
                output.writeObject("CLIENT>> " + message);
                output.flush();
                System.out.println("Sent to TCP server: " + message);

                String response = (String) input.readObject();
                System.out.println("Received from TCP server: " + response);


                //sending response to UDP server
                try(DatagramSocket udpSocket = new DatagramSocket()) {
                    byte[] data = response.getBytes(StandardCharsets.UTF_8);

                    DatagramPacket sendPacket = new DatagramPacket(
                            data, data.length,
                            InetAddress.getByName(ipAddress), udpPort
                    );

                    udpSocket.send(sendPacket);
                    System.out.println("Forwarded to UDP server: " + response);

                }catch (IOException ioException) {
                    ioException.printStackTrace();
                }
            }
            catch(ClassNotFoundException classNotFoundException) {
                System.out.println("unknown object type received");
            }
    }


    private void closeConnection() {
        System.out.println("closing connection");
        try {
            if (output != null) output.close();
            if (input != null) input.close();
            if (client != null) client.close();

            System.out.println("TCP connection has closed");

        } catch (IOException ioException){
            ioException.printStackTrace();
        }
    }

}