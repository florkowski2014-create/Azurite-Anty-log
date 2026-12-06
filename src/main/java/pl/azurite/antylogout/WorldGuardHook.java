package pl.azurite.antylogout;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Location;

public final class WorldGuardHook {

    /** Czy w tym miejscu PvP jest wylaczone (flaga pvp = deny). */
    public boolean isNoPvp(Location location) {
        RegionQuery query = WorldGuard.getInstance().getPlatform()
                .getRegionContainer().createQuery();
        return query.queryState(BukkitAdapter.adapt(location), null, Flags.PVP)
                == StateFlag.State.DENY;
    }
}
