import java.io.IOException;
import java.net.*;

public class UDPServer {

    private int udpPort = 12000; //port number for connection
    private int tcpPort;
    private DatagramSocket udpSocket; // to connect to client
    private Socket tcpSocket;
    private String message; //three letter message being sent over the connection
    private String ipAddress;
    private TCPClient tcpClient;

    public UDPServer (String host) {
        //create DatagramSocket
        ipAddress = host;
        try {
            udpSocket = new DatagramSocket(udpPort);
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
                    sendPacket(response, receivePacket);
                }
            } catch (IOException ioException){
                System.out.println("IOExcepton" );
                ioException.printStackTrace();
            }

    }

    //sending packet to UDP client
    private void sendPacket (String response, DatagramPacket packetReceived) {

        int sum = add(packetReceived.getData());

        if (sum != 0) {
            try {
                byte[] data = response.getBytes();

                //creating packet to send
                DatagramPacket sendPacket = new DatagramPacket(data, data.length, InetAddress.getByName(ipAddress), udpPort);

                //sending packet
                udpSocket.send(sendPacket);
                System.out.println("packet sent to udp client: " + message); //for debugging
            } catch (IOException ioException) {
                System.out.println("ioException");
            }
        }
    }

    //once numbers received from tcp client, add up values
    private int add(byte[] values) {
        int sum = 0;

        for (int i = 0; i < values.length; i++){
            sum += values[i];
        }
        return sum;
    }


    public String getMessage () {
        return message;
    }

    public void close() {
        if(udpSocket != null ) {
            udpSocket.close();
        }
    }

}
