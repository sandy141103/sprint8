package mg.ituprom16.controller;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import mg.ituprom16.annotation.Get;
import mg.ituprom16.utils.Mapping;
import mg.ituprom16.utils.ObjectUtil;

public class PackageUtils {

    public static List<Class<?>> getAllClasses(String packageSource) throws Exception {
        File classpathDirectory = new File(packageSource);
        File[] listeFiles = classpathDirectory.listFiles();
        String namePackage = (packageSource.split("classes/")[1]).replace("/", ".");
        List<Class<?>> toReturn = new ArrayList<>();
        if (classpathDirectory.exists()) {
            for (File file : listeFiles) {
                if (file.isFile() && file.getName().endsWith(".class")) {
                    String className = file.getName().substring(0, file.getName().length() - 6);
                    Class<?> clazz = Class.forName(namePackage + className);
                    toReturn.add(clazz);
                }
            }
        }
        return toReturn;
    }

    public static List<Class<?>> getClassesByAnnotation(String packageSource, Class<? extends Annotation> annotationClass) throws Exception {
        List<Class<?>> toReturn = new ArrayList<>();
        List<Class<?>> allClasses = getAllClasses(packageSource);
        for (Class<?> tempoClass : allClasses) {
            if (tempoClass.isAnnotationPresent(annotationClass)) {
                toReturn.add(tempoClass);
            }
        }
        return toReturn;
    }

    public static void scan_url(Class<?> annotatedClass, HashMap<String, Mapping> map, String key) throws Exception {
        Method[] methods = annotatedClass.getDeclaredMethods();
        for (Method method : methods) {
            if (method.isAnnotationPresent(Get.class)) {
                Get annotation = method.getAnnotation(Get.class);
                if (map.containsKey(annotation.url())) {
                    throw new Exception("TOO MUCH CONTROLLER FOUND");
                }
                if (annotation.url().compareTo(key) == 0) {
                    map.put(annotation.url(), new Mapping(annotatedClass.getName(), method.getName()));
                }
            }
        }
    }

    public static void scan_all_url(List<Class<?>> listClasses, HashMap<String, Mapping> map, String key) throws Exception {
        for (Class<?> clazz : listClasses) {
            scan_url(clazz, map, key);
        }
    }

    public static Method get_method_annotated(Class<?> myClass, String key) {
        Method[] methods = myClass.getDeclaredMethods();
        for (Method method : methods) {
            if (method.isAnnotationPresent(Get.class)) {
                Get annotation = method.getAnnotation(Get.class);
                if (annotation.url().compareTo(key) == 0) {
                    return method;
                }
            }
        }
        return null;
    }

    public static Vector<String> get_params_vector(Map<String, String> map) {
        return new Vector<>(map.keySet());
    }

    public static Object invokeMethodObject(Mapping myMap, String cheminRessource, Map<String, String> parameters) throws Exception {
        Class<?> myClass = Class.forName(myMap.getClassName());
        Method methodToUse = get_method_annotated(myClass, FrontController.get_the_get(cheminRessource));
        Object myObject = myClass.getDeclaredConstructor().newInstance();
        return ObjectUtil.invoke_object(myObject, methodToUse, parameters);
    }
}
