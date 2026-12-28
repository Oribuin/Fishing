package dev.oribuin.fishing.api.modifiers;

/**
 * Enumerable operation to be applied.
 */
public enum Operation {

    /**
     * Adds (or subtracts) the specified amount to the base value.
     */
    ADD_NUMBER,
    /**
     * Multiply amount by this value, after adding 1 to it.
     */
    MULTIPLY;
}