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

//    @Override
//    public void run() {
//        try {
//            System.out.println("UDP Server started");
//            System.out.println("Listening on: " + UDP_SOCKET.getLocalSocketAddress());
//
//            while (!UDP_SOCKET.isClosed()) {
//                byte[] buffer = new byte[1024];
//
//                DatagramPacket receivePacket =
//                        new DatagramPacket(buffer, buffer.length);
//
//                System.out.println("Waiting for UDP packet...");
//
//                UDP_SOCKET.receive(receivePacket);
//
//                System.out.println("PACKET RECEIVED!");
//                System.out.println("Source IP: " + receivePacket.getAddress());
//                System.out.println("Source port: " + receivePacket.getPort());
//                System.out.println("Data: " + new String(receivePacket.getData(), 0, receivePacket.getLength()));
//            }
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
    @Override
    public void run() {
        try {
            System.out.println("trying to run udp server run method");

            while(!UDP_SOCKET.isClosed()) {
                System.out.println("while udp socket is open try sending and receiving data");

                byte[] buffer = new byte [32]; //maybe need to change byte size
                DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
                System.out.println("datagram packet 'receivePacket' created");

                UDP_SOCKET.receive(receivePacket); // takes packet received and adds it to the queue
                System.out.println("data received through udp socket");

                requestQueue.put(receivePacket);
                System.out.println("Successful retrieval and putting of packet into request queue");
            }

        }catch (IOException | InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
            System.out.println("UDP server socket failed");
        }
    }

    //retrieved from TCPClient, executed from thread in driver
    public void sendResponses() {
        while (!UDP_SOCKET.isClosed()) { //need to send multiple times cause if not valid, sends nothing
            try {
                Map.Entry<DatagramPacket, String> response = responseQueue.take();

                DatagramPacket packet = response.getKey();
                String responseTCP = response.getValue();

                int sum = add(responseTCP);
                sendPacketSum(sum, packet);
                System.out.println("Successful sum calculated, and sent to udp client");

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
                System.out.println("Attempting to send sum from udp server to udp client");
                byte[] data = String.valueOf(sum).getBytes(StandardCharsets.UTF_8);

                //creating packet to send
                DatagramPacket sendPacket = new DatagramPacket(
                        data, data.length,
                        packetReceived.getAddress(), packetReceived.getPort()
                );

                //sending packet
                UDP_SOCKET.send(sendPacket);
                System.out.println("packet sent to udp client with the sum: " + sum); //for debugging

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
