import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.util.Random;
import java.util.concurrent.Callable;

public class UDPClient implements Callable <Integer> {
    private final int UDP_PORT = 12000;
    private final int DELAY = 1000;
    private volatile int result;
    private final String serverIP;
    private volatile boolean found;


    public UDPClient(String host)
    {
        serverIP = host;
        found = false;
    }

    public Integer call() {
        try (DatagramSocket socket = new DatagramSocket()){ // any free local port
            socket.setSoTimeout(DELAY);

            while (!found) {
                byte[] data = random3Letters().getBytes();

                DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName(serverIP), UDP_PORT);
                // add debug here
                socket.send(packet);

                byte[] buffer = new byte[32];
                DatagramPacket reply = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(reply);  // if no reply found throws SocketTimeoutException
                    found = true;
                    if (reply.getLength() >= 4) {
                        return ByteBuffer.wrap(buffer).getInt();   // done
                    }
                }
                catch (Exception e)
                {
                    //not found yet, ensure loop and repeat
                    found = false;
                }
            }
        } catch (Exception e)
        {
            e.printStackTrace();
        }
        //socket.close() is implied
        return 0;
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