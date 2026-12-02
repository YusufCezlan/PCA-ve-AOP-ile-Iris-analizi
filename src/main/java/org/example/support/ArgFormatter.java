package org.example.support;

import org.aspectj.lang.JoinPoint;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/** Log mesajlarında argüman ve dönüş değerlerini kısa, okunabilir biçimde gösterir. */
public final class ArgFormatter {

    private static final int MAX_LENGTH = 80;

    private ArgFormatter() {
    }

    /** "SinifAdi.metodAdi" biçiminde kısa imza. */
    public static String shortSignature(JoinPoint jp) {
        return jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName();
    }

    public static String args(Object[] args) {
        return Arrays.stream(args).map(ArgFormatter::value).collect(Collectors.joining(", "));
    }

    public static String value(Object o) {
        String text = switch (o) {
            case null -> "null";
            case double[][] m -> "double[" + m.length + "][" + (m.length == 0 ? 0 : m[0].length) + "]";
            case double[] a -> "double[" + a.length + "]";
            case Collection<?> c -> c.getClass().getSimpleName() + "(size=" + c.size() + ")";
            case Map<?, ?> m -> "Map(size=" + m.size() + ")";
            case String s -> "\"" + s + "\"";
            default -> o.toString();
        };
        return text.length() > MAX_LENGTH ? text.substring(0, MAX_LENGTH) + "..." : text;
    }
}
