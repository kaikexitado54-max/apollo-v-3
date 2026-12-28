package apollo.mixin;

import apollo.Choice;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyMixin {
    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void apolloSky(ClientWorld world, float delta, Camera camera, SkyRenderState state, CallbackInfo ci) {
        int i = Choice.SKY.index;
        if (i == 0) return;
        int[] colors = {0, 0xFF3B1466, 0xFF030518, 0xFF0E5E55, 0xFFB5532F, 0xFFE58AC0};
        float[] stars = {0, 0.8f, 1f, 0.6f, 0f, 0.2f};
        state.skyColor = colors[i];
        state.starBrightness = stars[i];
    }
}
