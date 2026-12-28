package apollo.mixin;

import apollo.Extras;
import apollo.Module;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Camera.class)
public class CameraMixin {
    @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
    private void apolloFreeLook(Args args) {
        if (!Module.FREELOOK.on) return;
        args.set(0, Extras.lookYaw);
        args.set(1, Extras.lookPitch);
    }
}
