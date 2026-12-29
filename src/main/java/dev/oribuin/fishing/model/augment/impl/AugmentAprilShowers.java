package dev.oribuin.fishing.model.augment.impl;

import dev.oribuin.fishing.api.event.impl.catching.FishCatchEvent;
import dev.oribuin.fishing.model.augment.Augment;
import dev.oribuin.fishing.util.FishUtils;
import dev.oribuin.fishing.util.Placeholders;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

/**
 * Increases the entropy earned from catching fish while it is raining
 */
@ConfigSerializable
public class AugmentAprilShowers extends Augment {

    @Comment("The required formula for the augment to trigger")
    private String formula = "(<entropy> + <level>) * 0.10";

    @Comment("Should the buff apply to false rain or strictly only work in rain")
    private boolean allowFalseRain = true;

    /**
     * Create a new type of augment with a name and description.
     * <p>
     * Augment names must be unique and should be in snake_case, this will be used to identify the augment in the plugin, once implemented it should not be changed.
     */
    public AugmentAprilShowers() {
        super("april_showers", "<gray>Increases the entropy earned", "<gray>from catching fish in the rain");

        this.setMaxLevel(5);
        this.registerListener(FishCatchEvent.class, this::onFishCatch);
    }

    /**
     * The functionality provided when a player has finished catching a fish, Use this to modify the rewards given to the player once caught
     * <p>
     * Use {@link FishCatchEvent#setCatchEntropy(int)} to change the entropy received
     * Use {@link FishCatchEvent#setNaturalExp(float)} to change the minecraft experience received
     * Use {@link FishCatchEvent#setCatchExp(int)} to change the fishing experience received
     *
     * @param event The event that was called when the fish was caught
     */
    @Override
    public void onFishCatch(@NotNull FishCatchEvent event) {
        if (event.getHook() == null) return;
        
        // Do not run the augment if it's not raining
        boolean shouldApply = this.allowFalseRain ? event.getWrapper().isHookInRain() : event.getHook().isInRain();
        if (!shouldApply) return;
        
        Placeholders plc = Placeholders.of("level", level, "entropy", event.getBaseCatchEntropy());
        double entropy = FishUtils.evaluate(plc.applyString(this.formula));
        event.setCatchEntropy((int) (event.getCatchEntropy() + entropy));
    }

}
