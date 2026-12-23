package myvisual;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class Cosmetics {
    public static final String[] STYLES = {"Кольцо", "Орбиты", "Ромб"};
    public static int style = 0;
    public static float size = 1;
    private static LivingEntity target;
    private static long until;
    private static VertexConsumer vc;
    private static Matrix4f mat;

    public static void render(WorldRenderContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        var p = client.player;
        if (p == null || ctx.consumers() == null || ctx.matrixStack() == null) return;
        float td = ctx.tickCounter().getTickDelta(false);
        Vec3d cam = ctx.camera().getPos();
        vc = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        mat = ctx.matrixStack().peek().getPositionMatrix();
        int col = 0xC0000000 | Module.color();
        double time = System.currentTimeMillis() / 1000.0;

        // своя косметика: только от третьего лица
        if (!client.options.getPerspective().isFirstPerson() && !p.isInvisible()) {
            Vec3d o = p.getLerpedPos(td).subtract(cam);
            double head = o.y + p.getHeight();
            if (Module.HAT.on) {
                for (int i = 0; i < 32; i++) {
                    double a = i * Math.PI / 16, b = (i + 1) * Math.PI / 16;
                    Vec3d top = new Vec3d(o.x, head + 0.3, o.z);
                    quad(top, top, new Vec3d(o.x + Math.cos(b) * 0.6, head, o.z + Math.sin(b) * 0.6),
                            new Vec3d(o.x + Math.cos(a) * 0.6, head, o.z + Math.sin(a) * 0.6), col);
                }
            }
            if (Module.HALO.on) ring(o.x, head + 0.4, o.z, 0.28, 0.38, col);
            double hy = Math.toRadians(p.headYaw);
            double rx = Math.cos(hy), rz = Math.sin(hy);
            for (int dir = -1; dir <= 1; dir += 2) {
                Vec3d base = new Vec3d(o.x + rx * 0.18 * dir, head, o.z + rz * 0.18 * dir);
                Vec3d l = base.add(-rx * 0.09, 0, -rz * 0.09), r = base.add(rx * 0.09, 0, rz * 0.09);
                if (Module.EARS.on) quad(l, base.add(0, 0.25, 0), base.add(0, 0.25, 0), r, col);
                if (Module.HORNS.on) {
                    Vec3d tip = base.add(rx * 0.18 * dir, 0.3, rz * 0.18 * dir);
                    quad(l, tip, tip, r, 0xF0DD2222);
                }
            }
            if (Module.CAPE.on) {
                double yaw = Math.toRadians(p.bodyYaw);
                double fx = -Math.sin(yaw), fz = Math.cos(yaw), sx = fz * 0.3, sz = -fx * 0.3;
                double sway = 0.3 + Math.sin(time * 3) * 0.08 + Math.min(0.5, p.getVelocity().horizontalLength() * 2);
                Vec3d top = new Vec3d(o.x - fx * 0.17, o.y + p.getHeight() * 0.75, o.z - fz * 0.17);
                Vec3d low = top.add(-fx * sway, -0.95, -fz * sway);
                quad(top.add(sx, 0, sz), top.add(-sx, 0, -sz), low.add(-sx, 0, -sz), low.add(sx, 0, sz), col);
            }
            if (Module.WINGS.on) {
                double yaw = Math.toRadians(p.bodyYaw);
                double fx = -Math.sin(yaw), fz = Math.cos(yaw);
                double flap = 0.35 + Math.sin(time * 3) * 0.25;
                for (int dir = -1; dir <= 1; dir += 2) {
                    double sx = fz * dir * Math.cos(flap) - fx * Math.sin(flap);
                    double sz = -fx * dir * Math.cos(flap) - fz * Math.sin(flap);
                    Vec3d root = new Vec3d(o.x - fx * 0.2, o.y + 1.2, o.z - fz * 0.2);
                    Vec3d up = root.add(sx * 0.6, 0.65, sz * 0.6);
                    Vec3d tip = root.add(sx * 1.3, 0.35, sz * 1.3);
                    Vec3d low = root.add(sx * 0.7, -0.6, sz * 0.7);
                    quad(root, up, tip, root.add(sx * 0.6, 0, sz * 0.6), col);
                    quad(root, root.add(sx * 0.6, 0, sz * 0.6), tip, low, col & 0x90FFFFFF);
                }
            }
        }

        if (Module.CIRCLE.on) {
            Vec3d o = p.getLerpedPos(td).subtract(cam);
            double pulse = Math.sin(time * 4) * 0.08;
            ring(o.x, o.y + 0.06, o.z, 0.8 + pulse, 1.0 + pulse, col);
            ring(o.x, o.y + 0.06, o.z, 0.45, 0.52, col);
        }

        if (client.targetedEntity instanceof LivingEntity e) {
            target = e;
            until = System.currentTimeMillis() + 2000;
        }
        if (!Module.ESP.on || target == null || !target.isAlive() || System.currentTimeMillis() > until) return;
        Vec3d t = target.getLerpedPos(td).subtract(cam);
        double r = target.getWidth() * 0.8 * size, th = target.getHeight();
        if (style == 0) {
            ring(t.x, t.y + (Math.sin(time * 3) + 1) / 2 * th, t.z, r, r + 0.1, col);
        } else if (style == 1) {
            for (int k = 0; k < 3; k++) {
                for (int i = 0; i < 10; i++) {
                    double a = time * 4 + k * 2.1 - i * 0.14;
                    diamond(t.x + Math.cos(a) * r, t.y + th * (0.25 + 0.25 * k), t.z + Math.sin(a) * r,
                            0.07 - i * 0.006, col);
                }
            }
        } else {
            diamond(t.x, t.y + th + 0.5 + Math.sin(time * 3) * 0.1, t.z, 0.25 * size, col);
        }
    }

    private static void ring(double x, double y, double z, double in, double out, int col) {
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI / 16, b = (i + 1) * Math.PI / 16;
            quad(new Vec3d(x + Math.cos(a) * in, y, z + Math.sin(a) * in),
                    new Vec3d(x + Math.cos(a) * out, y, z + Math.sin(a) * out),
                    new Vec3d(x + Math.cos(b) * out, y, z + Math.sin(b) * out),
                    new Vec3d(x + Math.cos(b) * in, y, z + Math.sin(b) * in), col);
        }
    }

    private static void diamond(double x, double y, double z, double s, int col) {
        Vec3d c = new Vec3d(x, y, z), up = c.add(0, s * 1.5, 0), down = c.add(0, -s * 1.5, 0);
        quad(up, c.add(s, 0, 0), down, c.add(-s, 0, 0), col);
        quad(up, c.add(0, 0, s), down, c.add(0, 0, -s), col);
    }

    private static void quad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int col) {
        for (Vec3d v : new Vec3d[]{a, b, c, d, d, c, b, a}) {
            vc.vertex(mat, (float) v.x, (float) v.y, (float) v.z).color(col);
        }
    }
}
