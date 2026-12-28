package apollo.mixin;

import apollo.Extras;
import apollo.Module;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class XrayMixin {
    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
    private static void apolloXray(BlockState state, BlockState other, Direction side, CallbackInfoReturnable<Boolean> cir) {
        if (Module.XRAY.on) cir.setReturnValue(Extras.xrayShows(state.getBlock()));
    }
}
