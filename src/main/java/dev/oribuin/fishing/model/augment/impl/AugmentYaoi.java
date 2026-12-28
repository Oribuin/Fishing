package dev.oribuin.fishing.model.augment.impl;

import dev.oribuin.fishing.api.event.impl.catching.FishGenerateEvent;
import dev.oribuin.fishing.api.event.impl.catching.PreFishGenerateEvent;
import dev.oribuin.fishing.api.modifiers.CatchModifier;
import dev.oribuin.fishing.api.modifiers.ModifyTarget;
import dev.oribuin.fishing.api.modifiers.ModifyTargets;
import dev.oribuin.fishing.api.modifiers.Operation;
import dev.oribuin.fishing.model.augment.Augment;
import dev.oribuin.fishing.model.condition.impl.BiomeCondition;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public class AugmentYaoi extends Augment {
    
    public AugmentYaoi() {
        super("yaoi", "<gray>yummers yaoi");

        this.setMaxLevel(67);
    }


    /**
     * The functionality provided when the plugin is generating a fish. Use this to modify catch rates for the fish
     *
     * @param event The event that was called when the fish is being modified
     */
    @Override
    public void onPreFishGenerate(@NotNull PreFishGenerateEvent event) {
        // maybe swap for "luck" based system... double catch_chance = catch_chance + (catch_luck * 2.0)
        // but i would like for modifiers to be stacked on multiplicatively or diminishingly
        // multiplicatively = x2 + x0.5 = x2.5 
        // diminishingly = x2 + x0.5 = x2.25 (or x2 + x1 + x0.5 = x2.75)
        // how combine all modifier values together and apply them who knows...
        new CatchModifier<>(ModifyTargets.CATCH_LUCK, 2.0, Operation.MULTIPLY) // x2.0
                .condition(fish -> fish.getName().equalsIgnoreCase("bronze")) // doesnt need to be added
                .condition(_ -> this.level >= 10) // another random condition
                .source(this); // augments
    }

    public <T> CatchModifier<T> modify(ModifyTarget<T> modifyTarget, double value, Operation operation) {
        return new CatchModifier<>(modifyTarget, value, operation);
    }

}
