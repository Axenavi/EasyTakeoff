package com.axena.easytakeoff;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Firework;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.block.BlockMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

class EasyTakeoffTest {

    /** Adds the two things the test server cannot do by itself. */
    private static class Pilot extends PlayerMock {
        private boolean onGround = true;
        private int boosts;

        Pilot(ServerMock server) {
            super(server, "Pilot", UUID.randomUUID());
        }

        @Override
        public boolean isOnGround() {
            return onGround;
        }

        @Override
        public Firework fireworkBoost(ItemStack rocket) {
            boosts++;
            return mock(Firework.class);
        }
    }

    /** Open sky, except for one optional layer of stone. */
    private static class SkyWorld extends WorldMock {
        private int ceilingY = Integer.MAX_VALUE;

        @Override
        public BlockMock getBlockAt(int x, int y, int z) {
            BlockMock block = spy(super.getBlockAt(x, y, z));
            doReturn(y != ceilingY).when(block).isPassable();
            return block;
        }
    }

    private ServerMock server;
    private SkyWorld world;
    private Pilot player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        world = new SkyWorld();
        world.setName("world");
        server.addWorld(world);
        player = new Pilot(server);
        server.addPlayer(player);
        player.teleport(new Location(world, 0.5, 80, 0.5));
        player.getInventory().setChestplate(new ItemStack(Material.ELYTRA));
        player.getInventory().setItemInMainHand(new ItemStack(Material.FIREWORK_ROCKET, 5));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void enable(String config) {
        MockBukkit.loadWithConfig(EasyTakeoff.class,
                new ByteArrayInputStream(("check-for-updates: false\n" + config).getBytes(StandardCharsets.UTF_8)));
    }

    /** Uses the rocket and, if the plugin pushed the player up, leaves the ground. */
    private void useRocket() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
        if (player.getVelocity().getY() > 0.2) player.onGround = false;
        server.getScheduler().performTicks(15);
    }

    private int rockets() {
        return player.getInventory().getItemInMainHand().getAmount();
    }

    @Test
    void takesOffAndUsesOneRocket() {
        enable("");
        useRocket();
        assertTrue(player.isGliding());
        assertEquals(1, player.boosts);
        assertEquals(4, rockets());
    }

    @Test
    void canKeepTheRocket() {
        enable("use-rocket: false");
        useRocket();
        assertTrue(player.isGliding());
        assertEquals(5, rockets());
    }

    @Test
    void needsAnElytra() {
        enable("");
        player.getInventory().setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
        useRocket();
        assertFalse(player.isGliding());
        assertEquals(5, rockets());
    }

    @Test
    void needsAnElytraThatStillWorks() {
        enable("");
        ItemStack worn = new ItemStack(Material.ELYTRA);
        worn.editMeta(Damageable.class, meta -> meta.setDamage(Material.ELYTRA.getMaxDurability() - 1));
        player.getInventory().setChestplate(worn);
        useRocket();
        assertFalse(player.isGliding());
    }

    @Test
    void needsRoomAbove() {
        enable("");
        world.ceilingY = 83;
        useRocket();
        assertFalse(player.isGliding());
    }

    @Test
    void canRequireSneaking() {
        enable("require-sneaking: true");
        useRocket();
        assertFalse(player.isGliding());
        player.setSneaking(true);
        useRocket();
        assertTrue(player.isGliding());
    }

    @Test
    void leavesDisabledWorldsAlone() {
        enable("disabled-worlds: [world]");
        useRocket();
        assertFalse(player.isGliding());
    }

    @Test
    void needsThePermission() {
        enable("");
        player.addAttachment(MockBukkit.createMockPlugin(), "easytakeoff.use", false);
        useRocket();
        assertFalse(player.isGliding());
    }

    private void reload(String config) throws IOException {
        var folder = server.getPluginManager().getPlugin("EasyTakeoff").getDataFolder().toPath();
        Files.createDirectories(folder);
        Files.writeString(folder.resolve("config.yml"), "check-for-updates: false\n" + config);
        server.dispatchCommand(server.getConsoleSender(), "easytakeoff reload");
    }

    @Test
    void reloadAppliesNewSettings() throws IOException {
        enable("disabled-worlds: [world]");
        useRocket();
        assertFalse(player.isGliding());
        reload("use-rocket: false");
        useRocket();
        assertTrue(player.isGliding());
        assertEquals(5, rockets());
    }
}
