package com.eventify.ai;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

final class TypeSignatures {

    private static final Pattern IMPORT = Pattern.compile("^import (com\\.eventify\\.[\\w.]+);", Pattern.MULTILINE);
    private static final Pattern TYPE_NAME = Pattern.compile("\\b([A-Z][A-Za-z0-9]+)\\b");
    private static final Pattern PACKAGE_PREFIX = Pattern.compile("\\b(?:[a-z][a-z0-9_]*\\.)+(?=[A-Z])");

    private TypeSignatures() {
    }

    static String describe(Class<?> target, String source, String snippet) {
        Set<Class<?>> types = new LinkedHashSet<>();
        types.add(target);
        for (Constructor<?> constructor : target.getDeclaredConstructors()) {
            for (Class<?> type : constructor.getParameterTypes()) {
                if (type.getName().startsWith("com.eventify.")) {
                    types.add(type);
                }
            }
        }
        Matcher imports = IMPORT.matcher(source);
        while (imports.find()) {
            String name = imports.group(1);
            if (Pattern.compile("\\b" + Pattern.quote(name.substring(name.lastIndexOf('.') + 1)) + "\\b").matcher(snippet).find()) {
                load(name).ifPresent(types::add);
            }
        }
        Matcher names = TYPE_NAME.matcher(snippet);
        while (names.find()) {
            load(target.getPackageName() + "." + names.group(1)).ifPresent(types::add);
        }
        for (int depth = 0; depth < 2; depth++) {
            for (Class<?> type : List.copyOf(types)) {
                for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                    if (Modifier.isPublic(constructor.getModifiers()) && type != target) {
                        for (Class<?> parameter : constructor.getParameterTypes()) {
                            if (parameter.getName().startsWith("com.eventify.")) {
                                types.add(parameter);
                            }
                        }
                    }
                }
            }
        }
        return types.stream().map(type -> describeType(type, snippet)).collect(Collectors.joining("\n"));
    }

    private static String describeType(Class<?> type, String snippet) {
        StringBuilder text = new StringBuilder();
        text.append(kind(type)).append(' ').append(type.getName());
        if (type.isInterface() && type.getGenericInterfaces().length > 0) {
            text.append(" extends ").append(Arrays.stream(type.getGenericInterfaces())
                    .map(parent -> simple(parent.getTypeName())).collect(Collectors.joining(", ")));
        }
        text.append('\n');
        if (type.isEnum()) {
            text.append("  değerler: ").append(Arrays.stream(type.getEnumConstants())
                    .map(Object::toString).collect(Collectors.joining(", "))).append('\n');
        }
        if (type.isRecord()) {
            text.append("  bileşenler: ").append(Arrays.stream(type.getRecordComponents())
                    .map(component -> simple(component.getGenericType().getTypeName()) + " " + component.getName())
                    .collect(Collectors.joining(", "))).append('\n');
        }
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (Modifier.isPublic(constructor.getModifiers()) && !constructor.isSynthetic() && !type.isRecord()) {
                text.append("  new ").append(type.getSimpleName()).append('(').append(parameters(constructor.getParameters())).append(")\n");
            }
        }
        Method[] methods = Arrays.stream(type.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()) && !method.isSynthetic() && !method.isBridge())
                .filter(method -> !type.isRecord() || !isComponent(type, method))
                .filter(method -> !type.isEnum() || !Set.of("values", "valueOf").contains(method.getName()))
                .sorted((first, second) -> first.getName().compareTo(second.getName()))
                .toArray(Method[]::new);
        for (Method method : methods) {
            if (!snippet.contains(method.getName() + "(") && !snippet.contains("::" + method.getName())) {
                continue;
            }
            text.append("  ").append(Modifier.isStatic(method.getModifiers()) ? "static " : "")
                    .append(simple(method.getGenericReturnType().getTypeName())).append(' ')
                    .append(method.getName()).append('(').append(parameters(method.getParameters())).append(")\n");
        }
        return text.toString();
    }

    private static boolean isComponent(Class<?> type, Method method) {
        return Arrays.stream(type.getRecordComponents()).map(RecordComponent::getName).anyMatch(method.getName()::equals)
                || Set.of("equals", "hashCode", "toString").contains(method.getName());
    }

    private static String kind(Class<?> type) {
        if (type.isEnum()) {
            return "enum";
        }
        if (type.isRecord()) {
            return "record";
        }
        if (type.isInterface()) {
            return "interface";
        }
        return "class";
    }

    private static String parameters(Parameter[] parameters) {
        return Arrays.stream(parameters)
                .map(parameter -> simple(parameter.getParameterizedType().getTypeName()) + " " + parameter.getName())
                .collect(Collectors.joining(", "));
    }

    private static String simple(String typeName) {
        return PACKAGE_PREFIX.matcher(typeName).replaceAll("").replace('$', '.');
    }

    private static Optional<Class<?>> load(String name) {
        try {
            return Optional.of(Class.forName(name, false, TypeSignatures.class.getClassLoader()));
        } catch (ClassNotFoundException | LinkageError e) {
            return Optional.empty();
        }
    }
}
