package dev.oribuin.fishing.api.modifiers;

import org.apache.commons.lang3.function.TriConsumer;

import java.util.function.BiFunction;

/**
 * Create a new modify target and established how the target is going to be modified
 *
 * @param targetClass The target class
 * @param action      The action to take
 * @param <T>         The type of target
 */
public record ModifyTarget<T>(Class<T> targetClass, BiFunction<Double, Operation, T> action) {
    
}
