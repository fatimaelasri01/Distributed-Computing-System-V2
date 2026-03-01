package common.model;

import java.io.Serializable;

public class Slave implements Serializable{
    private static final long serialVersionUID = 1L;

    private String slaveId;
    private String ipAddress;
    private int port;
    private boolean isAvailable;

    public Slave(String slaveId, String ipAddress, int port) {
        this.slaveId = slaveId;
        this.ipAddress = ipAddress;
        this.port = port;
        this.isAvailable = true; 
    }

    public String getSlaveId() {
        return slaveId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public int getPort() {
        return port;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    @Override
    public String toString() {
        return "Slave{ slaveId= " + slaveId + ", ipAddress= " + ipAddress + ", port= " + port + ", isAvailable= " + isAvailable + " }";
    }
}
