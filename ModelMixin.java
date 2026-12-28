package apollo.mixin;

import apollo.Choice;
import apollo.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public class ModelMixin {
    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V", at = @At("TAIL"))
    private void apolloParts(PlayerEntityRenderState state, CallbackInfo ci) {
        var player = MinecraftClient.getInstance().player;
        boolean mine = player != null && state.id == player.getId();
        BipedEntityModel<?> model = (BipedEntityModel<?>) (Object) this;
        model.head.visible = !(mine && Module.HEADLESS.on);
        model.rightLeg.visible = !(mine && Module.GHOSTLEG.on);
        int walk = Choice.WALK.index;
        if (!mine || walk == 0 || player.getVelocity().horizontalLengthSquared() < 0.003) return;
        float t = state.age * 0.6f, s = (float) Math.sin(t);
        if (walk == 1) { model.rightArm.pitch = -1.5f + s * 0.1f; model.leftArm.pitch = -1.5f - s * 0.1f; }
        if (walk == 2) { model.rightArm.pitch = model.leftArm.pitch = 1.4f; model.body.pitch = 0.25f; }
        if (walk == 3) { float q = Math.signum(s) * 0.7f; model.rightArm.pitch = q; model.leftArm.pitch = -q; }
        if (walk == 4) { model.rightArm.roll = 2.2f + s * 0.5f; model.leftArm.roll = -2.2f + s * 0.5f; }
    }
}
