public class Driver2 {
    public static void main (String[] args) {

        String host;
        if (args.length != 0) {
            host = args[0];
        }
        else {
            host = "192.168.4.91"; //Josephine's ip address 12/3 at apartment
        }

        UDPServer udpServer = new UDPServer(host);
        udpServer.waitForPackets(); //runs UDP server
        udpServer.close();

        //TCP client created in UDP server class
    }
}
