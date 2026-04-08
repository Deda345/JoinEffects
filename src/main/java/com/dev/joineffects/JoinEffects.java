package com.dev.joineffects;

import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class JoinEffects extends JavaPlugin implements Listener {

    private final Set<UUID> disabledPlayers = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("JoinEffects enabled!");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (disabledPlayers.contains(player.getUniqueId())) return;

        boolean isVip = player.hasPermission("joineffects.vip");

        // Custom join message
        if (getConfig().getBoolean("message.enabled")) {
            String format = getConfig().getString("message.format", "&7%player% joined!");
            event.setJoinMessage(colorize(format.replace("%player%", player.getName())));
        }

        // Title
        if (getConfig().getBoolean("title.enabled")) {
            String main = isVip
                    ? getConfig().getString("vip.title", "&dWelcome, VIP %player%!")
                    : getConfig().getString("title.main", "&6Welcome, %player%!");
            String sub = getConfig().getString("title.subtitle", "");
            int fadeIn = getConfig().getInt("title.fade-in", 10);
            int stay = getConfig().getInt("title.stay", 40);
            int fadeOut = getConfig().getInt("title.fade-out", 10);

            player.sendTitle(
                    colorize(main.replace("%player%", player.getName())),
                    colorize(sub.replace("%player%", player.getName())),
                    fadeIn, stay, fadeOut
            );
        }

        // Sound
        if (getConfig().getBoolean("sound.enabled")) {
            try {
                Sound sound = Sound.valueOf(getConfig().getString("sound.name", "ENTITY_PLAYER_LEVELUP"));
                float volume = (float) getConfig().getDouble("sound.volume", 1.0);
                float pitch = (float) getConfig().getDouble("sound.pitch", 1.0);
                player.playSound(player.getLocation(), sound, volume, pitch);
            } catch (IllegalArgumentException ignored) {}
        }

        // Firework
        if (getConfig().getBoolean("firework.enabled")) {
            int count = isVip ? getConfig().getInt("vip.firework-count", 3) : 1;
            for (int i = 0; i < count; i++) {
                spawnFirework(player);
            }
        }
    }

    private void spawnFirework(Player player) {
        Firework firework = (Firework) player.getWorld().spawnEntity(player.getLocation(), EntityType.FIREWORK_ROCKET);
        FireworkMeta meta = firework.getFireworkMeta();

        List<String> colorNames = getConfig().getStringList("firework.colors");
        FireworkEffect.Builder builder = FireworkEffect.builder();

        for (String colorName : colorNames) {
            try {
                Color color = (Color) Color.class.getField(colorName.toUpperCase()).get(null);
                builder.withColor(color);
            } catch (Exception e) {
                builder.withColor(Color.YELLOW);
            }
        }

        String typeName = getConfig().getString("firework.type", "BALL_LARGE");
        try {
            builder.with(FireworkEffect.Type.valueOf(typeName));
        } catch (IllegalArgumentException e) {
            builder.with(FireworkEffect.Type.BALL_LARGE);
        }

        meta.addEffect(builder.build());
        meta.setPower(0);
        firework.setFireworkMeta(meta);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command!");
            return true;
        }

        Player player = (Player) sender;
        UUID uuid = player.getUniqueId();

        if (disabledPlayers.contains(uuid)) {
            disabledPlayers.remove(uuid);
            player.sendMessage(colorize("&aJoin effects enabled!"));
        } else {
            disabledPlayers.add(uuid);
            player.sendMessage(colorize("&cJoin effects disabled."));
        }
        return true;
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
