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
            //host = "192.168.4.91"; //Josephine's ip address 12/3 at apartment
            //host = "172.17.74.175"; //Josephine's ip address 12/6 at SC
            //host = "172.17.1.93";
            //host = "172.20.10.2";
            host = "172.17.1.93";
        }

        //threading queues
        // queue with udp packets received by udp server
        BlockingQueue<DatagramPacket> requestQueue = new LinkedBlockingDeque<>();

        //queue for packets received by tcp server
        BlockingQueue<Map.Entry<DatagramPacket, String>> responseQueue = new LinkedBlockingDeque<>();

        //creating objects from udp server and tcp client
        // both objects need the request and response queues so they know where the packets are coming from
        // and where to send them
        UDPServer udpServer = new UDPServer(requestQueue, responseQueue);
        TCPClient tcpClient = new TCPClient(host, requestQueue, responseQueue);
        System.out.println("Both constructors for udp server and tcp client work");

        ExecutorService executorService = Executors.newFixedThreadPool(3);
        System.out.println("thread pool created");

        executorService.execute(udpServer); // receives udp packets
        System.out.println("udp server thread executed");

//        executorService.execute(udpServer::sendResponses); // sends udp responses
//        System.out.println("udp server send responses thread executed");
//
//        executorService.execute(tcpClient); // connection between udp and tcp client
//        System.out.println("tcp client thread executed");


        //closes threads
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            udpServer.close();
            tcpClient.closeConnection();
            executorService.shutdownNow();
        }));
    }
}
