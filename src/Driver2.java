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
            host = "172.17.1.93"; //Julie's ip address 12/6
        }

        // queue with udp packets received by udp server
        BlockingQueue<DatagramPacket> requestQueue = new LinkedBlockingDeque<>();

        //queue for packets received by tcp server
        BlockingQueue<Map.Entry<DatagramPacket, String>> responseQueue = new LinkedBlockingDeque<>();

        //creating objects from udp server and tcp client
        UDPServer udpServer = new UDPServer(requestQueue, responseQueue);
        TCPClient tcpClient = new TCPClient(host, requestQueue, responseQueue);
        System.out.println("Both constructors for udp server and tcp client work");

        ExecutorService executorService = Executors.newFixedThreadPool(3);
        System.out.println("thread pool created");

        executorService.execute(udpServer);
        System.out.println("udp server thread executed");

        executorService.execute(udpServer::sendResponses);
        System.out.println("udp server send responses thread executed");

        executorService.execute(tcpClient);
        System.out.println("tcp client thread executed");


        //closes threads
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            udpServer.close();
            tcpClient.closeConnection();
            executorService.shutdownNow();
        }));
    }
}
