package chatsystem.msgexchange;

import java.net.*;
import java.io.*;

// socket.getLocalPort() 

public class MsgSender {

    private Socket communicationSocket;
    private PrintWriter out;
    private final BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));
    private volatile boolean running;

    private final int hostPort;
    private final int localPort;
    private final InetAddress localAddress;
    private final String username;
    
    public MsgSender(int hostPort, int localPort, InetAddress localAddress, String username) {
        this.hostPort = hostPort;
        this.localPort = localPort;
        this.localAddress = localAddress;
        this.username = username;
    }

    private void startConnection(String hostIP) {
        try {
            communicationSocket = new Socket(hostIP, this.hostPort, localAddress, localPort);
            out = new PrintWriter(communicationSocket.getOutputStream(), true);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void sendMessage(String msg) {
        try {
            out.println(msg);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void printMsg(String data) {
        // Print time as well (to be considered in relation to database to assure homogenicity)
        System.out.println(this.username+": "+data);
    }

    /**
     * Starts the conversation with the specified contact
     * Allows the user to type messages in a loop until they volontairly disconnect
     * Sends the message to the contact and shows the message in the users own terminal 
     * 
     * @param hostIP        address of the contact with which the user connects
     */ 
    public void startConversation(String hostIP) {
        try {
            startConnection(hostIP);
            running = true;
            while (running) {
                String data = userInput.readLine();
                if (data.equals("/disconnect")) {
                    terminate();
                    continue;
                }
                sendMessage(data);
                printMsg(data);
            }
            terminate();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Terminates the loop and closes the socket
     */
    public void terminate() {
        try {
            // Will be stored in the database in the current configuration - To be reconsidered!
            sendMessage("XXX Disconnection XXX");
            running = false;
            out.close();
            communicationSocket.close();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}