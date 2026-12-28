package dev.oribuin.fishing.api.modifiers;

import dev.oribuin.fishing.model.fish.Fish;
import dev.oribuin.fishing.model.fisher.Fisher;
import net.kyori.adventure.text.Component;

public class ModifyTargets {

    // region Fisher Modifiers
    public static ModifyTarget<Fisher> FISHER_ = new ModifyTarget<>(
            Fisher.class,
            (i, o, fisher) -> {
                fisher.sendMessage(Component.text("jump off a cliff"));
            });

    // endregion
    // region Fish & Tier Modifiers
    public static ModifyTarget<Fish> CATCH_LUCK = new ModifyTarget<>(
            Fish.class,
            (increase, operation, fish) -> {
                // how do increase chance???
            });
    // endregion

}
