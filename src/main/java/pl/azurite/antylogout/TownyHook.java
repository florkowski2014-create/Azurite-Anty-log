package pl.azurite.antylogout;

import com.palmergames.bukkit.towny.TownyAPI;
import org.bukkit.Location;

public final class TownyHook {

    /** Czy to ziemia panstwa/miasta, na ktorej PvP jest wylaczone. */
    public boolean isNoPvp(Location location) {
        TownyAPI api = TownyAPI.getInstance();
        if (api.isWilderness(location)) return false;
        return !api.isPVP(location);
    }
}
