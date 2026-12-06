package pl.azurite.antylogout;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RegionListener implements Listener {

    private final AntyLogoutPlugin plugin;
    private final WorldGuardHook hook;
    private final Map<UUID, Long> lastMessage = new HashMap<>();

    public RegionListener(AntyLogoutPlugin plugin, WorldGuardHook hook) {
        this.plugin = plugin;
        this.hook = hook;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;
        if (from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ()) return;

        Player player = event.getPlayer();
        if (!plugin.isTagged(player)) return;

        // jesli juz stoi w strefie bez PvP (np. po teleporcie), nie blokuj
        if (hook.isNoPvp(from)) return;
        if (!hook.isNoPvp(to)) return;

        event.setCancelled(true);

        Vector push = from.toVector().subtract(to.toVector()).setY(0);
        if (push.lengthSquared() < 0.0001) {
            push = player.getLocation().getDirection().multiply(-1).setY(0);
        }
        double strength = plugin.getConfig().getDouble("worldguard.sila", 1.0);
        player.setVelocity(push.normalize().multiply(strength).setY(0.3));

        notifyPlayer(player);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        PlayerTeleportEvent.TeleportCause cause = event.getCause();
        if (cause != PlayerTeleportEvent.TeleportCause.ENDER_PEARL
                && cause != PlayerTeleportEvent.TeleportCause.CHORUS_FRUIT) return;

        Player player = event.getPlayer();
        if (!plugin.isTagged(player)) return;
        if (hook.isNoPvp(event.getFrom())) return;
        if (!hook.isNoPvp(event.getTo())) return;

        event.setCancelled(true);
        notifyPlayer(player);
    }

    private void notifyPlayer(Player player) {
        long now = System.currentTimeMillis();
        Long last = lastMessage.get(player.getUniqueId());
        if (last != null && now - last < 2000) return;
        lastMessage.put(player.getUniqueId(), now);
        player.sendMessage(plugin.msg("region-zablokowany"));
    }
}
