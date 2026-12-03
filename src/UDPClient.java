import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.util.Random;

public class UDPClient implements Runnable{
    private final int UDP_PORT = 12000;
    private final int DELAY = 1000;
    private volatile int result;
    private final String serverIP;
    private boolean found;


    public UDPClient(String host)
    {
        serverIP = host;
        found = false; //0 is not a valid returned value
    }

    public void run() {
        try (DatagramSocket socket = new DatagramSocket()){ // any free local port
            socket.setSoTimeout(DELAY);

            while (found) {
                byte[] data = random3Letters().getBytes();

                DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName(serverIP), UDP_PORT);
                // add debug here
                socket.send(packet);

                byte[] buffer = new byte[32];
                DatagramPacket reply = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(reply);  // if no reply found throws SocketTimeoutException
                    result = ByteBuffer.wrap(buffer).getInt(); //if not 4 bits for int, throws BufferUnderflowException
                    found = true;
                }
                catch (Exception e)
                {
                    //not found yet, loop and repeat
                    run();
                }
            }
        } catch (Exception e)
        {
            e.printStackTrace();
        }
        //socket.close() is implied
    }

    public int getResult()
    {
        return result;
    }

    public boolean getFound()
    {
        return found;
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