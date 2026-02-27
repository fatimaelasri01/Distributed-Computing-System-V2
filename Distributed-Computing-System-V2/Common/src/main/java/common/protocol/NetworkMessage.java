package common.protocol;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class NetworkMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum MessageType {
        TASK, RESULT, REGISTER, ERROR, PARTIAL_RESULT
    }
    
    private MessageType type;
    private String fileName;
    private byte[] fileContent;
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
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public byte[] getFileContent() { return fileContent; }
    public void setFileContent(byte[] fileContent) { this.fileContent = fileContent; }
    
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
        return "NetworkMessage{type=" + type + ", fileName='" + fileName + "'}";
    }
}