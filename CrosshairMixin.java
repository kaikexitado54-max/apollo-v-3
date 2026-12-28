package apollo.mixin;

import apollo.Choice;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void apolloCrosshair(DrawContext c, RenderTickCounter tick, CallbackInfo ci) {
        int i = Choice.CROSSHAIR.index;
        if (i == 0 || !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) return;
        ci.cancel();
        int x = c.getScaledWindowWidth() / 2, y = c.getScaledWindowHeight() / 2, color = 0xFF8FE3FF;
        if (i == 1) {
            c.fill(x - 5, y, x + 6, y + 1, color);
            c.fill(x, y - 5, x + 1, y + 6, color);
        } else if (i == 2) {
            c.fill(x - 1, y - 1, x + 1, y + 1, color);
        } else if (i == 3) {
            for (int a = 0; a < 24; a++) {
                int px = x + (int) Math.round(Math.cos(a * Math.PI / 12) * 5);
                int py = y + (int) Math.round(Math.sin(a * Math.PI / 12) * 5);
                c.fill(px, py, px + 1, py + 1, color);
            }
        } else {
            var font = MinecraftClient.getInstance().textRenderer;
            c.drawCenteredTextWithShadow(font, "✦", x, y - 4, color);
        }
    }
}
