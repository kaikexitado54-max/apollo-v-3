package apollo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Apollo implements ClientModInitializer {
    public static KeyBinding menu;

    @Override
    public void onInitializeClient() {
        menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Menu Apollo", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyBinding.Category.create(Identifier.of("apollo", "main"))));

        Config.start();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new SpaceScreen());
            if (mc.player == null || mc.world == null) return;
            Cheats.tick(mc);
            Cosmetics.tick(mc);
            Extras.tick(mc);
        });

        HudElementRegistry.addLast(Identifier.of("apollo", "hud"), (ctx, delta) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options.hudHidden) return;
            Extras.markers(mc, ctx);
            if (!Module.HUD.on) return;
            ctx.drawTextWithShadow(mc.textRenderer, "☾ APOLLO CLIENT", 6, 6, 0xFFB8A6FF);
            int y = 18;
            for (Module m : Module.values()) {
                if (!m.on || m.category > 2) continue;
                ctx.drawTextWithShadow(mc.textRenderer, "✦ " + m.label, 6, y, 0xFF8FE3FF);
                y += 10;
            }
        });
    }
}
