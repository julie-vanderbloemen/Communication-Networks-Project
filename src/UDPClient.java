import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;

public class UDPClient {
    private final int udpPort = 12000;
    private final int delay = 2;
    private boolean found;
    private int result;
    private String serverIP;


    public UDPClient(String host)
    {
        serverIP = host;
        found = false;
    }

    public void find() {
        try {
            DatagramSocket socket = new DatagramSocket();   // any free local port
            socket.setSoTimeout(delay);

            while (!found) {
                String letters = "aaa";
                byte[] data = letters.getBytes();

                DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName(serverIP), udpPort);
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
        }
    }

    public int getResult()
    {
        return result;
    }
}
