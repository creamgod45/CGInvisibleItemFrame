package cg.creamgod45;

/**
 * 玩家右鍵物品展示框時要做的事。純邏輯，不碰伺服器狀態，方便單元測試。
 *
 * <p>舊版用「先逆時針轉一格、再讓原版順時針轉回來」的方式抵銷旋轉；
 * 這裡改成直接取消事件，結果相同但不依賴原版事件之後的行為。</p>
 */
public final class FrameClickPlanner {

    /**
     * @param cancelEvent      取消原版互動（不旋轉、不放入物品）
     * @param toggleVisibility 切換展示框隱形/顯示
     * @param openContainer    打開展示框後面的容器
     */
    public record Plan(boolean cancelEvent, boolean toggleVisibility, boolean openContainer) {
        public static final Plan VANILLA = new Plan(false, false, false);
    }

    public record Click(boolean protectionDenied,
                        boolean sneaking,
                        boolean frameHasItem,
                        boolean frameVisible,
                        boolean containerBehind) {
    }

    private FrameClickPlanner() {
    }

    public static Plan plan(Click click) {
        // 後方方塊被保護插件（領地等）拒絕互動：什麼都不能做
        if (click.protectionDenied()) {
            return new Plan(true, false, false);
        }
        // 蹲下右鍵有物品的展示框：切換隱形
        if (click.sneaking() && click.frameHasItem()) {
            return new Plan(true, true, false);
        }
        // 一般（看得到的）展示框：交給原版
        if (click.frameVisible()) {
            return Plan.VANILLA;
        }
        // 隱形展示框：有物品就不旋轉；後面有容器就打開它
        return new Plan(click.frameHasItem(), false, click.containerBehind());
    }
}
