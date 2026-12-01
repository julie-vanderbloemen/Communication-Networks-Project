import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;

public class UDPClient {
    private final int udpPort = 12000;
    private final int delay = 2;
    private int result;
    private String serverIP;


    public UDPClient(String host)
    {
        serverIP = host;
        result = 0; //0 is not a valid returned value
    }

    public void find() {
        try {
            DatagramSocket socket = new DatagramSocket();   // any free local port
            socket.setSoTimeout(delay);

            while (result == 0) {
                String letters = "aaa";
                byte[] data = letters.getBytes();

                DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName(serverIP), udpPort);
                // add debug here
                socket.send(packet);

                byte[] buffer = new byte[512];
                DatagramPacket reply = new DatagramPacket(buffer, buffer.length);
                socket.receive(reply);

                result = ByteBuffer.wrap(buffer).getInt();
            }

            socket.close();

        } catch (Exception e)
        {
            e.printStackTrace();
            find(); //is this valid?
        }
    }

    public int getResult()
    {
        return result;
    }
}
