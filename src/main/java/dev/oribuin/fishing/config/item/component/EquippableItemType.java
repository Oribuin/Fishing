package dev.oribuin.fishing.config.item.component;

import dev.oribuin.fishing.config.item.ConstructComponent;
import io.papermc.paper.datacomponent.item.Equippable;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import static io.papermc.paper.datacomponent.DataComponentTypes.EQUIPPABLE;

@ConfigSerializable
@SuppressWarnings({ "FieldMayBeFinal" })
public class EquippableItemType implements ConstructComponent<Equippable> {

    private @Nullable EquipmentSlot slot; // The slot the item can be equipped in
    private @Nullable Boolean swappable; // Whether the item can be swapped with another item in the same slot
    private @Nullable Boolean damageable; // Whether the item can take damage
    private @Nullable Boolean dispensable; // Whether the item can be dispensed

    /**
     * Create a new equippable stack with default properties for the item
     */
    public EquippableItemType() {
        this.slot = null;
        this.swappable = null;
        this.damageable = null;
        this.dispensable = null;
    }

    /**
     * Create a new equippable stack with the specified properties for the item
     *
     * @param slot        The slot the item can be equipped in
     * @param swappable   Whether the item can be swapped with another item in the same slot
     * @param damageable  Whether the item can take damage
     * @param dispensable Whether the item can be dispensed
     */
    public EquippableItemType(@Nullable EquipmentSlot slot, boolean swappable, boolean damageable, boolean dispensable) {
        this.slot = slot;
        this.swappable = swappable;
        this.damageable = damageable;
        this.dispensable = dispensable;
    }

    /**
     * Create a new equippable stack from an equippable component
     *
     * @param component The equippable component
     *
     * @return The equippable stack
     */
    @Nullable
    public static EquippableItemType fromComponent(Equippable component) {
        if (component == null) return null;

        return new EquippableItemType(
                component.slot(),
                component.swappable(),
                component.damageOnHurt(),
                component.dispensable()
        );
    }


    /**
     * Create a new item component type from the plugin
     *
     * @return item component type
     */
    @Override
    @Nullable
    public Equippable establish() {
        if (this.slot == null) return null;
        
        Equippable.Builder builder = Equippable.equippable(this.slot);
        if (this.swappable != null) builder.swappable(this.swappable);
        if (this.damageable != null) builder.damageOnHurt(this.damageable);
        if (this.dispensable != null) builder.dispensable(this.dispensable);

        // TODO: Asset ID & Camera
        return builder.build();
    }
    /**
     * Apply an {@link ConstructComponent} to an ItemStack
     *
     * @param stack The ItemStack to apply to
     */
    @Override
    public void apply(@NotNull ItemStack stack) {
        Equippable established = this.establish();
        if (established == null) return;

        stack.setData(EQUIPPABLE, established);
    }

    /**
     * Clear an {@link ConstructComponent} from an ItemStack
     *
     * @param stack The ItemStack to apply to
     */
    @Override
    public void clear(@NotNull ItemStack stack) {
        stack.unsetData(EQUIPPABLE);
    }

}
