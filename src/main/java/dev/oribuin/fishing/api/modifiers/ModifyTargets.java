package dev.oribuin.fishing.api.modifiers;

import dev.oribuin.fishing.model.fish.Fish;
import dev.oribuin.fishing.model.fish.Tier;
import dev.oribuin.fishing.model.fisher.Fisher;

public class ModifyTargets {

    // region Fisher Modifiers
    public static ModifyTarget<Fisher> FISHER_ = new ModifyTarget<>(Fisher.class, null);

    // endregion
    // region Fish & Tier Modifiers
    public static ModifyTarget<Tier> CATCH_LUCK = new ModifyTarget<>(Tier.class, null);
    // endregion

}
