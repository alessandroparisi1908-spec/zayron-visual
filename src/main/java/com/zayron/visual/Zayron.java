package com.zayron.visual;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public final class Zayron implements ClientModInitializer {
    // Testi personalizzabili
    static final String SERVER = "ZAYRONMC", SITE = "zayronmc.it", DISCORD = "discord.gg/zayron";

    public static KeyMapping openKey, zoomKey;
    private static int combo;
    private static long lastHit;
    private static double reach;
    private static boolean wasGround = true, wasLmb, wasRmb;
    private static final Deque<Long> lmb = new ArrayDeque<>(), rmb = new ArrayDeque<>();

    @Override
    public void onInitializeClient() {
        Mod.load();
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("zayronvisual", "main"));
        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.zayronvisual.gui", InputConstants.Type.KEYSYM, 344, cat));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.zayronvisual.zoom", InputConstants.Type.KEYSYM, 67, cat));

        ClientTickEvents.END_CLIENT_TICK.register(Zayron::tick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("zayronvisual", "hud"), (g, d) -> hud(g));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (g, d) -> {
            if (Mod.on("Custom Crosshair")) crosshair(g); else vanilla.render(g, d);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            Minecraft mc = Minecraft.getInstance();
            if (world.isClientSide() && player == mc.player) {
                combo++;
                lastHit = System.currentTimeMillis();
                reach = player.getEyePosition().distanceTo(hit != null ? hit.getLocation() : entity.position());
                if (Mod.on("Hit Particles"))
                    for (int i = 0; i < (int) Mod.num("Hit Particles", 0); i++)
                        mc.particleEngine.createTrackingEmitter(entity, ParticleTypes.ENCHANTED_HIT);
                if (Mod.on("Criticals")) mc.particleEngine.createTrackingEmitter(entity, ParticleTypes.CRIT);
            }
            return InteractionResult.PASS;
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
            if (!Mod.on("Messaggi Chat") || client.player == null) return;
            for (String s : new String[]{"Benvenuto su §d" + SERVER + "§f!", "Entra nel nostro server Discord!", "§7" + DISCORD})
                client.player.displayClientMessage(Component.literal("§5§lZAYRON §8» §f" + s), false);
        }));
    }

    private static void tick(Minecraft mc) {
        while (openKey.consumeClick()) if (mc.screen == null) mc.setScreen(new Gui());
        if (mc.player == null || mc.level == null) return;
        if (System.currentTimeMillis() - lastHit > 3000 || mc.player.hurtTime > 0) combo = 0;
        boolean ground = mc.player.onGround();
        if (Mod.on("Jump Circle") && wasGround && !ground && mc.player.getDeltaMovement().y > 0) {
            double r = Mod.num("Jump Circle", 0);
            int n = (int) Mod.num("Jump Circle", 1);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n;
                mc.level.addParticle(ParticleTypes.WITCH, mc.player.getX() + Math.cos(a) * r, mc.player.getY() + 0.05,
                    mc.player.getZ() + Math.sin(a) * r, 0, 0, 0);
            }
        }
        wasGround = ground;
    }

    private static int cps(Deque<Long> q) {
        long limit = System.currentTimeMillis() - 1000;
        while (!q.isEmpty() && q.peek() < limit) q.poll();
        return q.size();
    }

    private static void crosshair(GuiGraphics g) {
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        int len = (int) Mod.num("Custom Crosshair", 0), gap = (int) Mod.num("Custom Crosshair", 1);
        int t = (int) Mod.num("Custom Crosshair", 2), c = Mod.color("Custom Crosshair", 3);
        g.fill(cx - gap - len, cy, cx - gap, cy + t, c);
        g.fill(cx + gap + t, cy, cx + gap + t + len, cy + t, c);
        g.fill(cx, cy - gap - len, cx + t, cy - gap, c);
        g.fill(cx, cy + gap + t, cx + t, cy + gap + t + len, c);
    }

    private static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        boolean l = mc.options.keyAttack.isDown(), r = mc.options.keyUse.isDown();
        if (l && !wasLmb) lmb.add(System.currentTimeMillis());
        if (r && !wasRmb) rmb.add(System.currentTimeMillis());
        wasLmb = l;
        wasRmb = r;

        float k = Ui.scale();
        int w = 1672, h = (int) (g.guiHeight() / k), accent = Mod.accent();
        PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
        int ping = info == null ? 0 : info.getLatency();

        g.pose().pushMatrix();
        g.pose().scale(k, k);

        // Watermark in alto a sinistra
        if (Mod.on("Watermark")) {
            Ui.round(g, 0, 0, 282, 94, 12, 0xA0100C1C);
            Ui.logo(g, 28, 18, 40, accent);
            Ui.text(g, "ZAYRON", 90, 13, accent, true);
            Ui.text(g, "VISUAL", 96 + Ui.width("ZAYRON", true), 13, Ui.WHITE, true);
        }
        int sx = 90;
        if (Mod.on("FPS Display")) { Ui.text(g, "FPS: " + mc.getFps(), sx, 42, Ui.WHITE, false); sx += 90; }
        if (Mod.on("Ping Display")) Ui.text(g, "Ping: " + ping + "ms", sx, 42, Ui.WHITE, false);

        // Pannello server in alto a destra
        if (Mod.on("Pannello Server")) {
            int x = w - 240;
            Ui.box(g, x, 49, 228, 181, 14, Ui.panel(), accent);
            Ui.center(g, SERVER, x + 114, 58, accent, true);
            g.fill(x + 12, 87, x + 216, 89, 0xFF4A3A72);
            String online = String.valueOf(mc.getConnection() == null ? 1 : mc.getConnection().getOnlinePlayers().size());
            row(g, x + 25, 99, "Online: ", online, Ui.GREEN);
            row(g, x + 25, 124, "Ping: ", ping + "ms", Ui.GREEN);
            row(g, x + 25, 149, "Server: ", mc.getCurrentServer() == null ? "Singleplayer" : mc.getCurrentServer().name, Ui.WHITE);
            g.fill(x + 12, 180, x + 216, 182, 0xFF4A3A72);
            Ui.box(g, x + 30, 192, 24, 24, 12, Ui.panel(), accent);
            g.fill(x + 41, 193, x + 43, 215, accent);
            g.fill(x + 31, 203, x + 53, 205, accent);
            Ui.text(g, SITE, x + 70, 194, Ui.WHITE, false);
        }

        // Keystrokes e CPS
        if (Mod.on("Keystrokes")) {
            key(g, "W", 1543, 524, 51, mc.options.keyUp.isDown());
            key(g, "A", 1493, 569, 49, mc.options.keyLeft.isDown());
            key(g, "S", 1544, 569, 49, mc.options.keyDown.isDown());
            key(g, "D", 1595, 569, 49, mc.options.keyRight.isDown());
            key(g, "LMB", 1493, 615, 74, l);
            key(g, "RMB", 1569, 615, 75, r);
        }
        int y = 668;
        if (Mod.on("CPS Display")) y = line(g, "CPS: " + cps(lmb) + " | " + cps(rmb), y);
        if (Mod.on("Combo Counter") && combo > 0) y = line(g, "Combo: " + combo, y);
        if (Mod.on("Reach Visual") && reach > 0) y = line(g, String.format(Locale.ROOT, "Reach: %.2f", reach), y);
        if (Mod.on("Velocita")) {
            double dx = mc.player.getX() - mc.player.xOld, dz = mc.player.getZ() - mc.player.zOld;
            y = line(g, String.format(Locale.ROOT, "%.1f blocchi/s", Math.sqrt(dx * dx + dz * dz) * 20), y);
        }
        if (Mod.on("Coordinate"))
            y = line(g, "XYZ: " + mc.player.blockPosition().getX() + " " + mc.player.blockPosition().getY() + " " + mc.player.blockPosition().getZ(), y);
        if (Mod.on("Pozioni"))
            for (MobEffectInstance e : mc.player.getActiveEffects())
                y = line(g, e.getEffect().value().getDisplayName().getString() + (e.isInfiniteDuration() ? "" : " " + e.getDuration() / 20 + "s"), y);

        // Badge in basso a sinistra
        if (Mod.on("Badge")) {
            Ui.box(g, 15, h - 59, 216, 52, 14, Ui.panel(), accent);
            Ui.logo(g, 35, h - 48, 30, accent);
            Ui.text(g, "ZAYRON", 82, h - 43, accent, true);
            Ui.text(g, "VISUAL", 88 + Ui.width("ZAYRON", true), h - 43, Ui.WHITE, false);
        }

        // Armatura a destra della hotbar
        if (Mod.on("Armor HUD")) {
            int ax = 1090;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack item = mc.player.getItemBySlot(slot);
                if (item.isEmpty()) continue;
                g.pose().pushMatrix();
                g.pose().translate(ax, h - 58);
                g.pose().scale(3, 3);
                g.renderItem(item, 0, 0);
                g.renderItemDecorations(mc.font, item, 0, 0);
                g.pose().popMatrix();
                ax += 56;
            }
        }
        g.pose().popMatrix();
    }

    private static void row(GuiGraphics g, int x, int y, String label, String value, int c) {
        Ui.text(g, label, x, y, Ui.WHITE, false);
        Ui.text(g, value, x + Ui.width(label, false), y, c, false);
    }
    private static int line(GuiGraphics g, String s, int y) {
        Ui.round(g, 1644 - Ui.width(s, false) - 22, y, Ui.width(s, false) + 22, 30, 8, Ui.panel());
        Ui.text(g, s, 1644 - Ui.width(s, false) - 11, y + 6, Ui.WHITE, false);
        return y + 34;
    }
    private static void key(GuiGraphics g, String s, int x, int y, int w, boolean down) {
        Ui.box(g, x, y, w, 43, 9, down ? Ui.alpha(Mod.accent(), 0.85f) : Ui.panel(), 0xFF3E3266);
        Ui.center(g, s, x + w / 2, y + 12, Ui.WHITE, true);
    }
}
