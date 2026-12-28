package dev.oribuin.fishing.model.augment.impl;

import dev.oribuin.fishing.api.event.impl.catching.FishCatchEvent;
import dev.oribuin.fishing.model.augment.Augment;
import dev.oribuin.fishing.util.FishUtils;
import dev.oribuin.fishing.util.Placeholders;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

/**
 * Increases the base plugin xp earned from catching fish.
 */
@ConfigSerializable
public class AugmentEnlightened extends Augment {

    @Comment("The required formula for the augment to trigger")
    private final String formula = "<xp> * (<level> * 0.2)";

    /**
     * Create a new type of augment with a name and description.
     * <p>
     * Augment names must be unique and should be in snake_case, this will be used to identify the augment in the plugin, once implemented it should not be changed.
     */
    public AugmentEnlightened() {
        super("enlightened", "<gray>Increases the base plugin xp", "<gray>earned from catching fish.");

        this.setMaxLevel(5);
        this.registerListener(FishCatchEvent.class, this::onFishCatch);
    }

    /**
     * The functionality provided by the augment when a player obtains a fish from the initial catch
     * This method is run for each fish caught
     *
     * @param event The context of the fish event
     */
    @Override
    public void onFishCatch(@NotNull FishCatchEvent event) {
        Placeholders plc = Placeholders.of(
                "level", level,
                "xp", event.getBaseCatchExp()
        );
        double xp = FishUtils.evaluate(plc.applyString(this.formula));
        event.setCatchExp((int) (event.getCatchExp() + xp));
    }

}
