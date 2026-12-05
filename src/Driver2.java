import java.net.DatagramPacket;
import java.util.Map;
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

        BlockingQueue<DatagramPacket> requestQueue = new LinkedBlockingDeque<>();
        BlockingQueue<Map.Entry<DatagramPacket, String>> responseQueue = new LinkedBlockingDeque<>();

        UDPServer udpServer = new UDPServer(requestQueue, responseQueue);
        TCPClient tcpClient = new TCPClient(host, requestQueue, responseQueue);

        ExecutorService executorService = Executors.newFixedThreadPool(3);

        executorService.execute(udpServer);
        executorService.execute(udpServer::sendResponses);

        executorService.execute(tcpClient);


        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            udpServer.close();
            tcpClient.closeConnection();
            executorService.shutdownNow();
        }));
    }
}
