package myvisual;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class MyVisual implements ClientModInitializer {
    private boolean gaveVision = false;
    private boolean wasOnGround = true;

    @Override
    public void onInitializeClient() {
        // правый Shift - меню
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Меню Пряня Визуал", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Пряня Визуал"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new MenuScreen());
            tick(client);
        });

        WorldRenderEvents.AFTER_ENTITIES.register(Cosmetics::render);
        HudRenderCallback.EVENT.register((context, tickCounter) -> drawHud(context));

        // частицы при ударе
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (Module.HIT.on && world.isClient) {
                MinecraftClient.getInstance().particleManager.addEmitter(entity, ParticleTypes.ENCHANTED_HIT);
            }
            return ActionResult.PASS;
        });
    }

    private void tick(MinecraftClient client) {
        var p = client.player;
        if (p == null || client.world == null || client.isPaused()) return;

        if (Module.AUTO_SPRINT.on && client.options.forwardKey.isPressed() && !p.isSneaking()
                && !p.isUsingItem() && !p.horizontalCollision && p.getHungerManager().getFoodLevel() > 6) {
            p.setSprinting(true);
        }

        if (Module.AUTO_JUMP.on && client.options.forwardKey.isPressed() && p.isOnGround()
                && p.horizontalCollision) {
            p.jump();
        }

        if (Module.CIRCLE.on && wasOnGround && !p.isOnGround() && p.getVelocity().y > 0) {
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40;
                client.world.addParticle(new DustParticleEffect(Module.color(), 0.8f),
                        p.getX() + Math.cos(a) * 0.8, p.prevY + 0.05, p.getZ() + Math.sin(a) * 0.8, 0, 0, 0);
            }
        }
        wasOnGround = p.isOnGround();

        if (Module.AMBIENT.on) {
            var r = p.getRandom();
            client.world.addParticle(ParticleTypes.END_ROD, p.getX() + r.nextDouble() * 20 - 10,
                    p.getY() + r.nextDouble() * 6, p.getZ() + r.nextDouble() * 20 - 10, 0, 0.01, 0);
        }

        if (Module.FULLBRIGHT.on) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            gaveVision = true;
        } else if (gaveVision) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }

        if (Module.TRAIL.on && p.getVelocity().horizontalLengthSquared() > 0.005) {
            client.world.addParticle(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 0.2, p.getZ(), 0, 0, 0);
        }
    }

    private void panel(DrawContext c, String text, int x, int y) {
        var tr = MinecraftClient.getInstance().textRenderer;
        c.fill(x, y, x + tr.getWidth(text) + 10, y + 14, 0xB0101018);
        c.fill(x, y, x + 2, y + 14, 0xFF000000 | Module.color());
        c.drawTextWithShadow(tr, text, x + 6, y + 3, 0xFFFFFFFF);
    }

    private LivingEntity target;
    private long targetUntil;

    private void drawTarget(DrawContext c, MinecraftClient client) {
        if (client.targetedEntity instanceof LivingEntity e) {
            target = e;
            targetUntil = System.currentTimeMillis() + 2000;
        }
        if (!Module.TARGET.on || target == null || !target.isAlive()
                || System.currentTimeMillis() > targetUntil) return;
        int x = Module.targetX, y = Module.targetY;
        float part = Math.min(1f, target.getHealth() / target.getMaxHealth());
        c.fill(x, y, x + 120, y + 36, 0xC0101018);
        c.drawTextWithShadow(client.textRenderer, target.getName(), x + 6, y + 5, 0xFFFFFFFF);
        c.drawTextWithShadow(client.textRenderer, String.format("HP: %.1f", target.getHealth()),
                x + 6, y + 16, 0xFFCCCCCC);
        c.fill(x + 6, y + 28, x + 114, y + 32, 0xFF333344);
        c.fill(x + 6, y + 28, x + 6 + (int) (108 * part), y + 32, 0xFF000000 | Module.color());
    }

    private void drawHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        var p = client.player;
        if (p == null || client.options.hudHidden) return;
        drawTarget(context, client);
        int x = Module.hudX, y = Module.hudY;

        if (Module.HUD.on) {
            var net = client.getNetworkHandler();
            var me = net == null ? null : net.getPlayerListEntry(p.getUuid());
            panel(context, "Пряня Визуал | FPS: " + client.getCurrentFps()
                    + " | Ping: " + (me == null ? 0 : me.getLatency())
                    + " | " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    + " | Online: " + (net == null ? 1 : net.getPlayerList().size()), x, y);
            y += 17;
        }
        if (Module.COORDS.on) {
            double bps = Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) * 20;
            panel(context, String.format("%d %d %d | BPS: %.1f",
                    p.getBlockX(), p.getBlockY(), p.getBlockZ(), bps), x, y);
            y += 17;
        }
        if (Module.ARMOR.on) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = p.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                context.drawItem(stack, x, y);
                if (stack.isDamageable()) {
                    context.drawTextWithShadow(client.textRenderer,
                            String.valueOf(stack.getMaxDamage() - stack.getDamage()), x + 20, y + 4, 0xFFFFFFFF);
                }
                y += 18;
            }
        }
        if (Module.LIST.on) {
            int ly = 5;
            for (Module m : Module.values()) {
                if (!m.on) continue;
                int w = client.textRenderer.getWidth(m.title) + 10;
                panel(context, m.title, context.getScaledWindowWidth() - w - 4, ly);
                ly += 15;
            }
        }
    }
}
