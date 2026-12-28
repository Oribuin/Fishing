package dev.oribuin.fishing.api.modifiers;


import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class CatchModifier<T> {

    private final ModifyTarget<T> target;

    private final double increase;
    private final Operation operation;
    private List<Predicate<T>> conditions;
    private Object source;

    public CatchModifier(ModifyTarget<T> target, double increase, Operation operation) {
        this.target = target;
        this.increase = increase;
        this.operation = operation;
        this.conditions = new ArrayList<>();
        this.source = "Unknown";
    }

    public CatchModifier<T> condition(Predicate<T> condition) {
        this.conditions.add(condition);
        return this;
    }

    public CatchModifier<T> source(Object source) {
        this.source = source;
        return this;
    }

    public ModifyTarget<T> getTarget() {
        return target;
    }

    public double getIncrease() {
        return increase;
    }

    public Operation getOperation() {
        return operation;
    }

    public List<Predicate<T>> getConditions() {
        return conditions;
    }

    public CatchModifier<T> setConditions(List<Predicate<T>> conditions) {
        this.conditions = conditions;
        return this;
    }

    @Override
    public String toString() {
        return "CatchModifier{" +
               "target=" + target +
               ", increase=" + increase +
               ", operation=" + operation +
               ", conditions=" + conditions +
               ", source=" + source +
               '}';
    }
}
