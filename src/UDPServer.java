import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

public class UDPServer implements Runnable {

    private final int UDP_PORT = 23644; //port number for connection
    private final DatagramSocket UDP_SOCKET; // to connect to client
    private BlockingQueue<DatagramPacket> requestQueue;
    private BlockingQueue<Map.Entry<DatagramPacket, String>> responseQueue;


    public UDPServer (BlockingQueue<DatagramPacket> requestQueue,
                      BlockingQueue<Map.Entry<DatagramPacket, String>> responseQueue) {
        this.requestQueue = requestQueue;
        this.responseQueue = responseQueue;

        try {
            UDP_SOCKET = new DatagramSocket(UDP_PORT); //establishing udp socket to listen for client
            System.out.println("UDP Server started with port: " + UDP_PORT);
        }
        catch (SocketException e) {
            System.out.println("failed to create/access udp socket");
            e.printStackTrace();
            System.exit(1);
            throw new RuntimeException(e);
        }
    }


    @Override
    public void run() {
        try {
            System.out.println("trying to run udp server run method");

            while(!UDP_SOCKET.isClosed()) {

                byte[] buffer = new byte [32];
                DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
                System.out.println("datagram packet 'receivePacket' created");

                UDP_SOCKET.receive(receivePacket); // takes packet received and adds it to the queue
                System.out.println("Message (letters): " +
                        new String(receivePacket.getData(), 0, receivePacket.getLength()));

                requestQueue.put(receivePacket);
                System.out.println("received and put packet in request queue");
            }

        }catch (IOException | InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
            System.out.println("UDP server socket failed");
        }
    }

    //retrieved from TCPClient, executed from thread in driver
    public void sendResponses() {
        while (!UDP_SOCKET.isClosed()) {
            try {

                Map.Entry<DatagramPacket, String> response = responseQueue.take();

                DatagramPacket packet = response.getKey();
                String responseTCP = response.getValue();

                int sum = add(responseTCP);
                sendPacketSum(sum, packet);


            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("sending to TCP client failed");
            } catch (NumberFormatException e) {
                System.out.println("Invalid numbers");
                System.out.println("sending to TCP client failed");

            }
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

                UDP_SOCKET.send(sendPacket);
                System.out.println("Packet sent to udp client with the sum: " + sum); //for debugging

            } catch (IOException ioException) {
                System.out.println("ioException, failed send of sum to udp client");
            }
        }
    }

    //once numbers received from tcp client, add up values
    private int add(String response) {
        int sum = 0;

        String[] numbers = response.trim().split(",");

        for (String number : numbers){
            sum += Integer.parseInt(number);
        }

        return sum;
    }


    public void close() {
        if(UDP_SOCKET != null ) {
            UDP_SOCKET.close();
        }
    }

}
