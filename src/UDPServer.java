import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

public class UDPServer implements Runnable {

    private final int UDP_PORT = 12000; //port number for connection
    private DatagramSocket udpSocket; // to connect to client
    private BlockingQueue<DatagramPacket> requestQueue;
    private BlockingQueue<Map.Entry<DatagramPacket, String>> responseQueue;


    public UDPServer (BlockingQueue<DatagramPacket> requestQueue,
                      BlockingQueue<Map.Entry<DatagramPacket, String>> responseQueue) {
        this.requestQueue = requestQueue;
        this.responseQueue = responseQueue;

        try {
            udpSocket = new DatagramSocket(UDP_PORT);
            System.out.println("UDP Server started with port: " + UDP_PORT);
        }
        catch (SocketException e) {
            e.printStackTrace();
            System.exit(1);
            throw new RuntimeException(e);
        }
    }

    public DatagramSocket getUdpSocket() {
        return udpSocket;
    }

    @Override
    public void run() {
        try {
            while(!udpSocket.isClosed()) {
                byte[] data = new byte [1024]; //maybe need to change byte size
                DatagramPacket receivePacket = new DatagramPacket(data, data.length);

                udpSocket.receive(receivePacket);
                requestQueue.put(receivePacket);
            }

        }catch (IOException | InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
    }

    //sending to TCPClient
    public void sendResponses() {
        try {
            Map.Entry<DatagramPacket, String> response = responseQueue.take();
            DatagramPacket packet = response.getKey();

            String responseTCP = response.getValue();
            int sum = add(responseTCP);
            sendPacketSum(sum,packet);

        }catch(InterruptedException e) {
            Thread.currentThread().interrupt();
        }catch(NumberFormatException e) {
            System.out.println("Invalid numbers");
        }
    }


    //sending sum packet to UDP client
    private void sendPacketSum (int sum, DatagramPacket packetReceived) {

        if (sum != 0) {
            try {
                byte[] data = String.valueOf(sum).getBytes(StandardCharsets.UTF_8);

                //creating packet to send
                DatagramPacket sendPacket = new DatagramPacket(
                        data, data.length,
                        packetReceived.getAddress(), packetReceived.getPort()
                );

                //sending packet
                udpSocket.send(sendPacket);
                System.out.println("packet sent to udp client: " + sum); //for debugging

            } catch (IOException ioException) {
                System.out.println("ioException");
            }
        }
    }

    //once numbers received from tcp client, add up values
    private int add(String response) {
        int sum = 0;

        String[] numbers = response.trim().split("\\s+");

        for (String number : numbers){
            sum += Integer.parseInt(number);
        }

        return sum;
    }


    public void close() {
        if(udpSocket != null ) {
            udpSocket.close();
        }
    }

}
