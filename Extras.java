package apollo;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.inventory.Inventory;
import net.minecraft.util.math.Vec3d;
import java.util.*;

public class Extras {
    public static float lookYaw, lookPitch;
    private static boolean looking;
    private static Perspective before;
    private static String xrayState = "";
    private static int t;
    private static final Set<Module> held = new HashSet<>();
    private static final List<Map.Entry<Vec3d, Module>> found = new ArrayList<>();

    public static boolean xrayShows(Block b) {
        return Module.DIAMOND.on && (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE)
            || Module.IRON.on && (b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE)
            || Module.GOLD.on && (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE || b == Blocks.NETHER_GOLD_ORE)
            || Module.EMERALD.on && (b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE)
            || Module.DEBRIS.on && b == Blocks.ANCIENT_DEBRIS
            || Module.REDSTONE.on && (b == Blocks.REDSTONE_ORE || b == Blocks.DEEPSLATE_REDSTONE_ORE)
            || Module.COAL.on && (b == Blocks.COAL_ORE || b == Blocks.DEEPSLATE_COAL_ORE)
            || Module.LAPIS.on && (b == Blocks.LAPIS_ORE || b == Blocks.DEEPSLATE_LAPIS_ORE)
            || Module.COPPER.on && (b == Blocks.COPPER_ORE || b == Blocks.DEEPSLATE_COPPER_ORE);
    }

    public static void tick(MinecraftClient mc) {
        for (Module m : Module.values()) {
            boolean down = m.key >= 0 && mc.currentScreen == null && InputUtil.isKeyPressed(mc.getWindow(), m.key);
            if (down && held.add(m)) { m.on = !m.on; Config.save(); }
            if (!down) held.remove(m);
        }
        if (Module.FREELOOK.on != looking) {
            looking = Module.FREELOOK.on;
            if (looking) {
                lookYaw = mc.player.getYaw();
                lookPitch = mc.player.getPitch();
                before = mc.options.getPerspective();
                mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            } else mc.options.setPerspective(before);
        }
        StringBuilder s = new StringBuilder();
        for (Module m : Module.values()) if (m.category == 4) s.append(m.on ? '1' : '0');
        if (!s.toString().equals(xrayState)) {
            xrayState = s.toString();
            mc.chunkCullingEnabled = !Module.XRAY.on;
            mc.worldRenderer.reload();
        }
        if (t++ % 20 != 0) return;
        found.clear();
        int range = 32 * (Choice.RANGE.index + 1);
        int px = mc.player.getBlockX() >> 4, pz = mc.player.getBlockZ() >> 4, r = range >> 4;
        for (int x = px - r; x <= px + r; x++)
            for (int z = pz - r; z <= pz + r; z++)
                for (BlockEntity be : mc.world.getChunk(x, z).getBlockEntities().values()) {
                    Module m = be instanceof ChestBlockEntity ? Module.CHEST
                        : be instanceof EnderChestBlockEntity ? Module.ENDER
                        : be instanceof BarrelBlockEntity ? Module.BARREL
                        : be instanceof ShulkerBoxBlockEntity ? Module.SHULKER
                        : be instanceof Inventory ? Module.STORAGE : null;
                    Vec3d pos = Vec3d.ofCenter(be.getPos());
                    if (m != null && pos.distanceTo(mc.player.getEyePos()) <= range) found.add(Map.entry(pos, m));
                }
    }

    // marcadores na tela, visíveis através das paredes
    public static void markers(MinecraftClient mc, DrawContext c) {
        if (mc.player == null) return;
        var cam = mc.gameRenderer.getCamera();
        Vec3d look = Vec3d.fromPolar(cam.getPitch(), cam.getYaw()), eye = mc.player.getEyePos();
        for (var e : found) {
            Module m = e.getValue();
            if (!m.on || e.getKey().subtract(eye).dotProduct(look) <= 0) continue;
            Vec3d n = mc.gameRenderer.project(e.getKey());
            if (Math.abs(n.x) > 1 || Math.abs(n.y) > 1) continue;
            int x = (int) ((n.x + 1) / 2 * c.getScaledWindowWidth()), y = (int) ((1 - n.y) / 2 * c.getScaledWindowHeight());
            c.fill(x - 4, y - 4, x + 5, y - 3, m.color);
            c.fill(x - 4, y + 4, x + 5, y + 5, m.color);
            c.fill(x - 4, y - 3, x - 3, y + 4, m.color);
            c.fill(x + 4, y - 3, x + 5, y + 4, m.color);
            c.drawCenteredTextWithShadow(mc.textRenderer, (int) e.getKey().distanceTo(eye) + "m", x, y + 7, m.color);
        }
    }
}
