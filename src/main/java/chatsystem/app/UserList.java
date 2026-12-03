package chatsystem.app;

import java.util.HashSet;
import java.util.Hashtable;
import java.util.Map;
import java.util.Set;
/**
 * Manages the list of users currently connected to the network.
 * Each user is identified by their IP address and associated
 * with their username and last activity timestamp.
 */
public class UserList {

    /**
     * Stores user using their IP adress as the key.
     * Each value contains the user's username and his last activity timestamp.
     */
    private Map<String,CustomTuple<String,Long>> userlist;
    /**
     * Creates an empty user list.
     */
    public UserList(){
        this.userlist = new Hashtable<>();
    }

    /**
     * Adds a new user to the list
     *
     * @param ip        User's ip
     * @param username  user's username
     * @param time      user's last activity timestamp
     */
    public void add(String ip,String username,long time){
        CustomTuple<String,Long> tuple = new CustomTuple<>(username,time);
        this.userlist.put(ip,tuple);
    }
    
    /**
     * Removes a user from the list using their IP adress.
     *
     * @param ip        User's ip
     */
    public void remove(String ip){
        this.userlist.remove(ip);
    }

    /**
     * Checks if the username is already used by another user.
     *
     * @param username  the username we are searching for
     * @return          true if the username is already present, false otherwise
     */
    public boolean isPresent(String username){
        for (CustomTuple tuple: this.userlist.values()){
            if (tuple.getFirst().equals(username)){
                return true;
            }
        }
        return false;
    }

    /**
     * Modify the username associated with a given IP address
     *
     * @param ip        User's IP address
     * @param username  The new username
     */
    public void modifyUsername(String ip,String username){
        this.userlist.get(ip).setFirst(username);
    }


    /**
     * Updates the last activity timestamp of a user
     *
     * @param ip User's IP address
     */
    public void updateTimestamp(String ip) {
        this.userlist.get(ip).setSecond(System.currentTimeMillis());
    }

    /**
     * Return the username associated with the given IP address
     *
     * @param ip    the IP address of the user
     * @return      the user's username
     */
    public String getUsername(String ip){
        return  this.userlist.get(ip).getFirst();
    }

    /**
     * Returns the IP addresses of all users in the user's list
     *
     * @return  A set containing all user IP addresses
     */
    public Set<String> getIP(){
        return new HashSet<>(this.userlist.keySet());
    }
    
    /**
     * Returns the last activity timestamp of a user
     *
     * @param ip    the user's IP addresse
     * @return      the last activity timestamp
     */
    public long getTimestamp(String ip){
        return  this.userlist.get(ip).getSecond();
    }

    /**
     * checks wether a user is known by their IP address
     *
     * @param ip    The IP address we are searching for
     * @return      true if the IP address exists in the list, false otherwise
     */
    public boolean isKnown(String ip){
        return this.userlist.containsKey(ip);
    }
}

