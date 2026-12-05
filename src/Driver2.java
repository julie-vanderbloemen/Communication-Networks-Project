import java.net.DatagramPacket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingDeque;

public class Driver2 {
    public static void main (String[] args) {

        String host;
        if (args.length != 0) {
            host = args[0];
        }
        else {
            host = "192.168.4.91"; //Josephine's ip address 12/3 at apartment
        }

        BlockingQueue<DatagramPacket> queue = new LinkedBlockingDeque<>();
        UDPServer udpServer = new UDPServer(queue);
        TCPClient tcpClient = new TCPClient(host, queue, udpServer.getUdpSocket());

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        executorService.execute(udpServer);
        executorService.execute(tcpClient);


        udpServer.run(); //runs UDP server
        udpServer.close();
    }
}
