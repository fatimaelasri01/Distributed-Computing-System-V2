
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
            // CORRECTION IMPORTANTE : Utilisation de toURI().toURL() pour Windows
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
            // CORRECTION IMPORTANTE ICI AUSSI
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



// package common.model;


// import common.interfaces.ExecutableTask;
// import common.interfaces.JobCoordinator;
// import common.utils.SerializationUtils;

// import java.io.File;
// import java.io.IOException;
// import java.net.URL;
// import java.net.URLClassLoader;


// public class TaskFactory {

//     public static ExecutableTask createTask(Task task) {
//         return createTask(task.getTaskClassName(), task.getTaskJarPath());
//     }

//     public static JobCoordinator createJobCoordinator(Task task) {
//         return createJobCoordinator(task.getCoordinatorClassName(), task.getCoordinatorJarPath());
//     }

//     public static ExecutableTask createTask(String className, String jarPath) {
//         URLClassLoader classLoader = null;
//         try {
//             classLoader = new URLClassLoader(new URL[]{new URL("file://" + jarPath)});
//             Class<? extends ExecutableTask> taskClass = (Class<? extends ExecutableTask>) classLoader.loadClass(className);
//             return taskClass.getDeclaredConstructor().newInstance();
//         } catch (Exception e) {
//             e.printStackTrace();
//             return null;
//         } finally {
//             if (classLoader != null) {
//                 try { 
//                     classLoader.close(); 
//                 } catch (Exception e) { 
//                     e.printStackTrace(); 
//                 }
//             }
//         }
//     }

//     public static JobCoordinator createJobCoordinator(String className, String jarPath) {
//         URLClassLoader classLoader = null;
//         try {
//             classLoader = new URLClassLoader(new URL[]{new URL("file://" + jarPath)});
//             Class<? extends JobCoordinator> coordinatorClass = (Class<? extends JobCoordinator>) classLoader.loadClass(className);
//             return coordinatorClass.getDeclaredConstructor().newInstance();
//         } 
//         catch (Exception e) {
//             e.printStackTrace();
//             return null;
//         } finally{
//             try { 
//                 classLoader.close(); 
//             } 
//             catch (Exception e) { 
//                 e.printStackTrace(); 
//             }
//         }
//     }

//     /**
//      * Crée un fichier JAR temporaire à partir de bytes
//      */
//     public static File createTempJar(byte[] jarBytes, String prefix) 
//             throws IOException {
//         File tempJar = File.createTempFile(prefix, ".jar");
//         SerializationUtils.bytesToFile(jarBytes, tempJar.getPath());
//         return tempJar;
//     }

//     /**
//      * Crée un URLClassLoader à partir d'un fichier JAR
//      */
//     public static URLClassLoader createClassLoader(File jarFile) 
//             throws Exception {
//         return new URLClassLoader(
//                 new URL[]{jarFile.toURI().toURL()},
//                 TaskFactory.class.getClassLoader()
//         );
//     }

//     /**
//      * Crée un JobCoordinator à partir d'un ClassLoader existant
//      */
//     public static JobCoordinator createJobCoordinator(
//             String className, URLClassLoader classLoader) throws Exception {

//         Class<?> coordClass = classLoader.loadClass(className);
//         return (JobCoordinator) coordClass.getDeclaredConstructor().newInstance();
//     }

// }