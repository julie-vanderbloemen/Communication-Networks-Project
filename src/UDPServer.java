import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

public class UDPServer {

    private int udpPort = 12000; //port number for connection
    private DatagramSocket socket; // to connect to client
    String message; //three letter message being sent over the connection
    String ipAddress;

    public UDPServer (String host) {
        //create DatagramSocket
        ipAddress = host;
        try {
            socket = new DatagramSocket(udpPort);
        }
        catch (SocketException socketException) {
            socketException.printStackTrace();
            System.exit(1);
        }
    }

    //waiting for packets
    public void waitForPackets() {
        while(true) {
            try {
                byte[] data = message.getBytes();
                DatagramPacket receivePacket = new DatagramPacket(data, data.length);

                socket.receive(receivePacket);

                sendPacketToUdpClient(receivePacket);

            } catch (IOException ioException){
                System.out.println("IOExcepton" );
                ioException.printStackTrace();
            }
        }
    }

    private void sendPacketToUdpClient (DatagramPacket packetReceived) {
        try
        {

            byte[] data = message.getBytes();

            //creating packet to send
            DatagramPacket sendPacket = DatagramPacket(
                    data, data.length,
                    InetAddress.getByName(), udpPort);

            //sending packet
            socket.send(sendPacket);
            System.out.println("packet sent to udp client: " + message); //for debugging
        }
             catch (IOException ioException) {
                 System.out.println("ioException");
             }

    }

    private void sentPacketToTcpClient() {

    }

    //once numbers received from tcp client, add up values
    private int add(int[] values) {
        int i = values.length;
        int sum = 0;

        for (i, i < 0, i++){
            sum += values[i];
        }
    }


    public String getMessage () {
        return message;
    }


    //if value != 0
        // send value back to UDP client
    //else
        //do nothing

}
