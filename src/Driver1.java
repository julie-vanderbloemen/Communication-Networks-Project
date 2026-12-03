import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Driver1 {
    public static void main(String[] args) {
        String host; //client and server need to be built out of if statement
        if (args.length != 0) {
            host = args[0];
        } else {
            //Julie's 11/30 IP address
            host= "192.168.4.61";
        }

        UDPClient udpClient = new UDPClient(host);
        TCPServer tcpServer = new TCPServer();

        ExecutorService executorService = Executors.newCachedThreadPool();
        executorService.execute(udpClient);
        executorService.execute(tcpServer);

        while(!udpClient.getFound()){ //wait until its found
            //change is on a different thread
        }

        tcpServer.foundResult(); //stop loop in tcp thread
        System.out.print(udpClient.getResult()); //display results
        executorService.shutdown(); //stop all threads
    }
}
