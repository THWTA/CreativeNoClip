package com.example.creativenoclip;

import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CreativeNoClipPlugin extends JavaPlugin implements Listener {
    private final Map<UUID, GameMode> previousModes = new ConcurrentHashMap<>();
    private final Map<UUID, Float> previousSpeeds = new ConcurrentHashMap<>();
    private final Map<UUID, Float> configuredSpeeds = new ConcurrentHashMap<>();
    private final Map<UUID, Boolean> changingModeInternally = new ConcurrentHashMap<>();

    @Override public void onEnable() { saveDefaultConfig(); getServer().getPluginManager().registerEvents(this, this); }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) { sender.sendMessage("Players only."); return true; }
        if (!player.hasPermission("creativenoclip.use")) { player.sendMessage("You don't have permission."); return true; }
        if (args.length == 2 && args[0].equalsIgnoreCase("speed")) {
            float speed;
            try { speed = Float.parseFloat(args[1]); } catch (NumberFormatException ex) { player.sendMessage("Usage: /noclip speed <0.1-1.0>"); return true; }
            if (!Float.isFinite(speed) || speed < 0.1f || speed > 1.0f) { player.sendMessage("Speed must be between 0.1 and 1.0."); return true; }
            configuredSpeeds.put(player.getUniqueId(), speed);
            if (player.getGameMode() == GameMode.SPECTATOR && previousModes.containsKey(player.getUniqueId())) player.setFlySpeed(speed);
            player.sendMessage("NoClip movement speed set to " + speed + ".");
            return true;
        }
        if (args.length != 0) { player.sendMessage("Usage: /noclip [speed <0.1-1.0>]"); return true; }
        UUID id = player.getUniqueId();
        if (previousModes.containsKey(id)) {
            GameMode restore = previousModes.remove(id);
            Float oldSpeed = previousSpeeds.remove(id);
            changingModeInternally.put(id, true);
            player.setGameMode(restore);
            if (oldSpeed != null) player.setFlySpeed(oldSpeed);
            changingModeInternally.remove(id);
            player.sendMessage("NoClip disabled.");
            return true;
        }
        if (player.getGameMode() != GameMode.CREATIVE) { player.sendMessage("NoClip can only be enabled while in Creative mode."); return true; }
        previousModes.put(id, GameMode.CREATIVE);
        previousSpeeds.put(id, player.getFlySpeed());
        changingModeInternally.put(id, true);
        player.setGameMode(GameMode.SPECTATOR);
        player.setFlySpeed(configuredSpeeds.getOrDefault(id, 0.1f));
        changingModeInternally.remove(id);
        player.sendMessage("NoClip enabled. You are in server-authorized Spectator mode; block interaction is unavailable. Press Numpad Enter or /noclip to return to Creative.");
        return true;
    }

    @EventHandler
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        if (changingModeInternally.containsKey(id)) return;
        if (previousModes.containsKey(id) && event.getNewGameMode() != GameMode.SPECTATOR) {
            previousModes.remove(id);
            Float oldSpeed = previousSpeeds.remove(id);
            if (oldSpeed != null) getServer().getScheduler().runTask(this, () -> {
                if (event.getPlayer().isOnline()) event.getPlayer().setFlySpeed(oldSpeed);
            });
        }
    }

    @EventHandler public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        previousModes.remove(id); previousSpeeds.remove(id); configuredSpeeds.remove(id); changingModeInternally.remove(id);
    }
}
