import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.util.Random;

public class UDPClient implements Runnable{
    private final int udpPort = 12000;
    private final int delay = 2;
    private int result;
    private String serverIP;


    public UDPClient(String host)
    {
        serverIP = host;
        result = 0; //0 is not a valid returned value
    }

    public void run() {
        try {
            DatagramSocket socket = new DatagramSocket();   // any free local port
            socket.setSoTimeout(delay);

            while (result == 0) {
                String letters = random3Letters();
                byte[] data = letters.getBytes();

                DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName(serverIP), udpPort);
                // add debug here
                socket.send(packet);

                byte[] buffer = new byte[32];
                DatagramPacket reply = new DatagramPacket(buffer, buffer.length);
                socket.receive(reply);

                result = ByteBuffer.wrap(buffer).getInt();
            }

            socket.close();

        } catch (Exception e)
        {
            e.printStackTrace();
            run(); //is this valid?
        }
    }

    public int getResult()
    {
        return result;
    }

    private String random3Letters()
    {
        Random rand = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            sb.append((char) ('a' + rand.nextInt(26)));
        }
        return sb.toString();
    }
}