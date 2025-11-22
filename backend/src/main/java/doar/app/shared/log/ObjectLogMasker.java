package doar.app.shared.log;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.stream.Collectors;

public class ObjectLogMasker {

    private static final String MASK = "***";

    public static String mask(Object object) {
        if (object == null) {
            return "null";
        }

        if (isSimpleType(object.getClass())) {
            return object.toString();
        }

        Field[] fields = object.getClass().getDeclaredFields();
        String fieldsAsString = Arrays.stream(fields)
                .map(field -> {
                    field.setAccessible(true); // Permite acesso a campos privados
                    String fieldName = field.getName();
                    Object fieldValue;
                    try {
                        if (field.isAnnotationPresent(Masked.class)) {
                            fieldValue = MASK;
                        } else {
                            fieldValue = field.get(object);
                        }
                    } catch (IllegalAccessException e) {
                        fieldValue = "[acesso negado]";
                    }
                    return fieldName + "=" + (fieldValue != null ? fieldValue.toString() : "null");
                })
                .collect(Collectors.joining(", "));

        return object.getClass().getSimpleName() + "[" + fieldsAsString + "]";
    }

    private static boolean isSimpleType(Class<?> clazz) {
        return clazz.isPrimitive() ||
                clazz.equals(String.class) ||
                clazz.equals(Integer.class) ||
                clazz.equals(Long.class) ||
                clazz.equals(Double.class) ||
                clazz.equals(Float.class) ||
                clazz.equals(Boolean.class) ||
                clazz.equals(Character.class);
    }
}