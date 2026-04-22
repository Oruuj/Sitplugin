package com.oruj.sit.sitPlugin;

import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.UUID;

public final class SitPlugin extends JavaPlugin implements Listener {

    private final HashMap<UUID, ArmorStand> seats = new HashMap<>();
    private final HashMap<UUID, Long> cooldown = new HashMap<>();

    @Override
    public void onEnable() {
        getLogger().info("Sit Plugin Enabled! Welcome to Oruj's Sit plugin!!");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) return true;

        if (!player.hasPermission("sit.use")) {
            player.sendMessage("§cYou don't have permission to use /sit");
            return true;
        }

        UUID id = player.getUniqueId();

        long now = System.currentTimeMillis();

        if (cooldown.containsKey(id) && now - cooldown.get(id) < 2000) {
            player.sendMessage("§eWait before sitting again!");
            return true;
        }

        cooldown.put(id, now);

        if (seats.containsKey(id)) {
            stand(player);
            return true;
        }

        sit(player);
        return true;
    }

    private void sit(Player player) {

        var loc = player.getLocation().getBlock().getLocation().add(0.5, 0.1, 0.5);

        ArmorStand seat = player.getWorld().spawn(loc, ArmorStand.class, armorStand -> {
            armorStand.setInvisible(true);
            armorStand.setGravity(false);
            armorStand.setMarker(true);
            armorStand.setSmall(true);
            armorStand.setBasePlate(false);
            armorStand.setCollidable(false);
        });

        seat.addPassenger(player);
        seats.put(player.getUniqueId(), seat);

        player.playSound(player.getLocation(),
                Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 1f);
    }

    private void stand(Player player) {

        ArmorStand seat = seats.remove(player.getUniqueId());

        if (seat != null && !seat.isDead()) {
            seat.remove();
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stand(event.getPlayer());
    }
}