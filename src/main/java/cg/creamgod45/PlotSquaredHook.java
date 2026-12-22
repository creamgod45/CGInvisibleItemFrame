package cg.creamgod45;

import com.plotsquared.core.PlotAPI;
import com.plotsquared.core.PlotSquared;
import com.plotsquared.core.location.Location;
import com.plotsquared.core.player.PlotPlayer;
import com.plotsquared.core.plot.Plot;
import com.plotsquared.core.plot.PlotArea;
import org.bukkit.entity.Player;

/**
 * PlotSquared 的查詢。只有在 PlotSquared 已啟用時才會建立這個類別。
 *
 * <p>注意：PlotSquared 本身目前沒有宣告支援 Folia，在 Folia 伺服器上不會被載入，
 * 這段只在 Paper 上有作用。舊版每次點擊都 registerListener 一次（會越積越多），已移除。</p>
 */
final class PlotSquaredHook implements PlotLookup {
    private final PlotAPI api = new PlotAPI();

    @Override
    public AccessDecider.PlotStatus status(Player player) {
        PlotPlayer<?> plotPlayer = api.wrapPlayer(player.getUniqueId());
        if (plotPlayer == null) {
            return AccessDecider.PlotStatus.OUTSIDE_PLOT_AREA;
        }
        Location loc = plotPlayer.getLocation();
        if (loc.isPlotRoad()) {
            return AccessDecider.PlotStatus.ROAD;
        }
        if (!loc.isPlotArea()) {
            return AccessDecider.PlotStatus.OUTSIDE_PLOT_AREA;
        }
        PlotArea area = PlotSquared.get().getPlotAreaManager().getPlotArea(loc);
        if (area == null) {
            return AccessDecider.PlotStatus.OUTSIDE_PLOT_AREA;
        }
        Plot plot = area.getPlotAbs(loc);
        if (plot == null) {
            return AccessDecider.PlotStatus.ROAD;
        }
        if (plot.isOwner(player.getUniqueId())) {
            return AccessDecider.PlotStatus.OWNER;
        }
        if (plot.isAdded(player.getUniqueId())) {
            return AccessDecider.PlotStatus.TRUSTED;
        }
        return AccessDecider.PlotStatus.STRANGER;
    }

    @Override
    public String version() {
        return PlotSquared.get().getVersion().versionString();
    }
}
