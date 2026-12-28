package dev.oribuin.fishing.api.modifiers;

import dev.oribuin.fishing.model.fish.Fish;
import dev.oribuin.fishing.model.fisher.Fisher;

public class ModifyTargets {

    // region Fisher Modifiers
    public static ModifyTarget<Fisher> FISHER_ = new ModifyTarget<>(Fisher.class, null);

    // endregion
    // region Fish & Tier Modifiers
    public static ModifyTarget<Fish> CATCH_LUCK = new ModifyTarget<>(Fish.class, null);
    // endregion

}
