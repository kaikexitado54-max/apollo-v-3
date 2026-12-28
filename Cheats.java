package apollo;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class Cheats {
    private static boolean flew, stepped, bright;

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;

        if (Module.FLY.on) {
            p.getAbilities().allowFlying = true;
            p.getAbilities().flying = true;
            flew = true;
        } else if (flew) {
            boolean creative = p.isCreative() || p.isSpectator();
            p.getAbilities().allowFlying = creative;
            p.getAbilities().flying = false;
            flew = false;
        }

        float f = p.input.getMovementInput().y, s = p.input.getMovementInput().x;
        if (Module.SPEED.on && (f != 0 || s != 0)) {
            double yaw = Math.toRadians(p.getYaw());
            Vec3d dir = new Vec3d(s * Math.cos(yaw) - f * Math.sin(yaw), 0,
                                  f * Math.cos(yaw) + s * Math.sin(yaw)).normalize().multiply(0.5);
            p.setVelocity(dir.x, p.getVelocity().y, dir.z);
        }

        if (Module.SPRINT.on && f > 0) p.setSprinting(true);

        if (Module.SPIDER.on && p.horizontalCollision) {
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, 0.25, v.z);
        }

        if (Module.STEP.on != stepped) {
            var attr = p.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
            if (attr != null) attr.setBaseValue(Module.STEP.on ? 1.2 : 0.6);
            stepped = Module.STEP.on;
        }

        if (Module.NOFALL.on && p.fallDistance > 2) {
            p.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, p.horizontalCollision));
        }

        if (Module.FULLBRIGHT.on || Module.XRAY.on) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false));
            bright = true;
        } else if (bright) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            bright = false;
        }

        if (Module.KILLAURA.on && mc.currentScreen == null && p.getAttackCooldownProgress(0) >= 1) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof Monster && e instanceof LivingEntity l && l.isAlive() && p.distanceTo(e) <= 3.5) {
                    mc.interactionManager.attackEntity(p, e);
                    p.swingHand(Hand.MAIN_HAND);
                    break;
                }
            }
        }
    }
}
