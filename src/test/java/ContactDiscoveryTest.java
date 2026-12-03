import chatsystem.app.*;
import chatsystem.contactdiscovery.*;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.SocketException;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Tests for the contact discovery feature.
 * They check that the Receiver, the Sender, SendUpdate, Disconnection and UserList
 * Each test releases its sockets in a finally block, so the ports are free for the next test.
 */
public class ContactDiscoveryTest {

    private static final int senderPort = 4445;
    private static final int socketPort = 4444;

    /**
     * Checks that a Receiver can be started and stopped without error.
     */
    @Test
    void ReceiverTest() throws SocketException, InterruptedException {
        UserList myList = new UserList();
        Receiver receiver = new Receiver(myList);
        try{
            receiver.setDaemon(true);
            receiver.start();
            assertTrue(receiver.isAlive(), "The Receiver thread should be running after start()");
        } finally {
            receiver.terminate();
        }
        receiver.join(100);
        assertFalse(receiver.isAlive(), "The Receiver thread should stop after terminate()");
    }

    /**
     * Checks that the Sender correctly sends every kind of broadcast
     * (connection, name change, update, disconnection).
     */
    @Test
    void SenderTest() throws SocketException, IOException, InterruptedException {
        UserList myList = new UserList();
        Receiver receiver = new Receiver(myList);
        Sender msgSender = null;
        try{
            receiver.setDaemon(true);
            receiver.start();
            Thread.sleep(100);
            msgSender = new Sender(senderPort, socketPort, 256);

            // Connection: the user is added, its username is its IP by default
            msgSender.sendBroadcastConnexion();
            Thread.sleep(100);
            assertEquals(1, myList.getIP().size(), "Expected exactly one user after the connection packet");
            for (String IP: myList.getIP()){
                assertEquals(IP, myList.getUsername(IP), "The default username should be the IP address");

            }

            // Name change: the username is modified
            msgSender.sendBroadcastName("here");
            Thread.sleep(100);
            assertEquals(1, myList.getIP().size(), "The name change should not add a new user");
            for (String IP: myList.getIP()){
                assertEquals("here", myList.getUsername(IP),"The username was not changed");
            }

            // Update: the user stays in the list and keeps its username
            msgSender.sendBroadcastUpdate();
            Thread.sleep(100);
            assertEquals(1, myList.getIP().size(), "The update should not add or remove a user");
            for (String IP: myList.getIP()){
                assertEquals("here", myList.getUsername(IP), "The update should not change the username");
            }

            // Disconnection: the user is removed from the list
            msgSender.sendBroadcastDeconnexion();
            Thread.sleep(100);
            assertTrue(myList.getIP().isEmpty(), "The list should be empty after the disconnection packet");
        }finally {
            if (msgSender!= null){
                msgSender.close();
            }
            receiver.terminate();
        }
    }

    /**
     * Checks that SendUpdate periodically refreshes the timestamp of the user.
     */
    @Test
    void SendUpdateTest() throws Exception{
        UserList myList = new UserList();
        Receiver receiver = new Receiver(myList);
        Sender msgSender = null;
        SendUpdate sendUpdate = null;

        try{
            receiver.setDaemon(true);
            receiver.start();
            Thread.sleep(1500);
            msgSender = new Sender(senderPort, socketPort, 256);
            msgSender.sendBroadcastConnexion();
            Thread.sleep(1500);

            // Timestamp before SendUpdate starts
            assertEquals(1, myList.getIP().size(), "Expected exactly one user after the connection packet");
            long time1 = 0;
            for (String IP: myList.getIP()){
                time1 = myList.getTimestamp(IP);
            }
            sendUpdate = new SendUpdate(msgSender);
            sendUpdate.setDaemon(true);
            sendUpdate.start();
            Thread.sleep(1500);
            // Timestamp after at least one update has been sent
            assertEquals(1, myList.getIP().size(), "The user disappeared during the test");
            long time2 = 0;
            for (String IP: myList.getIP()){
                time2 = myList.getTimestamp(IP);
            }
            for (String IP: myList.getIP()){
                assertTrue(time2 > time1, "The timestamp was not refreshed by SendUpdate");
            }
        }finally {
            if (sendUpdate != null) {
                sendUpdate.interrupt();
            }
            if (msgSender!= null){
                msgSender.close();
            }
            receiver.terminate();
        }
    }

    /**
     * Checks that the Disconnection thread removes the users that stopped sending updates.
     */
    @Test
    void DisconnectionTest() throws SocketException, IOException, InterruptedException{
        UserList myList = new UserList();
        Receiver receiver = new Receiver(myList);
        Sender msgSender = null;
        Disconnection disconnection = new Disconnection(myList);
        try{
            receiver.setDaemon(true);
            receiver.start();
            disconnection.start();
            msgSender = new Sender(senderPort, socketPort, 256);
            msgSender.sendBroadcastConnexion();
            Thread.sleep(300);
            assertEquals(1, myList.getIP().size(), "The connection packet was not received");
            Thread.sleep(12000);
            assertTrue(myList.getIP().isEmpty(), "The user is not disconnected");
        }finally {
            disconnection.interrupt();
            if (msgSender != null) {
                msgSender.close();
            }
            receiver.terminate();
        }
    }

    /**
     * Checks the UserList methods: add, remove, username modification and timestamp update.
     */
    @Test
    void UserListTest() throws InterruptedException{
        UserList myList = new UserList();
        long time = System.currentTimeMillis();

        // add
        myList.add("10.10.40.245","toto",time);
        assertEquals(1, myList.getIP().size(), "The user was not added");
        assertTrue(myList.isKnown("10.10.40.245"), "The user should be known after add");

        // remove
        myList.remove("10.10.40.245");
        assertTrue(myList.getIP().isEmpty(), "The list should be empty after remove");

        // Nickname modification
        myList.add("10.10.40.245","Armand",time);
        myList.modifyUsername("10.10.40.245","Thomas");
        assertEquals("Thomas", myList.getUsername("10.10.40.245"), "The username was not modified");

        // Timestamp update
        Thread.sleep(10);
        myList.updateTimestamp("10.10.40.245");
        assertTrue(myList.getTimestamp("10.10.40.245") > time, "The timestamp was not updated");

    }

}
