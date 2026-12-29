package dev.oribuin.fishing.api.modifiers;


import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class CatchModifier<T> {

    private final Class<T> target;
    private final double increase;
    private List<Predicate<T>> conditions;
    private Object source;

    public CatchModifier(Class<T> target, double increase) {
        this.target = target;
        this.increase = increase;
        this.conditions = new ArrayList<>();
        this.source = "Unknown";
    }

    public Class<T> getTarget() {
        return target;
    }

    public double getIncrease() {
        return increase;
    }
    
    public List<Predicate<T>> getConditions() {
        return conditions;
    }

    public CatchModifier<T> condition(Predicate<T> condition) {
        this.conditions.add(condition);
        return this;
    }

    public CatchModifier<T> setConditions(List<Predicate<T>> conditions) {
        this.conditions = conditions;
        return this;
    }

    public Object getSource() {
        return source;
    }

    public CatchModifier<T> source(Object source) {
        this.source = source;
        return this;
    }
    
}
