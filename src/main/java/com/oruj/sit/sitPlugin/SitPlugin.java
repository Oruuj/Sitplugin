package com.oruj.sit.sitPlugin;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class SitPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("Sit Plugin Enabled! Welcome To Oruj's Sit plugin");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) return true;

        Location loc = player.getLocation().getBlock().getLocation().add(0.5, 0.0, 0.5);
        loc.setY(loc.getY() + 0.1);

        ArmorStand seat = player.getWorld().spawn(loc, ArmorStand.class, armorStand -> {
            armorStand.setInvisible(true);
            armorStand.setGravity(false);
            armorStand.setMarker(true);
            armorStand.setSmall(true);
            armorStand.setBasePlate(false);
            armorStand.setCollidable(false);
        });

        seat.addPassenger(player);

        return true;
    }
}