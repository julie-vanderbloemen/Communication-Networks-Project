import java.net.DatagramPacket;
import java.net.InetAddress;

public class UDPServer {

    String message;
    public UDPServer (String address) {

    }

    //receives message from udp client
    private String receive() {
        //stores and returns letters from client
        return message;
    }


    //sends message to tcp client
    private void send () {
        try {
            System.out.println("sending packet containing " + message);

            byte[] data = message.getBytes();

            DatagramPacket sendPacket = DatagramPacket(data, data.length, InetAddress.getByName(), 1200);
        }

    }

    //once numbers received from tcp client, add up values
    private int add(int[] values) {
        int i = values.length;
        int sum = 0;

        for (i, i < 0, i++){
            sum += values[i];
        }
    }
    //if value != 0
        // send value back to udp client
    //else
        //do nothing

}
