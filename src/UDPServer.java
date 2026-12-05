import java.io.IOException;
import java.net.*;
import java.util.concurrent.BlockingQueue;

public class UDPServer implements Runnable {

    private final int UDP_PORT = 12000; //port number for connection
    private DatagramSocket udpSocket; // to connect to client
    private String message; //three letter message being sent over the connection
    private BlockingQueue<DatagramPacket> queue;
    private TCPClient tcpClient;

    public UDPServer (BlockingQueue<DatagramPacket> queue) {
        this.queue = queue;

        try {
            udpSocket = new DatagramSocket(UDP_PORT);
            System.out.println("UDP Server started with port: " + UDP_PORT);
        }
        catch (SocketException socketException) {
            socketException.printStackTrace();
            System.exit(1);
        }
    }

    public DatagramSocket getUdpSocket() {
        return udpSocket;
    }

    @Override
    public void run() {
        try {
            while(true) {
                byte[] data = new byte [1024]; //maybe need to change byte size
                DatagramPacket receivePacket = new DatagramPacket(data, data.length);

                udpSocket.receive(receivePacket);
                queue.put(receivePacket);
                tcpClient.run();

//                if (response != null ){
//                    int sum = add(response);
//                    sendPacket(sum, receivePacket);
//                }
            }
        }catch (IOException | InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
    }

    //sending packet to UDP client
    private void sendPacket (int sum, DatagramPacket packetReceived) {

        if (sum != 0) {
            try {
                byte[] data = String.valueOf(sum).getBytes();

                //creating packet to send
                DatagramPacket sendPacket = new DatagramPacket(
                        data, data.length,
                        packetReceived.getAddress(), packetReceived.getPort()
                );

                //sending packet
                udpSocket.send(sendPacket);
                System.out.println("packet sent to udp client: " + message); //for debugging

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
