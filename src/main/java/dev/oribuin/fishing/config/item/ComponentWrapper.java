package dev.oribuin.fishing.config.item;

import dev.oribuin.fishing.config.item.component.AttributeItemType;
import dev.oribuin.fishing.config.item.component.DyeItemType;
import dev.oribuin.fishing.config.item.component.EdibleItemType;
import dev.oribuin.fishing.config.item.component.EnchantItemType;
import dev.oribuin.fishing.config.item.component.EquippableItemType;
import dev.oribuin.fishing.config.item.component.GliderItemType;
import dev.oribuin.fishing.config.item.component.GlowingItemType;
import dev.oribuin.fishing.config.item.component.ModelItemType;
import dev.oribuin.fishing.config.item.component.TextureItemType;
import dev.oribuin.fishing.config.item.component.ToolItemType;
import dev.oribuin.fishing.config.item.component.TooltipItemType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
@SuppressWarnings("FieldMayBeFinal")
public class ComponentWrapper {

    @Setting
    private @Nullable AttributeItemType attributes;
    @Setting
    private @Nullable DyeItemType dyes;
    @Setting
    private @Nullable EdibleItemType edible;
    @Setting
    private @Nullable EnchantItemType enchants;
    @Setting
    private @Nullable EquippableItemType equippable;
    @Setting
    private @Nullable GliderItemType glider;
    @Setting
    private @Nullable GlowingItemType glowing;
    @Setting
    private @Nullable ModelItemType model;
    @Setting
    private @Nullable TextureItemType texture;
    @Setting
    private @Nullable ToolItemType tool;
    @Setting
    private @Nullable TooltipItemType tooltip;

    public ComponentWrapper() {
        this.attributes = null;
        this.dyes = null;
        this.edible = null;
        this.enchants = null;
        this.equippable = null;
        this.glider = null;
        this.glowing = null;
        this.model = null;
        this.texture = null;
        this.tool = null;
        this.tooltip = null;
    }

    /**
     * Apply an {@link ConstructComponent} to an ItemStack
     *
     * @param stack The ItemStack to apply to
     */
    public void apply(@NotNull ItemStack stack) {
        if (this.attributes != null) this.attributes.apply(stack);
        if (this.dyes != null) this.dyes.apply(stack);
        if (this.edible != null) this.edible.apply(stack);
        if (this.enchants != null) this.enchants.apply(stack);
        if (this.equippable != null) this.equippable.apply(stack);
        if (this.glider != null) this.glider.apply(stack);
        if (this.glowing != null) this.glowing.apply(stack);
        if (this.model != null) this.model.apply(stack);
        if (this.texture != null) this.texture.apply(stack);
        if (this.tool != null) this.tool.apply(stack);
        if (this.tooltip != null) this.tooltip.apply(stack);
    }

    /**
     * Clear an {@link ConstructComponent} from an ItemStack
     *
     * @param stack The ItemStack to apply to
     */
    public void clear(@NotNull ItemStack stack) {
        if (this.attributes != null) this.attributes.clear(stack);
        if (this.dyes != null) this.dyes.clear(stack);
        if (this.edible != null) this.edible.clear(stack);
        if (this.enchants != null) this.enchants.clear(stack);
        if (this.equippable != null) this.equippable.clear(stack);
        if (this.glider != null) this.glider.clear(stack);
        if (this.glowing != null) this.glowing.clear(stack);
        if (this.model != null) this.model.clear(stack);
        if (this.texture != null) this.texture.clear(stack);
        if (this.tool != null) this.tool.clear(stack);
        if (this.tooltip != null) this.tooltip.clear(stack);
    }

    public @Nullable AttributeItemType getAttributes() {
        return attributes;
    }

    public void setAttributes(@Nullable AttributeItemType attributes) {
        this.attributes = attributes;
    }

    public @Nullable DyeItemType getDyes() {
        return dyes;
    }

    public void setDyes(@Nullable DyeItemType dyes) {
        this.dyes = dyes;
    }

    public @Nullable EdibleItemType getEdible() {
        return edible;
    }

    public void setEdible(@Nullable EdibleItemType edible) {
        this.edible = edible;
    }

    public @Nullable EnchantItemType getEnchants() {
        return enchants;
    }

    public void setEnchants(@Nullable EnchantItemType enchants) {
        this.enchants = enchants;
    }

    public @Nullable EquippableItemType getEquippable() {
        return equippable;
    }

    public void setEquippable(@Nullable EquippableItemType equippable) {
        this.equippable = equippable;
    }

    public @Nullable GliderItemType getGlider() {
        return glider;
    }

    public void setGlider(@Nullable GliderItemType glider) {
        this.glider = glider;
    }

    public @Nullable GlowingItemType getGlowing() {
        return glowing;
    }

    public void setGlowing(@Nullable GlowingItemType glowing) {
        this.glowing = glowing;
    }

    public @Nullable ModelItemType getModel() {
        return model;
    }

    public void setModel(@Nullable ModelItemType model) {
        this.model = model;
    }

    public @Nullable TextureItemType getTexture() {
        return texture;
    }

    public void setTexture(@Nullable TextureItemType texture) {
        this.texture = texture;
    }

    public @Nullable ToolItemType getTool() {
        return tool;
    }

    public void setTool(@Nullable ToolItemType tool) {
        this.tool = tool;
    }

    public @Nullable TooltipItemType getTooltip() {
        return tooltip;
    }

    public void setTooltip(@Nullable TooltipItemType tooltip) {
        this.tooltip = tooltip;
    }
}
