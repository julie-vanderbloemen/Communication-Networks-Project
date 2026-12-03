import java.io.IOException;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.Random;
import java.util.concurrent.Callable;

public class UDPClient implements Callable <Integer> {
    private final int UDP_PORT = 12000;
    private final int DELAY = 1000;
    private final String serverIP;

    public UDPClient(String host)
    {
        serverIP = host;
    }

    public Integer call() {
        try (DatagramSocket socket = new DatagramSocket()){ // any free local port
            socket.setSoTimeout(DELAY);

            while (true) {
                byte[] data = random3Letters().getBytes();

                DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName(serverIP), UDP_PORT);
                // add debug here
                socket.send(packet);

                byte[] buffer = new byte[32];
                DatagramPacket reply = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(reply);  // if no reply found throws SocketTimeoutException
                    if (reply.getLength() >= 4) {
                        return ByteBuffer.wrap(buffer).getInt();   // done
                    }
                }
                catch (Exception e)
                {
                    //not found yet, loop and repeat
                }
            }
        } catch (IOException e)
        {
            System.err.println("Could not send UDP message to server");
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