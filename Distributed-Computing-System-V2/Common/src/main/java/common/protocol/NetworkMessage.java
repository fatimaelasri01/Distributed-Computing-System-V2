package common.protocol;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class NetworkMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum MessageType {
        TASK, RESULT, REGISTER, ERROR, PARTIAL_RESULT, REGISTER_SUCCESS, PING
    }
    
    private MessageType type;
    
    private String coordinatorJarClassName;
    private String coordinatorJarFileName;
    private byte[] coordinatorJarBytes;

    private String taskJarClassName;
    private String taskJarFileName;
    private byte[] taskJarBytes;

    private Object payload;
    private Map<String, String> params;
    
    public NetworkMessage() {
        this.params = new HashMap<>();
    }
    
    public NetworkMessage(MessageType type) {
        this();
        this.type = type;
    }
    
    public MessageType getType() { return type; }
    public void setType(MessageType type) { this.type = type; }
    
    public String getCoordinatorJarClassName() { return coordinatorJarClassName; }
    public void setCoordinatorJarClassName(String coordinatorJarClassName) { this.coordinatorJarClassName = coordinatorJarClassName; }

    public String getCoordinatorJarFileName() { return coordinatorJarFileName; }
    public void setCoordinatorJarFileName(String coordinatorJarFileName) { this.coordinatorJarFileName = coordinatorJarFileName; }
    
    public String getTaskJarClassName() { return taskJarClassName; }
    public void setTaskJarClassName(String taskJarClassName) { this.taskJarClassName = taskJarClassName; }

    public String getTaskJarFileName() { return taskJarFileName; }
    public void setTaskJarFileName(String taskJarFileName) { this.taskJarFileName = taskJarFileName; }

    public byte[] getCoordinatorJarBytes() { return coordinatorJarBytes; }
    public void setCoordinatorJarBytes(byte[] coordinatorJarBytes) { this.coordinatorJarBytes = coordinatorJarBytes; }

    public byte[] getTaskJarBytes() { return taskJarBytes; }
    public void setTaskJarBytes(byte[] taskJarBytes) { this.taskJarBytes = taskJarBytes; }

    public Object getPayload() { return payload; }
    public void setPayload(Object payload) { this.payload = payload; }
    
    public Map<String, String> getParams() { return params; }
    public void setParams(Map<String, String> params) { this.params = params; }
    
    public void addParam(String key, String value) {
        this.params.put(key, value);
    }
    
    public String getParam(String key) {
        return this.params.get(key);
    }
    
    @Override
    public String toString() {
        return "NetworkMessage{type=" + type + ", coordinatorJarFileName='" + getCoordinatorJarFileName() + "', taskJarFileName='" + getTaskJarFileName() + "'}";
    }
}