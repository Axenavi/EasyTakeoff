package com.axena.easytakeoff;

import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class EasyTakeoff extends JavaPlugin implements Listener {

    private static final int BSTATS_ID = 36210;

    /** How long to wait for the player to leave the ground before giving up. */
    private static final int MAX_WAIT_TICKS = 10;
    private static final int HEADROOM_BLOCKS = 4;

    private final Set<UUID> launching = new HashSet<>();

    private UpdateCheck updates;
    private double launchPower;
    private boolean requireSneaking;
    private boolean useRocket;
    private Set<String> disabledWorlds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        new Metrics(this, BSTATS_ID);
        updates = new UpdateCheck(this, "Axenavi/EasyTakeoff", "easytakeoff.update");
        Bukkit.getPluginManager().registerEvents(updates, this);
        loadSettings();
        getCommand("easytakeoff").setExecutor(new ReloadCommand(this, this::loadSettings));
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    private void loadSettings() {
        launchPower = Math.clamp(getConfig().getDouble("launch-power", 0.8), 0.3, 3.0);
        requireSneaking = getConfig().getBoolean("require-sneaking", false);
        useRocket = getConfig().getBoolean("use-rocket", true);
        disabledWorlds = new HashSet<>(getConfig().getStringList("disabled-worlds"));
        updates.setEnabled(getConfig().getBoolean("check-for-updates", true));
    }

    /** Clicking a block still places the rocket as normal, so only clicks in the air count. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onUse(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR || event.useItemInHand() == Event.Result.DENY) return;
        if (event.getMaterial() != Material.FIREWORK_ROCKET || event.getHand() == null) return;

        Player player = event.getPlayer();
        if (canTakeOff(player) && launching.add(player.getUniqueId())) {
            launch(player, event.getHand());
        }
    }

    @SuppressWarnings("deprecation") // The client's answer is fine here: lying about it gains nothing.
    private boolean canTakeOff(Player player) {
        return player.isOnGround()
                && !player.isGliding()
                && !player.isInsideVehicle()
                && !player.isInWater()
                && player.getGameMode() != GameMode.SPECTATOR
                && (!requireSneaking || player.isSneaking())
                && !disabledWorlds.contains(player.getWorld().getName())
                && player.hasPermission("easytakeoff.use")
                && hasWorkingElytra(player)
                && hasHeadroom(player);
    }

    private static boolean hasWorkingElytra(Player player) {
        ItemStack chest = player.getInventory().getChestplate();
        if (chest == null || chest.getType() != Material.ELYTRA) return false;
        if (!(chest.getItemMeta() instanceof Damageable meta) || meta.isUnbreakable()) return true;

        // An elytra stops working one point before it would break.
        int maxDamage = meta.hasMaxDamage() ? meta.getMaxDamage() : chest.getType().getMaxDurability();
        return meta.getDamage() < maxDamage - 1;
    }

    private static boolean hasHeadroom(Player player) {
        Location location = player.getLocation();
        for (int i = 1; i <= HEADROOM_BLOCKS; i++) {
            if (!location.add(0, 1, 0).getBlock().isPassable()) return false;
        }
        return true;
    }

    private void launch(Player player, EquipmentSlot hand) {
        player.setVelocity(player.getVelocity().setY(launchPower));

        new BukkitRunnable() {
            private int ticks;

            @Override
            @SuppressWarnings("deprecation")
            public void run() {
                boolean airborne = !player.isOnGround();
                if (!airborne && ++ticks < MAX_WAIT_TICKS && player.isOnline()) return;

                cancel();
                launching.remove(player.getUniqueId());
                if (airborne && player.isOnline() && !player.isDead()) startGliding(player, hand);
            }
        }.runTaskTimer(this, 2L, 1L);
    }

    private void startGliding(Player player, EquipmentSlot hand) {
        // Things may have changed hands since the click.
        ItemStack rocket = player.getInventory().getItem(hand);
        if (rocket.getType() != Material.FIREWORK_ROCKET || !hasWorkingElytra(player)) return;

        player.setGliding(true);
        // Null means another plugin blocked the boost.
        if (player.fireworkBoost(rocket.asOne()) == null) return;
        if (useRocket && player.getGameMode() != GameMode.CREATIVE) {
            rocket.subtract();
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        launching.remove(event.getPlayer().getUniqueId());
    }
}
