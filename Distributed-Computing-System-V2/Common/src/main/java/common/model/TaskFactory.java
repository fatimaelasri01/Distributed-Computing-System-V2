
package common.model;

import common.interfaces.ExecutableTask;
import common.interfaces.JobCoordinator;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;

public class TaskFactory {

    public static ExecutableTask createTask(String className, String jarPath) {
        URLClassLoader classLoader = null;
        try {
            File jarFile = new File(jarPath);
            URL fileUrl = jarFile.toURI().toURL();
            
            classLoader = new URLClassLoader(new URL[]{fileUrl});
            
            Class<? extends ExecutableTask> taskClass = (Class<? extends ExecutableTask>) classLoader.loadClass(className);
            return taskClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (classLoader != null) {
                try { 
                    classLoader.close(); 
                } catch (Exception e) { 
                    e.printStackTrace(); 
                }
            }
        }
    }

    public static JobCoordinator createJobCoordinator(String className, String jarPath) {
        URLClassLoader classLoader = null;
        try {
            File jarFile = new File(jarPath);
            URL fileUrl = jarFile.toURI().toURL();
            
            classLoader = new URLClassLoader(new URL[]{fileUrl});
            
            Class<? extends JobCoordinator> coordinatorClass = (Class<? extends JobCoordinator>) classLoader.loadClass(className);
            return coordinatorClass.getDeclaredConstructor().newInstance();
        } 
        catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally{
            try { 
                classLoader.close(); 
            } 
            catch (Exception e) { 
                e.printStackTrace(); 
            }
        }
    }
}
