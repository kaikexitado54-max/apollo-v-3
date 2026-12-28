package apollo;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public class Cosmetics {
    private static int t;

    public static void tick(MinecraftClient mc) {
        t++;
        // só em terceira pessoa (F5), para não tapar a visão
        if (mc.options.getPerspective().isFirstPerson()) return;
        var p = mc.player;
        double yaw = Math.toRadians(p.bodyYaw);
        if (t % 2 == 0) {
            hat(mc, Choice.HAT.index, Math.toRadians(p.headYaw));
            if (Module.GHOSTLEG.on) {
                for (int i = 0; i <= 8; i++) put(mc, yaw, 0xEDE6D0, 0.13, i * 0.09, 0);
                for (int i = -1; i <= 1; i++) put(mc, yaw, 0xEDE6D0, 0.13, 0.03, 0.08 + i * 0.05);
            }
        }

        if (Module.HALO.on && t % 2 == 0)
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8 + t * 0.05;
                add(mc, dust(0xFFD27F), Math.cos(a) * 0.55, 2.15 + Math.cos(a) * 0.12, Math.sin(a) * 0.55);
            }
        if (Module.ORBIT.on) {
            double a = t * 0.12;
            add(mc, dust(0xDDDDDD), Math.cos(a) * 1.3, 1.2, Math.sin(a) * 1.3);
            add(mc, dust(0x4F8CFF), Math.cos(-a * 0.6) * 1.8, 0.7, Math.sin(-a * 0.6) * 1.8);
        }
        if (Module.WINGS.on && t % 3 == 0)
            for (int side = -1; side <= 1; side += 2)
                for (int i = 1; i <= 8; i++) {
                    double out = side * i * 0.14, back = 0.3;
                    double x = Math.cos(yaw) * out + Math.sin(yaw) * back;
                    double z = Math.sin(yaw) * out - Math.cos(yaw) * back;
                    double top = 1.2 + Math.sin(i * 0.4) * 0.5;
                    add(mc, dust(0xB58CFF), x, top, z);
                    add(mc, dust(0x6FD8FF), x, top - 0.25 - (8 - i) * 0.04, z);
                }
        if (Module.COMET.on && p.getVelocity().horizontalLengthSquared() > 0.005)
            add(mc, ParticleTypes.END_ROD, 0, 0.2, 0);
        if (Module.CONSTELLATION.on && t % 5 == 0)
            for (int i = 0; i < 7; i++) {
                double a = i * Math.PI * 2 / 7 - t * 0.02;
                add(mc, dust(0xFFFFFF), Math.cos(a) * 0.45, 2.35 + (i % 2) * 0.25, Math.sin(a) * 0.45);
            }
    }

    private static void hat(MinecraftClient mc, int hat, double yaw) {
        if (hat == 0) return;
        switch (hat) {
            case 1 -> { // Valquíria: elmo alado
                ring(mc, yaw, 0xC9D3E0, 0.36, 1.9, 14);
                ring(mc, yaw, 0xC9D3E0, 0.22, 2.04, 9);
                ring(mc, yaw, 0xFFC93C, 0.38, 1.82, 14);
                for (int s = -1; s <= 1; s += 2)
                    for (int feather = 0; feather < 3; feather++)
                        for (int i = 0; i < 5; i++)
                            put(mc, yaw, 0xFFFFFF, s * (0.42 + i * 0.05), 1.85 + feather * 0.1 + i * 0.09, -i * 0.08);
            }
            case 2 -> { // Chifres
                for (int s = -1; s <= 1; s += 2)
                    for (int i = 0; i < 8; i++)
                        put(mc, yaw, 0x8B1E1E, s * (0.25 + Math.sin(i * 0.35) * 0.25), 1.85 + i * 0.06, i * 0.015);
            }
            case 3 -> { // Coroa
                ring(mc, yaw, 0xFFD700, 0.32, 1.92, 20);
                for (int i = 0; i < 5; i++) {
                    double a = i * Math.PI * 2 / 5;
                    for (int h = 1; h <= 3; h++)
                        put(mc, yaw, h == 3 ? 0xFF3355 : 0xFFD700, Math.sin(a) * 0.32, 1.92 + h * 0.07, Math.cos(a) * 0.32);
                }
            }
            case 4 -> { // Cartola
                ring(mc, yaw, 0x222222, 0.48, 1.88, 22);
                for (int h = 0; h < 5; h++) ring(mc, yaw, h == 1 ? 0xB00020 : 0x222222, 0.27, 1.9 + h * 0.11, 12);
            }
            case 5 -> { // Bruxo
                ring(mc, yaw, 0x4B2A99, 0.5, 1.87, 22);
                for (int h = 0; h < 7; h++) ring(mc, yaw, 0x6A3DD1, 0.3 - h * 0.042, 1.95 + h * 0.1, 10);
            }
            case 6 -> { // Astronauta
                for (int h = -3; h <= 3; h++)
                    ring(mc, yaw, h == 0 ? 0x6FD8FF : 0xEEEEEE, 0.45 * Math.cos(h * 0.4), 1.65 + 0.45 * Math.sin(h * 0.4), 14);
            }
            case 7 -> { // Cowboy
                ring(mc, yaw, 0x8A5A2B, 0.55, 1.9, 26);
                for (int h = 0; h < 3; h++) ring(mc, yaw, h == 0 ? 0x3B2410 : 0x8A5A2B, 0.25, 1.95 + h * 0.09, 11);
            }
        }
    }

    private static void ring(MinecraftClient mc, double yaw, int color, double radius, double y, int points) {
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2 / points;
            put(mc, yaw, color, Math.sin(a) * radius, y, Math.cos(a) * radius);
        }
    }

    // direita, altura e frente em relação ao jogador
    private static void put(MinecraftClient mc, double yaw, int color, double right, double y, double front) {
        add(mc, new DustParticleEffect(color, 0.35f),
            -Math.cos(yaw) * right - Math.sin(yaw) * front, y,
            -Math.sin(yaw) * right + Math.cos(yaw) * front);
    }

    private static ParticleEffect dust(int color) {
        return new DustParticleEffect(color, 0.6f);
    }

    private static void add(MinecraftClient mc, ParticleEffect fx, double x, double y, double z) {
        mc.world.addParticleClient(fx, mc.player.getX() + x, mc.player.getY() + y, mc.player.getZ() + z, 0, 0, 0);
    }
}
