package dev.oribuin.fishing.model.augment.impl;

import dev.oribuin.fishing.api.event.impl.catching.FishCatchEvent;
import dev.oribuin.fishing.api.event.impl.catching.PreFishGenerateEvent;
import dev.oribuin.fishing.config.TextMessage;
import dev.oribuin.fishing.model.augment.Augment;
import dev.oribuin.fishing.util.FishUtils;
import dev.oribuin.fishing.util.Placeholders;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import static dev.oribuin.fishing.config.impl.PluginMessages.PREFIX;


/**
 * Chance for you to gain
 */
@ConfigSerializable
public class AugmentFourLeafClover extends Augment {

    @Comment("The required formula for the augment to trigger")
    private String chanceFormula = "<level> * 0.1675"; // 0.01675% per level (0.067% at level 4)

    @Comment("The formula for the entropy buff to apply")
    private String increaseFormula = "<entropy> * 4";

    @Comment("The message sent when a player has gained additional entropy")
    private TextMessage additional = new TextMessage(PREFIX + "Your Four-Leafed Clover has granted you x4 Entropy (<#93bc80>+<gain><white>)");
    /**
     * Create a new type of augment with a name and description.
     * <p>
     * Augment names must be unique and should be in snake_case, this will be used to identify the augment in the plugin, once implemented it should not be changed.
     */
    public AugmentFourLeafClover() {
        super("four_leafed_clover", "<gray>Grants you a small chance to gain", "<gray>x4 Entropy from a fish");

        this.setMaxLevel(4);
        this.registerListener(PreFishGenerateEvent.class, this::onPreFishGenerate);
    }

    /**
     * The functionality provided when a player has caught a fish and is given the fish, entropy and other rewards.
     * <p>
     * This event can fire multiple times per fish the player caught
     *
     * @param event The event that was called when the fish was caught
     */
    @Override
    public void onFishCatch(@NotNull FishCatchEvent event) {
        Placeholders plc = Placeholders.of("level", level, "entropy", event.getBaseCatchEntropy());
        double chance = FishUtils.evaluate(plc.applyString(this.chanceFormula));
        if (this.random.nextDouble(100) <= chance) return;

        int increase = (int) FishUtils.evaluate(plc.applyString(this.increaseFormula));
        event.setCatchEntropy(event.getCatchEntropy() + increase);
        this.additional.send(event.getPlayer(), "gain", increase);
    }
    
}
