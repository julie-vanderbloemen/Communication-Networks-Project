import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Must start Driver1 before Driver2
 */
public class Driver1 {
    public static void main(String[] args) {
        String host; //client and server need to be built out of if statement
        if (args.length != 0) {
            host = args[0];
        } else {
            host = "172.17.74.175"; //Josephine's IP address 12/6 hotspot
        }

        UDPClient udpClient = new UDPClient(host);
        TCPServer tcpServer = new TCPServer();

        ExecutorService executorService = Executors.newCachedThreadPool();
        executorService.execute(tcpServer);

        Future<Integer> result = executorService.submit(udpClient);
        try{
            System.out.println("Start get");
            System.out.println(result.get()); //display results
            //could throw InterruptedException or
            tcpServer.foundResultAndClose(); //stop loop in tcp thread
        } catch (ExecutionException | InterruptedException e) {
            System.err.println("Could not receive results from UDP client");
        } finally {
            executorService.shutdown(); //stop all threads
        }
    }
}
