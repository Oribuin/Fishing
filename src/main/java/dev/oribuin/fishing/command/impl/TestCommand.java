package dev.oribuin.fishing.command.impl;

import dev.oribuin.fishing.FishingPlugin;
import dev.oribuin.fishing.command.FishCommand;
import dev.oribuin.fishing.config.impl.PluginMessages;
import dev.oribuin.fishing.scheduler.PluginScheduler;
import net.minecraft.core.SectionPos;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.entity.GlowSquid;
import org.bukkit.entity.Player;
import org.bukkit.entity.Squid;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

public class TestCommand implements FishCommand {

    private final FishingPlugin plugin;

    /**
     * Create a new command instance with the provided plugin instance.
     *
     * @param plugin The plugin instance.
     */
    public TestCommand(FishingPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Open the main fishing menu for the player
     *
     * @param sender The sender running the command
     */
    @Command("fishing|fish test kraken <scale>")
    @Permission("fishing.testadmin")
    @CommandDescription("Tests something for the plugin")
    public void executeMainMenu(@NotNull Player sender, double scale) {
        sender.getScheduler().run(this.plugin, task -> {
            Block target = sender.getTargetBlockExact(10);
            if (target == null || target.getType().isAir()) {
                sender.sendMessage("You need to look at a block");
                return;
            }

            Location blockPos = target.getLocation().toCenterLocation();
            Location position = new Location(blockPos.getWorld(), blockPos.x(), blockPos.y() + scale / 2, blockPos.z());

            sender.sendMessage("omg a kraken...");
            PluginScheduler.get().runTaskAtLocation(position, () -> {
                Squid squid = position.getWorld().spawn(position, GlowSquid.class, glowSquid -> {
                    glowSquid.setAdult();
                    glowSquid.setGravity(false);
                    glowSquid.setGlowing(true);
                    glowSquid.setMaximumAir(Integer.MAX_VALUE);
                    glowSquid.setPersistent(false);
                    glowSquid.setAI(false);

                    AttributeInstance scaleAttribute = glowSquid.getAttribute(Attribute.SCALE);
                    if (scaleAttribute == null) return;
                    scaleAttribute.setBaseValue(scale);
                });

                Duration delay = Duration.ofSeconds(20);
                squid.getScheduler().runDelayed(plugin, _ -> squid.remove(), null, delay.toSeconds() * 20);
            });
        }, null);
    }

}
