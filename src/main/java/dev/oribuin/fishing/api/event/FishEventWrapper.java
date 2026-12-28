package dev.oribuin.fishing.api.event;

import dev.oribuin.fishing.FishingPlugin;
import dev.oribuin.fishing.api.modifiers.CatchModifier;
import dev.oribuin.fishing.api.modifiers.ModifyTarget;
import dev.oribuin.fishing.model.augment.Augment;
import dev.oribuin.fishing.model.totem.Totem;
import dev.oribuin.fishing.storage.util.KeyRegistry;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Create a fish event wrapper which covers all the events and important information regarding a fishing event
 *
 */
public final class FishEventWrapper {

    private final @NotNull Player player;
    private final @Nullable FishHook hook;
    private final @Nullable ItemStack rod;
    private final @Nullable EquipmentSlot handSlot;
    private final @NotNull Map<String, Augment> augments;
    private final @Nullable Totem totem;
    private List<CatchModifier<?>> modifiers;

    /**
     * @param player   The player who caught the fish
     * @param hook     The hook that was bitten by the fish
     * @param rod      The rod used to catch the fish
     * @param augments The augments equipped on the rod
     * @param totem    The nearby totem to the rod
     */
    public FishEventWrapper(
            @NotNull Player player,
            @Nullable FishHook hook,
            @Nullable ItemStack rod,
            @Nullable EquipmentSlot handSlot,
            @NotNull Map<String, Augment> augments,
            @Nullable Totem totem
    ) {
        this.player = player;
        this.hook = hook;
        this.rod = rod;
        this.handSlot = handSlot;
        this.augments = augments;
        this.totem = totem;
        this.modifiers = new ArrayList<>();
    }

    /**
     * Create a fish event wrapper which covers all the events and important information regarding a fishing event
     *
     * @param player The player who caught the fish
     * @param hook   The hook that was bitten by the fish
     * @param rod    The rod used to catch the fish
     */
    public FishEventWrapper(Player player, ItemStack rod, EquipmentSlot slot, FishHook hook) {
        this(
                player,
                hook,
                rod,
                slot,
                FishingPlugin.get().getAugmentManager().getAugments(rod),
                FishingPlugin.get().getTotemManager().getClosestActive(hook.getLocation())
        );
    }

    /**
     * Get all modifiers with a specified target from the wrapper
     *
     * @param target The target to modify
     * @param <T>    The type that is being modified
     *
     * @return The resulting available modifiers if available
     */
    @Unmodifiable
    @SuppressWarnings("unchecked")
    public <T> @NotNull List<CatchModifier<T>> getModifier(@NotNull ModifyTarget<T> target) {
        return this.modifiers.stream()
                .filter(x -> x.getTarget().equals(target))
                .map(catchModifier -> (CatchModifier<T>) catchModifier)
                .toList();
    }

    public <T> T applyModifier(@NotNull ModifyTarget<T> target, T input) {
        
        return this.getModifier(target).forEach(x -> x.apply(input));
    }

    /**
     * Register a new modifier to the event
     *
     * @param catchModifier The modifier to register
     * @param <T>           The type to add
     */
    public <T> void addModifier(@NotNull CatchModifier<T> catchModifier) {
        this.modifiers.add(catchModifier);
    }

    /**
     * Check whether a hook is in rain
     *
     * @return Whether the hook is in rain or rain influenced
     */
    public boolean isHookInRain() {
        boolean isInRain = this.hook.isInRain();
        if (isInRain) return true;

        return this.hook.getPersistentDataContainer().getOrDefault(KeyRegistry.RAIN_INFLUENCED, false);
    }

    /**
     * Set whether the hook should be considered in rain
     *
     * @param hookInRain Whether the hook is in rain
     */
    public void setHookInRain(boolean hookInRain) {
        this.hook.getPersistentDataContainer().set(KeyRegistry.RAIN_INFLUENCED, hookInRain);
    }

    /**
     * Handle the event for a specified fishing event
     *
     * @param event The event to handle
     * @param <T>   The type of event being handled
     */
    public <T extends Event> void handleEvent(T event) {
        if (this.augments != null && !this.augments.isEmpty()) {
            this.augments.values().forEach(x -> x.handleEvent(event));
        }

        if (this.totem != null && this.totem.isActive()) {
            this.totem.handleEvent(event);
        }
    }

    public @NotNull Player getPlayer() {
        return player;
    }

    public @Nullable FishHook getHook() {
        return hook;
    }

    public @Nullable ItemStack getRod() {
        return rod;
    }

    public @Nullable EquipmentSlot getHandSlot() {
        return handSlot;
    }

    public @NotNull Map<String, Augment> getAugments() {
        return augments;
    }

    public @Nullable Totem getTotem() {
        return totem;
    }

    public List<CatchModifier<?>> getModifiers() {
        return modifiers;
    }

    public void setModifiers(List<CatchModifier<?>> modifiers) {
        this.modifiers = modifiers;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (FishEventWrapper) obj;
        return Objects.equals(this.player, that.player) &&
               Objects.equals(this.hook, that.hook) &&
               Objects.equals(this.rod, that.rod) &&
               Objects.equals(this.handSlot, that.handSlot) &&
               Objects.equals(this.augments, that.augments) &&
               Objects.equals(this.totem, that.totem);
    }

    @Override
    public int hashCode() {
        return Objects.hash(player, hook, rod, handSlot, augments, totem);
    }

    @Override
    public String toString() {
        return "FishEventWrapper[" +
               "player=" + player + ", " +
               "hook=" + hook + ", " +
               "rod=" + rod + ", " +
               "handSlot=" + handSlot + ", " +
               "augments=" + augments + ", " +
               "totem=" + totem + ']';
    }

}
