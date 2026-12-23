package org.mod.nova_core.nlib.util;

// Функция трёх аргументов / Three-argument function
@FunctionalInterface
public interface TriFunction<A, B, C, R> {
    R apply(A a, B b, C c);
}