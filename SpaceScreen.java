package apollo;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class SpaceScreen extends Screen {
    private static final String[] TABS = {"☄ Movimento", "⚔ Combate", "◉ Visual", "▣ ESP Blocos", "◆ X-Ray", "♄ Cosméticos", "⚙ Estilo"};
    private static final int[] ACCENT = {0xFF8B6CFF, 0xFF3FA9FF, 0xFFFF6FB5, 0xFF45D98C, 0xFFFF9F43};
    private static final int[] PALETTE = {0xFFFFB02E, 0xFFB45CFF, 0xFFFF5566, 0xFF45D98C, 0xFF6FD8FF, 0xFFFFFFFF};
    private static final int W = 360, H = 200;
    private static int tab;
    private final float[] glow = new float[Module.values().length];
    private float open;
    private boolean closing, waitMenu, hovering;
    private Module waitModule;
    private long last = System.currentTimeMillis();

    public SpaceScreen() { super(Text.literal("Apollo Client")); }

    private int x0() { return width / 2 - W / 2; }
    private int y0() { return height / 2 - H / 2; }
    private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    private int cellX(int n) { return x0() + 88 + (n % 2) * 134; }
    private int cellY(int n) { return y0() + 24 + (n / 2) * 17; }

    private static int mix(int a, int b, float t) {
        int out = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) out |= (int) (((a >> s) & 255) * (1 - t) + ((b >> s) & 255) * t) << s;
        return out;
    }

    private void box(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 1, y, x + w - 1, y + h, color);
        c.fill(x, y + 1, x + 1, y + h - 1, color);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    private void label(DrawContext c, String s, int x, int y, int color) { c.drawTextWithShadow(textRenderer, s, x, y, color); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        float step = Math.min(50, now - last) / 160f;
        last = now;
        open = Math.max(0, Math.min(1, open + (closing ? -step : step)));
        if (closing && open == 0) { client.setScreen(null); return; }
        float ease = 1 - (1 - open) * (1 - open) * (1 - open), scale = 0.85f + 0.15f * ease;
        int accent = ACCENT[Choice.THEME.index], x = x0(), y = y0();
        c.fill(0, 0, width, height, (int) (150 * ease) << 24);
        var m2 = c.getMatrices();
        m2.pushMatrix();
        m2.translate(width / 2f * (1 - scale), height / 2f * (1 - scale) + (1 - ease) * 24);
        m2.scale(scale, scale);
        box(c, x - 1, y - 1, W + 2, H + 2, accent);
        box(c, x, y, W, H, 0xFF0D0C1D);
        box(c, x + 4, y + 4, 80, H - 8, 0xFF15132C);
        for (int i = 0; i < 40; i++) {
            int sx = x + 86 + (i * 67) % (W - 90), sy = y + 4 + (i * 41 + (int) (now / 120)) % (H - 8);
            c.fill(sx, sy, sx + 1, sy + 1, 0x55FFFFFF);
        }
        label(c, "☾ APOLLO", x + 12, y + 10, accent);
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 24 + i * 18;
            boolean hover = in(mx, my, x + 8, ty, 72, 16);
            if (tab == i || hover) box(c, x + 8, ty, 72, 16, tab == i ? mix(0xFF15132C, accent, 0.55f) : 0xFF231F45);
            label(c, TABS[i], x + 12, ty + 4, 0xFFE6E4FF);
        }
        label(c, TABS[tab], x + 90, y + 10, 0xFFFFFFFF);
        hovering = false;
        int n = 0;
        if (tab < 6) {
            for (Module m : Module.values()) {
                if (m.category != tab) continue;
                int bx = cellX(n), by = cellY(n++), i = m.ordinal();
                boolean hover = in(mx, my, bx, by, 132, 15);
                hovering |= hover;
                glow[i] += ((hover ? 1 : 0) - glow[i]) * Math.min(1, step);
                box(c, bx, by, 132, 15, mix(mix(0xFF191735, accent, m.on ? 0.45f : 0f), 0xFFFFFFFF, glow[i] * 0.12f));
                c.fill(bx + 2, by + 3, bx + 4, by + 12, m.on ? (tab == 3 ? m.color : accent) : 0xFF4A4770);
                String key = m == waitModule ? "[...]" : m.key < 0 ? "" : "[" + InputUtil.Type.KEYSYM.createFromCode(m.key).getLocalizedText().getString() + "]";
                label(c, m.label + " " + key, bx + 8 + (int) (glow[i] * 3), by + 4, m.on ? 0xFFFFFFFF : 0xFFA9A6CC);
            }
        } else {
            for (Choice o : Choice.values()) {
                int by = y + 24 + n++ * 17;
                box(c, x + 88, by, 266, 15, in(mx, my, x + 88, by, 266, 15) ? 0xFF2A2654 : 0xFF191735);
                label(c, o.label + ":  < " + o.options[o.index] + " >", x + 96, by + 4, 0xFFE6E4FF);
            }
        }
        box(c, x + 88, y + H - 20, 266, 15, waitMenu ? accent : 0xFF231F45);
        label(c, waitMenu ? "Aperte uma tecla (Esc cancela)" : "Tecla do menu: " + Apollo.menu.getBoundKeyLocalizedText().getString(), x + 96, y + H - 16, 0xFFFFFFFF);
        label(c, "Botão do meio: atalho" + (tab == 3 ? "  |  Direito: cor" : ""), x + 90, y + H - 32, 0xFF77739F);
        m2.popMatrix();
        skunk(c, width - 62, height - 52 + (int) (Math.sin(now / 350.0) * 2 + (1 - ease) * 60), now);
    }

    // gambá mascote: pisca, abana o rabo, sorri e se surpreende
    private void skunk(DrawContext c, int x, int y, long now) {
        int k = 0xFF22202B, w = 0xFFF4F2FF, wag = (int) Math.round(Math.sin(now / 250.0) * 3);
        box(c, x + 30 + wag, y - 6, 18, 36, k);
        box(c, x + 36 + wag, y - 4, 6, 30, w);
        box(c, x + 8, y + 24, 28, 18, k);
        box(c, x + 16, y + 28, 12, 12, w);
        box(c, x + 4, y + 2, 8, 9, k);
        box(c, x + 30, y + 2, 8, 9, k);
        box(c, x + 4, y + 7, 34, 22, k);
        box(c, x + 18, y + 7, 6, 10, w);
        boolean blink = now % 3200 < 140;
        for (int ex : new int[]{x + 11, x + 27}) {
            if (waitMenu || waitModule != null) box(c, ex - 1, y + 14, 6, 7, w);
            else if (hovering) { c.fill(ex, y + 17, ex + 1, y + 18, w); c.fill(ex + 1, y + 16, ex + 3, y + 17, w); c.fill(ex + 3, y + 17, ex + 4, y + 18, w); }
            else c.fill(ex, y + (blink ? 18 : 15), ex + 4, y + 19, w);
        }
        box(c, x + 19, y + 21, 4, 3, 0xFFFF8FB8);
        box(c, x + 7, y + 22, 5, 3, 0x99FF8FB8);
        box(c, x + 30, y + 22, 5, 3, 0x99FF8FB8);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        boolean esc = input.key() == GLFW.GLFW_KEY_ESCAPE;
        if (waitModule != null) {
            waitModule.key = esc ? -1 : input.key();
            waitModule = null;
        } else if (waitMenu) {
            if (!esc) {
                Apollo.menu.setBoundKey(InputUtil.fromKeyCode(input));
                KeyBinding.updateKeysByCode();
                client.options.write();
            }
            waitMenu = false;
        } else return super.keyPressed(input);
        Config.save();
        return true;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int button = click.button(), x = x0(), y = y0();
        if (in(mx, my, x + 88, y + H - 20, 266, 15)) { waitMenu = !waitMenu; return true; }
        for (int i = 0; i < TABS.length; i++)
            if (in(mx, my, x + 8, y + 24 + i * 18, 72, 16)) { tab = i; return true; }
        int n = 0;
        if (tab < 6) {
            for (Module m : Module.values()) {
                if (m.category != tab) continue;
                if (!in(mx, my, cellX(n), cellY(n++), 132, 15)) continue;
                if (button == 2) waitModule = m;
                else if (button == 1 && tab == 3) {
                    int next = 0;
                    for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == m.color) next = (i + 1) % PALETTE.length;
                    m.color = PALETTE[next];
                } else m.on = !m.on;
                Config.save();
                return true;
            }
        } else {
            for (Choice o : Choice.values())
                if (in(mx, my, x + 88, y + 24 + n++ * 17, 266, 15)) {
                    if (o == Choice.PROFILE) Config.save();
                    o.cycle(button == 1 ? -1 : 1);
                    if (o == Choice.PROFILE) Config.load();
                    Config.save();
                    return true;
                }
        }
        return false;
    }

    @Override
    public void close() { closing = true; }

    @Override
    public boolean shouldPause() { return false; }
}
