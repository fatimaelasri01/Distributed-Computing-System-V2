package slaves.model;

import java.io.File;

import common.model.Slave;
import common.model.TaskFactory;
import common.interfaces.ExecutableTask;
import common.utils.SerializationUtils;

public class SlaveWorker {
    private Slave slave;
    private String masterIp;
    private int masterPort;

    public SlaveWorker(Slave slave, String masterIp, int masterPort) {
        this.slave = slave;
        this.masterIp = masterIp;
        this.masterPort = masterPort;
    }

    public Slave getSlave() {
        return slave;
    }

    public String getMasterIp() {
        return masterIp;
    }

    public int getMasterPort() {
        return masterPort;
    }

    public String getSlaveId() {
        return slave.getSlaveId();
    }

    public String getSlaveIp() {
        return slave.getIpAddress();
    }

    public int getSlavePort() {
        return slave.getPort();
    }

    public boolean isAvailable() {
        return slave.isAvailable();
    }

    public void setAvailable(boolean available) {
        slave.setAvailable(available);
    }

    public Object executeTask(byte[] taskJarBytes, String taskJarClassName, Object data, String option) throws Exception {
        File tempTaskJar = null;
        try {
            tempTaskJar = File.createTempFile("task-", ".jar");
            SerializationUtils.bytesToFile(taskJarBytes, tempTaskJar.getAbsolutePath());

            ExecutableTask executableTask = TaskFactory.createTask(taskJarClassName, tempTaskJar.getAbsolutePath());
            if (executableTask == null) {
                throw new Exception("Failed to create task instance");
            }
            Object result = executableTask.execute(data, option);
            return result;
        } finally {
            if (tempTaskJar != null && tempTaskJar.exists()) {
                tempTaskJar.delete();
            }
        }
    }
}