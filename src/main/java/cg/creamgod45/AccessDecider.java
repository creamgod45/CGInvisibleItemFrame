package cg.creamgod45;

import java.util.Set;
import java.util.function.Supplier;

/**
 * 決定玩家能不能操作物品展示框。純邏輯，不碰伺服器狀態，方便單元測試。
 */
public final class AccessDecider {

    /** 玩家所在位置的 PlotSquared 狀態。 */
    public enum PlotStatus { OUTSIDE_PLOT_AREA, ROAD, OWNER, TRUSTED, STRANGER }

    public enum Decision {
        /** 這個世界停用本插件：什麼都不做，交給原版。 */
        IGNORE,
        /** 允許：執行隱形展示框的功能。 */
        ALLOW,
        /** 拒絕：站在地皮道路上。 */
        DENY_ROAD,
        /** 拒絕：不是地主或信任夥伴。 */
        DENY_PLOT,
        /** 拒絕：沒有 cginvisibleitemframe.use 權限。 */
        DENY_PERMISSION,
        /** 拒絕：在 fast_deny_player_use_worlds 的世界裡。 */
        DENY_WORLD
    }

    public record Settings(Set<String> disabledWorlds,
                           boolean plotSquaredActive,
                           Set<String> plotWorlds,
                           boolean fastDeny,
                           Set<String> fastDenyWorlds) {
        public Settings {
            disabledWorlds = Set.copyOf(disabledWorlds);
            plotWorlds = Set.copyOf(plotWorlds);
            fastDenyWorlds = Set.copyOf(fastDenyWorlds);
        }
    }

    public record Actor(String world, boolean admin, boolean use) {
    }

    private AccessDecider() {
    }

    /**
     * @param plot 只在玩家位於 PlotSquared 世界時才會呼叫，避免每次點擊都查地皮。
     */
    public static Decision decide(Settings settings, Actor actor, Supplier<PlotStatus> plot) {
        String world = actor.world();
        if (settings.disabledWorlds().contains(world)) {
            return Decision.IGNORE;
        }
        if (settings.plotSquaredActive() && settings.plotWorlds().contains(world)) {
            PlotStatus status = plot.get();
            switch (status == null ? PlotStatus.OUTSIDE_PLOT_AREA : status) {
                case ROAD:
                    return actor.admin() ? Decision.ALLOW : Decision.DENY_ROAD;
                case OWNER:
                case TRUSTED:
                    return actor.admin() || actor.use() ? Decision.ALLOW : Decision.DENY_PERMISSION;
                case STRANGER:
                    return actor.admin() ? Decision.ALLOW : Decision.DENY_PLOT;
                default:
                    break; // 不在地皮區域內：照一般規則
            }
        }
        if (settings.fastDeny() && !actor.admin() && settings.fastDenyWorlds().contains(world)) {
            return Decision.DENY_WORLD;
        }
        return actor.admin() || actor.use() ? Decision.ALLOW : Decision.DENY_PERMISSION;
    }
}
