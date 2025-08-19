package mg.ituprom16.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import mg.ituprom16.annotation.FieldAnnotation;
import mg.ituprom16.annotation.Match;

public class ObjectUtil {

    public static Object parseStringToObject(String stringValue, Class<?> targetClass) throws Exception {
        try {
            if (targetClass == Integer.class || targetClass == Integer.TYPE) {
                return Integer.parseInt(stringValue);
            } else if (targetClass == Double.class || targetClass == Double.TYPE) {
                return Double.parseDouble(stringValue);
            } else if (targetClass == Boolean.class || targetClass == Boolean.TYPE) {
                return Boolean.parseBoolean(stringValue);
            } else if (targetClass == Date.class) {
                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                return dateFormat.parse(stringValue);
            }
        } catch (Exception e) {
            throw new Exception("Error parsing: " + stringValue, e);
        }
        return null;
    }

    public static boolean is_partial_attributes(String key) {
        String[] toCheck = key.split("\\.");
        return toCheck.length > 1;
    }

    public static HashMap<String, List<KeyValue>> prepareFields(Map<String, String> parameters) {
        HashMap<String, List<KeyValue>> toReturn = new HashMap<>();
        for (Map.Entry<String, String> entry : parameters.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            String[] input = key.split("\\.");
            if (input.length > 1) {
                String nameObject = input[0].trim();
                String nameField = input[1].trim();
                toReturn.computeIfAbsent(nameObject, k -> new ArrayList<>())
                        .add(new KeyValue(nameField, value));
            }
        }
        return toReturn;
    }

    public static String getKeyValue(List<KeyValue> list, String key) {
        for (KeyValue keyValue : list) {
            if (keyValue.getKey().equals(key)) {
                return keyValue.getValue();
            }
        }
        return null;
    }

    public static Object invoke_for_object(Object o, List<KeyValue> list_KeyValues) throws Exception {
        Field[] fields = o.getClass().getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            if (field.isAnnotationPresent(FieldAnnotation.class)) {
                FieldAnnotation fieldAnnotation = field.getAnnotation(FieldAnnotation.class);
                String string_value = getKeyValue(list_KeyValues, fieldAnnotation.field());
                Object value = null;
                if (string_value != null) {
                    value = parseStringToObject(string_value, field.getType());
                }
                field.set(o, value);
            } else {
                String string_value = getKeyValue(list_KeyValues, field.getName());
                Object value = null;
                if (string_value != null) {
                    value = parseStringToObject(string_value, field.getType());
                }
                field.set(o, value);
            }
            field.setAccessible(false);
        }
        return o;
    }

    public static boolean classic_object(Class<?> clazz) {
        return clazz == String.class || clazz == Integer.class || clazz == Double.class
                || clazz == Boolean.class || clazz == Date.class;
    }

    public static Object invoke_object(Object caller, Method method, Map<String, String> parameters) throws Exception {
        HashMap<String, List<KeyValue>> prepareField = prepareFields(parameters);
        List<Object> methodAttributes = new ArrayList<>();
        Class<?>[] parameterTypes = method.getParameterTypes();
        Parameter[] methodParams = method.getParameters();
        // for (Parameter methodParam : methodParams) {
        //     if (classic_object(methodParam.getType())) {
        //         String paramName = methodParam.isAnnotationPresent(Match.class) ?
        //                 methodParam.getAnnotation(Match.class).param() : methodParam.getName();
        //         methodAttributes.add(parseStringToObject(parameters.getOrDefault(paramName, null), methodParam.getType()));
        //     } else {
        //         List<KeyValue> keyValueList = prepareField.getOrDefault(methodParam.getName(), null);
        //         @SuppressWarnings("deprecation")
        //        Object toInvoke = parameterTypes[methodParam.getPosition()].newInstance();

        //         Object o = invoke_for_object(toInvoke, keyValueList);
        //         methodAttributes.add(o);
        //     }
        // }
        for (int i = 0; i < methodParams.length; i++) {
            Parameter methodParam = methodParams[i];
            if (classic_object(methodParam.getType())) {
                      String paramName = methodParam.isAnnotationPresent(Match.class) ?
                               methodParam.getAnnotation(Match.class).param() : methodParam.getName();
                        methodAttributes.add(parseStringToObject(parameters.getOrDefault(paramName, null), methodParam.getType()));
                }  else {
            List<KeyValue> keyValueList = prepareField.getOrDefault(methodParam.getName(), null);
            @SuppressWarnings("deprecation")
            Object toInvoke = parameterTypes[i].newInstance();

            Object o = invoke_for_object(toInvoke, keyValueList);
             methodAttributes.add(o);
                }
       
      }
      return method.invoke(caller, methodAttributes.toArray());
    }   

}
