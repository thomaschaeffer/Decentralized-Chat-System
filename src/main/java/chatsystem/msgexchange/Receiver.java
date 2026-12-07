package chatsystem.msgexchange;


import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

public class Receiver extends Thread {
    private volatile boolean running = true;
    private final ServerSocket serverSocket;
    private static final int PORT = 2312;

    public Receiver() throws IOException {
        this.serverSocket = new ServerSocket(PORT);
    }

    @Override
    public void run(){

        while (running) {
            try {
                Socket client = serverSocket.accept();
                Thread t = new Thread(() -> handler(client));
                t.setDaemon(true);
                t.start();
            }  catch (IOException e) {
                if (!running) {
                    break;
                }
                System.err.println("Error while accepting a connection");
            }
        }
    }

    private void handler(Socket socket) {

        String ip = socket.getInetAddress().getHostAddress();
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("[" + ip + "] " + line);
            }
        } catch (IOException e) {
            if (running) {
                System.err.println("Connection interrupted"+ e.getMessage());
            }
        } finally {
            closeSocket(socket);
        }
    }

    private static void closeSocket(Socket socket) {
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println("Error while closing the socket: " + e.getMessage());
        }
    }

    public void terminate() throws IOException{
        running = false;
        serverSocket.close();
    }
}



  
