import java.io.IOException;
import java.net.*;
import java.util.Random;
import java.util.concurrent.Callable;

public class UDPClient implements Callable <Integer> {
    private final int UDP_PORT = 23643;
    private final int DELAY = 5000;
    private final String serverIP;

    public UDPClient(String host)
    {
        serverIP = host;
    }

    public Integer call() {
        System.out.println("UDP Client called to " + serverIP);
        try (DatagramSocket socket = new DatagramSocket(UDP_PORT)){
            socket.setSoTimeout(DELAY);

            while (true) {
                String letters = random3Letters();
                byte[] data = letters.getBytes();
                System.out.println("Letters: "+ letters);
                DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName(serverIP), UDP_PORT);

                socket.send(packet);
                //System.out.println("UDP Client sent packet");

                byte[] buffer = new byte[32];
                DatagramPacket reply = new DatagramPacket(buffer, buffer.length);
                try {
                    //System.out.println("UDP Client wait for reply");
                    socket.receive(reply);  // if no reply found throws SocketTimeoutException
                    if (reply.getLength() > 0) { //ignore empty replies
                        System.out.println("UDP Server replied.");
                        return Integer.parseInt(new String(reply.getData(), 0, reply.getLength()).trim()); //done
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