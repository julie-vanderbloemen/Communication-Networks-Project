import java.io.IOException;
import java.net.*;

public class UDPServer {

    private final int UDP_PORT = 12000; //port number for connection
    private DatagramSocket udpSocket; // to connect to client
    private String message; //three letter message being sent over the connection
    private final String IP_ADDRESS;
    private TCPClient tcpClient;

    public UDPServer (String host) {
        //create DatagramSocket
        IP_ADDRESS = host;

        try {
            udpSocket = new DatagramSocket(UDP_PORT);
            System.out.println("UDP Server started with port: " + UDP_PORT);

            tcpClient = new TCPClient(IP_ADDRESS);
            tcpClient.runClient(message);
        }
        catch (SocketException socketException) {
            socketException.printStackTrace();
            System.exit(1);
        }
    }

    //waiting for packets
    public void waitForPackets() {
            try {
                byte[] data = new byte [1024]; //maybe need to change byte size
                DatagramPacket receivePacket = new DatagramPacket(data, data.length);

                udpSocket.receive(receivePacket);

                message = new String( receivePacket.getData(), 0, receivePacket.getLength());
                System.out.println("UDP received: " + message);

                String response = tcpClient.runClient(message);

                if (response != null ){
                    int sum = add(response);
                    sendPacket(sum, receivePacket);
                }

            } catch (IOException ioException){
                System.out.println("IOExcepton" );
                ioException.printStackTrace();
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
