package apollo.mixin;

import apollo.Extras;
import apollo.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class LookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void apolloLook(double dx, double dy, CallbackInfo ci) {
        if (!Module.FREELOOK.on || (Object) this != MinecraftClient.getInstance().player) return;
        Extras.lookYaw += (float) dx * 0.15f;
        Extras.lookPitch = Math.max(-90, Math.min(90, Extras.lookPitch + (float) dy * 0.15f));
        ci.cancel();
    }
}
