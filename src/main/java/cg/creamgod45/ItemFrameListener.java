package cg.creamgod45;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.InventoryHolder;

/**
 * 隱形物品展示框的互動。
 *
 * <p>Folia：這兩個事件都在玩家／展示框所屬的區域執行緒上觸發。
 * 展示框和它貼著的方塊一定在玩家觸及範圍內，正常情況下同屬一個區域；
 * 仍先用 {@link Bukkit#isOwnedByCurrentRegion} 確認，不是本區域就交給原版，不跨區存取。</p>
 */
public class ItemFrameListener implements Listener {

    static final String PERM_USE = "cginvisibleitemframe.use";
    static final String PERM_ADMIN = "cginvisibleitemframe.admin";
    static final String PERM_DEBUG_PLAYER = "cginvisibleitemframe.debugPlayer";
    static final String PERM_DEBUG_CONSOLE = "cginvisibleitemframe.debugConsole";

    private final AccessDecider.Settings settings;
    private final PlotLookup plots;

    public ItemFrameListener(AccessDecider.Settings settings, PlotLookup plots) {
        this.settings = settings;
        this.plots = plots;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!(event.getRightClicked() instanceof ItemFrame frame)) return;
        if (!Bukkit.isOwnedByCurrentRegion(frame)) return;

        Player player = event.getPlayer();
        AccessDecider.Actor actor = new AccessDecider.Actor(
                player.getWorld().getName(),
                hasPermission(player, PERM_ADMIN),
                hasPermission(player, PERM_USE));
        AccessDecider.Decision decision = AccessDecider.decide(settings, actor, () -> plotStatus(player));

        switch (decision) {
            case IGNORE -> {
            }
            case ALLOW -> handleFrame(event, player, frame);
            case DENY_ROAD -> deny(event, player, ConfigReader.debug_player_plot_inRoad, ConfigReader.debug_check_plot_inRoad);
            case DENY_PLOT -> deny(event, player, ConfigReader.debug_player_plot_no, ConfigReader.debug_check_plot_no);
            case DENY_PERMISSION, DENY_WORLD -> deny(event, player, ConfigReader.no_permission, ConfigReader.debug_check_plot_permission);
        }
    }

    private AccessDecider.PlotStatus plotStatus(Player player) {
        if (plots == null) {
            return AccessDecider.PlotStatus.OUTSIDE_PLOT_AREA;
        }
        AccessDecider.PlotStatus status = plots.status(player);
        switch (status) {
            case OWNER -> debug(player, ConfigReader.debug_player_plot_isowner, ConfigReader.debug_check_plot_isowner);
            case TRUSTED -> debug(player, ConfigReader.debug_player_plot_istrust, ConfigReader.debug_check_plot_istrust);
            case STRANGER -> debug(player, ConfigReader.debug_player_plot_no, ConfigReader.debug_check_plot_no);
            default -> {
            }
        }
        return status;
    }

    private void deny(PlayerInteractEntityEvent event, Player player, String playerMessage, String consoleMessage) {
        if (hasPermission(player, PERM_DEBUG_CONSOLE)) {
            Bukkit.getConsoleSender().sendMessage(consoleMessage.replace("*player_name*", player.getName()));
        }
        player.sendMessage(playerMessage);
        event.setCancelled(true);
    }

    private void debug(Player player, String playerMessage, String consoleMessage) {
        if (hasPermission(player, PERM_DEBUG_CONSOLE)) {
            Bukkit.getConsoleSender().sendMessage(consoleMessage.replace("*player_name*", player.getName()));
        }
        if (hasPermission(player, PERM_DEBUG_PLAYER)) {
            player.sendMessage(playerMessage);
        }
    }

    /**
     * 權限判斷：OP 一律有使用與管理權限。
     * 除錯訊息權限：OP 只有在設定檔 *_msg_default_op 為 true（或權限有明確設定）時才會收到；
     * 舊版這兩個選項因為最後一行「OP 一律 true」而沒有作用。
     */
    static boolean hasPermission(Player player, String permission) {
        if (PERM_DEBUG_CONSOLE.equals(permission)) {
            return debugPermission(player, permission, ConfigReader.debugConsole_msg_default_op);
        }
        if (PERM_DEBUG_PLAYER.equals(permission)) {
            return debugPermission(player, permission, ConfigReader.debugPlayer_msg_default_op);
        }
        return player.isOp() || player.hasPermission(permission);
    }

    private static boolean debugPermission(Player player, String permission, boolean opDefault) {
        if (player.isOp() && !player.isPermissionSet(permission)) {
            return opDefault;
        }
        return player.hasPermission(permission);
    }

    private void handleFrame(PlayerInteractEntityEvent event, Player player, ItemFrame frame) {
        BlockFace attached = frame.getAttachedFace();
        Block behind = frame.getLocation().getBlock().getRelative(attached);
        if (!Bukkit.isOwnedByCurrentRegion(behind.getLocation())) return;

        boolean protectionDenied = false;
        if (behind.getType().isInteractable()) {
            // 用一個「右鍵方塊」事件問領地／保護插件：這個玩家能不能碰後面的方塊
            PlayerInteractEvent probe = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                    player.getInventory().getItemInMainHand(), behind, attached.getOppositeFace(), EquipmentSlot.HAND);
            Bukkit.getPluginManager().callEvent(probe);
            protectionDenied = probe.useInteractedBlock() == Event.Result.DENY;
        }

        boolean frameHasItem = frame.getItem().getType() != Material.AIR;
        InventoryHolder container = frame.isVisible() ? null : openableContainer(behind);
        FrameClickPlanner.Plan plan = FrameClickPlanner.plan(new FrameClickPlanner.Click(
                protectionDenied,
                player.isSneaking(),
                frameHasItem,
                frame.isVisible(),
                container != null));

        if (plan.toggleVisibility()) {
            frame.setVisible(!frame.isVisible());
        }
        if (plan.cancelEvent()) {
            event.setCancelled(true);
        }
        if (plan.openContainer() && container != null) {
            player.openInventory(container.getInventory());
        }
    }

    /** 後方方塊是可以打開的容器就回傳它；箱子上方被擋住（原版打不開）時回傳 null。 */
    private static InventoryHolder openableContainer(Block block) {
        BlockState state = block.getState(false);
        if (!(state instanceof InventoryHolder holder)) {
            return null;
        }
        if (state instanceof org.bukkit.block.Chest
                && block.getBlockData() instanceof org.bukkit.block.data.type.Chest chestData) {
            if (block.getRelative(BlockFace.UP).getType().isOccluding()) {
                return null;
            }
            BlockFace other = ChestFaces.otherHalf(chestData.getFacing(), chestData.getType());
            if (other != null && block.getRelative(other).getRelative(BlockFace.UP).getType().isOccluding()) {
                return null;
            }
        }
        return holder;
    }

    /** 隱形展示框不會被打（不會把裡面的物品打掉）。 */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof ItemFrame frame && !frame.isVisible()) {
            event.setCancelled(true);
        }
    }
}
