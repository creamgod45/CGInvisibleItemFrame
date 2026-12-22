package cg.creamgod45;

import org.bukkit.entity.Player;

/** 查詢玩家所在位置的地皮狀態。PlotSquared 沒裝時不會載入任何 PlotSquared 類別。 */
public interface PlotLookup {
    AccessDecider.PlotStatus status(Player player);

    String version();
}
