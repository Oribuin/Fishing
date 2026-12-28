package dev.oribuin.fishing.model.augment.impl;

import dev.oribuin.fishing.api.event.impl.catching.FishCatchEvent;
import dev.oribuin.fishing.api.event.impl.catching.InitialFishCatchEvent;
import dev.oribuin.fishing.api.event.impl.catching.PreFishGenerateEvent;
import dev.oribuin.fishing.api.modifiers.CatchModifier;
import dev.oribuin.fishing.api.modifiers.ModifyTargets;
import dev.oribuin.fishing.api.modifiers.Operation;
import dev.oribuin.fishing.model.augment.Augment;
import dev.oribuin.fishing.util.FishUtils;
import dev.oribuin.fishing.util.Placeholders;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;


/**
 * When it is raining, there is a chance to catch multiple fish in a single catch.
 */
@ConfigSerializable
public class AugmentLucky extends Augment {

    @Comment("The required formula for the augment to trigger")
    private final String formula = "<level> * 0.005"; // 0.005% per level
    
    /**
     * Create a new type of augment with a name and description.
     * <p>
     * Augment names must be unique and should be in snake_case, this will be used to identify the augment in the plugin, once implemented it should not be changed.
     */
    public AugmentLucky() {
        super("lucky", "<gray>Increases your chance of catching", "<gray>higher rarity fish");

        this.setMaxLevel(100);
        this.registerListener(PreFishGenerateEvent.class, this::onPreFishGenerate);
    }

    /**
     * The functionality provided when the plugin is generating a fish. Use this to modify catch rates for the fish
     *
     * @param event The event that was called when the fish is being modified
     */
    @Override
    public void onPreFishGenerate(@NotNull PreFishGenerateEvent event) {
        Placeholders plc = Placeholders.of("level", level);
        double increase = FishUtils.evaluate(plc.applyString(this.formula));
        event.addModifier(new CatchModifier<>(ModifyTargets.CATCH_LUCK, increase, Operation.MULTIPLY).source(this));
    }
    
}
