package com.aizuda.snailjob.client.common.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 反射工具类
 */
public class ReflectionUtils {


    private static final ConcurrentMap<MethodCacheKey, Method> methodCache = new ConcurrentHashMap<>(
        256);

    /**
     * 查找无参数方法
     */
    public static Method findMethod(Class<?> clazz, String name) {
        return findMethod(clazz, name, null);
    }

    /**
     * 查找带参数类型匹配的方法
     *
     * @param clazz      目标类
     * @param name       方法名
     * @param paramTypes 参数类型数组（null表示匹配任意参数）
     * @return 匹配的方法或null
     */
    public static Method findMethod(Class<?> clazz, String name, Class<?>... paramTypes) {
        Objects.requireNonNull(clazz, "Class must not be null");
        Objects.requireNonNull(name, "Method name must not be null");

        // 构建缓存键
        MethodCacheKey cacheKey = new MethodCacheKey(clazz, name, paramTypes);

        // 先查缓存
        Method cached = methodCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 遍历类继承链
        Class<?> searchType = clazz;
        while (searchType != null) {
            Method[] methods = getDeclaredMethods(searchType);

            for (Method method : methods) {
                if (name.equals(method.getName()) &&
                    (paramTypes == null || matchesParameterTypes(method, paramTypes))) {

                    // 放入缓存并返回
                    methodCache.put(cacheKey, method);
                    return method;
                }
            }

            searchType = searchType.getSuperclass();
        }

        return null;
    }

    /**
     * 检查方法参数类型是否匹配
     */
    private static boolean matchesParameterTypes(Method method, Class<?>[] paramTypes) {
        Class<?>[] methodParamTypes = method.getParameterTypes();
        if (methodParamTypes.length != paramTypes.length) {
            return false;
        }
        for (int i = 0; i < paramTypes.length; i++) {
            if (paramTypes[i] != null && !methodParamTypes[i].isAssignableFrom(paramTypes[i])) {
                return false;
            }
        }
        return true;
    }

    /**
     * 获取类声明的所有方法（带简单缓存）
     */
    private static Method[] getDeclaredMethods(Class<?> clazz) {
        try {
            return clazz.getDeclaredMethods();
        } catch (Throwable ex) {
            throw new IllegalStateException("Failed to introspect class: " + clazz.getName(), ex);
        }
    }

    /**
     * 方法缓存键（仿Spring设计）
     */
    private static class MethodCacheKey {

        private final Class<?> clazz;
        private final String name;
        private final Class<?>[] paramTypes;
        private final int hashCode;

        public MethodCacheKey(Class<?> clazz, String name, Class<?>[] paramTypes) {
            this.clazz = clazz;
            this.name = name;
            this.paramTypes = paramTypes;
            this.hashCode = computeHashCode();
        }

        private int computeHashCode() {
            int result = clazz.hashCode();
            result = 31 * result + name.hashCode();
            if (paramTypes != null) {
                for (Class<?> paramType : paramTypes) {
                    result = 31 * result + (paramType != null ? paramType.hashCode() : 0);
                }
            }
            return result;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MethodCacheKey)) {
                return false;
            }

            MethodCacheKey otherKey = (MethodCacheKey) other;
            return (this.clazz == otherKey.clazz &&
                this.name.equals(otherKey.name) &&
                Arrays.equals(this.paramTypes, otherKey.paramTypes));
        }

        @Override
        public int hashCode() {
            return this.hashCode;
        }
    }

    /**
     * 调用Getter方法
     */
    public static Object invokeGetter(Object obj, String propertyName) {
        String getterMethodName = "get" + capitalize(propertyName);
        return invokeMethod(obj, getterMethodName, new Class[]{}, new Object[]{});
    }

    /**
     * 调用Setter方法
     */
    public static void invokeSetter(Object obj, String propertyName, Object value) {
        String setterMethodName = "set" + capitalize(propertyName);
        invokeMethod(obj, setterMethodName, new Class[]{value.getClass()}, new Object[]{value});
    }

    /**
     * 直接读取对象属性值
     */
    public static Object getFieldValue(Object obj, String fieldName) {
        Field field = getAccessibleField(obj, fieldName);
        if (field == null) {
            throw new IllegalArgumentException(
                "Could not find field [" + fieldName + "] on target [" + obj + "]");
        }
        Object result = null;
        try {
            result = field.get(obj);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    /**
     * 直接设置对象属性值
     */
    public static void setFieldValue(Object obj, String fieldName, Object value) {
        Field field = getAccessibleField(obj, fieldName);
        if (field == null) {
            throw new IllegalArgumentException(
                "Could not find field [" + fieldName + "] on target [" + obj + "]");
        }
        try {
            field.set(obj, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取可访问的Field
     */
    public static Field getAccessibleField(Object obj, String fieldName) {
        for (Class<?> superClass = obj.getClass(); superClass != Object.class;
            superClass = superClass.getSuperclass()) {
            try {
                Field field = superClass.getDeclaredField(fieldName);
                makeAccessible(field);
                return field;
            } catch (NoSuchFieldException e) {
                // 继续向上查找
            }
        }
        return null;
    }

    /**
     * 改变private/protected的成员变量为可访问
     */
    public static void makeAccessible(Field field) {
        if (!Modifier.isPublic(field.getModifiers()) ||
            !Modifier.isPublic(field.getDeclaringClass().getModifiers()) ||
            Modifier.isFinal(field.getModifiers())) {
            field.setAccessible(true);
        }
    }

    /**
     * 调用方法
     */
    public static Object invokeMethod(Object obj, String methodName, Class<?>[] parameterTypes,
        Object[] args) {
        Method method = getAccessibleMethod(obj, methodName, parameterTypes);
        if (method == null) {
            throw new IllegalArgumentException(
                "Could not find method [" + methodName + "] on target [" + obj + "]");
        }
        try {
            return method.invoke(obj, args);
        } catch (Exception e) {
            throw convertReflectionExceptionToUnchecked(e);
        }
    }

    /**
     * 获取可访问的方法
     */
    public static Method getAccessibleMethod(Object obj, String methodName,
        Class<?>... parameterTypes) {
        for (Class<?> superClass = obj.getClass(); superClass != Object.class;
            superClass = superClass.getSuperclass()) {
            try {
                Method method = superClass.getDeclaredMethod(methodName, parameterTypes);
                makeAccessible(method);
                return method;
            } catch (NoSuchMethodException e) {
                // 继续向上查找
            }
        }
        return null;
    }

    /**
     * 改变private/protected的方法为可访问
     */
    public static void makeAccessible(Method method) {
        if (!Modifier.isPublic(method.getModifiers()) ||
            !Modifier.isPublic(method.getDeclaringClass().getModifiers())) {
            method.setAccessible(true);
        }
    }

    /**
     * 获取所有字段(包括父类)
     */
    public static List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> superClass = clazz; superClass != Object.class;
            superClass = superClass.getSuperclass()) {
            fields.addAll(Arrays.asList(superClass.getDeclaredFields()));
        }
        return fields;
    }

    /**
     * 获取所有方法(包括父类)
     */
    public static List<Method> getAllMethods(Class<?> clazz) {
        List<Method> methods = new ArrayList<>();
        for (Class<?> superClass = clazz; superClass != Object.class;
            superClass = superClass.getSuperclass()) {
            methods.addAll(Arrays.asList(superClass.getDeclaredMethods()));
        }
        return methods;
    }

    /**
     * 实例化对象
     */
    public static <T> T newInstance(Class<T> clazz) {
        try {
            return clazz.newInstance();
        } catch (Exception e) {
            throw convertReflectionExceptionToUnchecked(e);
        }
    }

    /**
     * 实例化对象(带参数)
     */
    public static <T> T newInstance(Class<T> clazz, Class<?>[] parameterTypes, Object[] args) {
        try {
            Constructor<T> constructor = clazz.getDeclaredConstructor(parameterTypes);
            makeAccessible(constructor);
            return constructor.newInstance(args);
        } catch (Exception e) {
            throw convertReflectionExceptionToUnchecked(e);
        }
    }

    /**
     * 改变private/protected的构造函数为可访问
     */
    public static void makeAccessible(Constructor<?> constructor) {
        if (!Modifier.isPublic(constructor.getModifiers()) ||
            !Modifier.isPublic(constructor.getDeclaringClass().getModifiers())) {
            constructor.setAccessible(true);
        }
    }

    /**
     * 将反射异常转换为未检查异常
     */
    public static RuntimeException convertReflectionExceptionToUnchecked(Exception e) {
        if (e instanceof IllegalAccessException || e instanceof IllegalArgumentException
            || e instanceof NoSuchMethodException) {
            return new IllegalArgumentException(e);
        } else if (e instanceof InvocationTargetException) {
            return new RuntimeException(((InvocationTargetException) e).getTargetException());
        } else if (e instanceof RuntimeException) {
            return (RuntimeException) e;
        }
        return new RuntimeException("Unexpected Checked Exception.", e);
    }

    private static String capitalize(String str) {
        if (str == null || str.length() == 0) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}