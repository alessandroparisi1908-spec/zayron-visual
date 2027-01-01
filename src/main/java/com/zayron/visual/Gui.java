package com.zayron.visual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;

public final class Gui extends Screen {
    private static final int W = 866, H = 512;
    private static final String[] TABS = {"Combat", "Movement", "Player", "Render", "Visual", "Client"};
    private record Card(String title, String... mods) {}
    private static final Card HUD = new Card("HUD", "CPS Display", "FPS Display", "Ping Display", "Armor HUD");
    private static final Card ANIM = new Card("Animations", "Swing Animation", "Jump Circle", "Hand Animation");
    private static final Card MISC = new Card("Misc", "Custom Crosshair", "Totem Spirit", "Keystrokes");
    private static final Card[][] PAGES = {
        {new Card("Combat", "Reach Visual", "Hit Particles", "Criticals", "Combo Counter"), HUD, ANIM, MISC},
        {new Card("Movement", "Keystrokes", "Jump Circle", "Velocita")},
        {new Card("Player", "Armor HUD", "Pozioni", "Hand Animation", "Swing Animation")},
        {new Card("Render", "Custom Crosshair", "Zoom", "Hit Particles", "Totem Spirit")},
        {new Card("Display", "FPS Display", "Ping Display", "CPS Display", "Coordinate"),
         new Card("Pannelli", "Watermark", "Pannello Server", "Badge", "Messaggi Chat")},
        {new Card("Client", "Tema", "Watermark", "Badge", "Messaggi Chat")},
    };
    // x, y, larghezza, altezza dei quattro riquadri del mockup
    private static final int[][] SLOTS = {{186, 94, 255, 214}, {461, 94, 380, 214}, {186, 329, 255, 167}, {461, 329, 380, 167}};

    private record Hit(int x, int y, int w, int h, Click action) {
        boolean has(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }
    private interface Click { void run(double mx, int button); }

    private final List<Hit> hits = new ArrayList<>();
    private int tab;
    private String query = "";
    private Mod editing;
    private Hit dragging;
    private boolean minimized;
    private float open;

    public Gui() { super(Component.literal("Zayron Visual")); }

    private float k() { return Math.min(Ui.scale() * (1672f / 866f) * 0.55f, (height - 8f) / H); }
    private int left() { return (int) ((width / k() - W) / 2); }
    private int top() { return (int) ((height / k() - H) / 2); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {}

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float dt) {
        hits.clear();
        open += (1 - open) * Mod.num("Tema", 2);
        float k = k();
        int x = left(), y = top() + (int) ((1 - open) * 30);
        int accent = Mod.accent();
        g.pose().pushMatrix();
        g.pose().scale(k, k);
        int h = minimized ? 86 : H;
        Ui.box(g, x, y, W, h, 16, Ui.panel(), accent);
        Ui.logo(g, x + 36, y + 23, 46, accent);
        Ui.text(g, "ZAYRON", x + 113, y + 20, accent, true);
        Ui.text(g, "VISUAL", x + 143, y + 49, Ui.GREY, false);

        Ui.box(g, x + 439, y + 22, 288, 46, 12, 0xFF1A1430, 0xFF3A2F5C);
        Ui.text(g, query.isEmpty() ? "Cerca modulo..." : query + "_", x + 455, y + 34, query.isEmpty() ? 0xFF8F87A8 : Ui.WHITE, false);
        Ui.box(g, x + 688, y + 35, 16, 16, 8, 0xFF1A1430, Ui.GREY);
        g.fill(x + 701, y + 49, x + 707, y + 53, Ui.GREY);
        g.fill(x + 762, y + 42, x + 781, y + 45, Ui.WHITE);
        Ui.text(g, "✕", x + 821, y + 33, Ui.WHITE, true);
        hits.add(new Hit(x + 752, y + 25, 40, 38, (m, b) -> minimized = !minimized));
        hits.add(new Hit(x + 808, y + 25, 40, 38, (m, b) -> onClose()));

        if (!minimized) {
            for (int i = 0; i < TABS.length; i++) {
                int ty = y + 97 + i * 52, index = i;
                if (i == tab) Ui.box(g, x + 18, ty, 148, 49, 10, Ui.alpha(accent, 0.35f), accent);
                Ui.round(g, x + 32, ty + 16, 18, 18, 5, i == tab ? Ui.WHITE : accent);
                Ui.text(g, TABS[i], x + 69, ty + 15, i == tab ? Ui.WHITE : Ui.GREY, false);
                hits.add(new Hit(x + 18, ty, 148, 49, (m, b) -> { tab = index; editing = null; query = ""; }));
            }
            if (editing != null) settings(g, x, y);
            else if (!query.isEmpty()) {
                String q = query.toLowerCase(Locale.ROOT);
                String[] found = Mod.ALL.keySet().stream().filter(n -> n.toLowerCase(Locale.ROOT).contains(q)).limit(9).toArray(String[]::new);
                card(g, new Card("Risultati", found), x + 186, y + 94, 655, 402);
            } else {
                for (int i = 0; i < PAGES[tab].length; i++) {
                    int[] s = SLOTS[i];
                    card(g, PAGES[tab][i], x + s[0], y + s[1], s[2], s[3]);
                }
            }
        }
        g.pose().popMatrix();
    }

    private void card(GuiGraphics g, Card c, int x, int y, int w, int h) {
        Ui.box(g, x, y, w, h, 12, 0xC8181230, 0xFF352A55);
        Ui.round(g, x + 18, y + 16, 22, 22, 6, Mod.accent());
        Ui.text(g, c.title, x + 58, y + 16, Ui.WHITE, true);
        int step = (h - 52) / Math.max(4, c.mods.length);
        for (int i = 0; i < c.mods.length; i++) {
            Mod m = Mod.ALL.get(c.mods[i]);
            int ry = y + 48 + i * step;
            g.fill(x + 14, ry, x + w - 14, ry + 1, 0xFF2E2548);
            Ui.text(g, m.name, x + 18, ry + step / 2 - 10, Ui.WHITE, false);
            m.anim += ((m.on ? 1 : 0) - m.anim) * Mod.num("Tema", 2);
            int tx = x + w - 60, ty = ry + step / 2 - 11;
            Ui.round(g, tx, ty, 42, 23, 11, 0xFF3B3552);
            Ui.round(g, tx, ty, 42, 23, 11, Ui.alpha(Mod.accent(), Math.max(0, Math.min(1, m.anim))));
            Ui.round(g, tx + 3 + (int) (m.anim * 19), ty + 3, 17, 17, 8, Ui.WHITE);
            hits.add(new Hit(x + 10, ry, w - 20, step, (mx, b) -> {
                if (b == 1 || m.name.equals("Tema")) editing = m.settings.isEmpty() ? null : m;
                else m.on = !m.on;
            }));
        }
    }

    private void settings(GuiGraphics g, int x, int y) {
        Ui.box(g, x + 186, y + 94, 655, 402, 12, 0xF0181230, Mod.accent());
        Ui.text(g, "‹  " + editing.name, x + 206, y + 108, Ui.WHITE, true);
        hits.add(new Hit(x + 196, y + 100, 300, 40, (m, b) -> editing = null));
        int sy = y + 152;
        for (Mod.Setting s : editing.settings) {
            Ui.text(g, s.name, x + 206, sy, Ui.GREY, false);
            if (s.color) {
                Ui.round(g, x + 790, sy, 24, 24, 6, s.rgb());
                for (int part = 0; part < 3; part++) {
                    int by = sy + 28 + part * 22, p = part;
                    for (int i = 0; i < 400; i += 4) {
                        float f = i / 400f;
                        int c = net.minecraft.util.Mth.hsvToRgb(p == 0 ? f : Math.min(s.h, 0.999f), p == 1 ? f : p == 0 ? 1 : s.s, p == 2 ? f : p == 0 ? 1 : s.v);
                        g.fill(x + 380 + i, by, x + 384 + i, by + 12, 0xFF000000 | c);
                    }
                    float val = p == 0 ? s.h : p == 1 ? s.s : s.v;
                    g.fill(x + 378 + (int) (val * 400), by - 3, x + 382 + (int) (val * 400), by + 15, Ui.WHITE);
                    hits.add(new Hit(x + 380, by - 4, 401, 20, (mx, b) -> {
                        float f = (float) Math.max(0, Math.min(1, (mx - (x + 380)) / 400));
                        if (p == 0) s.h = f; else if (p == 1) s.s = f; else s.v = f;
                    }));
                }
                sy += 100;
            } else {
                float f = (s.value - s.min) / (s.max - s.min);
                Ui.round(g, x + 380, sy + 7, 400, 8, 4, 0xFF3B3552);
                Ui.round(g, x + 380, sy + 7, Math.max(8, (int) (400 * f)), 8, 4, Mod.accent());
                Ui.round(g, x + 372 + (int) (400 * f), sy + 2, 18, 18, 9, Ui.WHITE);
                Ui.text(g, String.format(Locale.ROOT, "%.2f", s.value), x + 792, sy, Ui.WHITE, false);
                hits.add(new Hit(x + 372, sy - 4, 418, 30, (mx, b) ->
                    s.value = s.min + (s.max - s.min) * (float) Math.max(0, Math.min(1, (mx - (x + 380)) / 400))));
                sy += 44;
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        double mx = e.x() / k(), my = e.y() / k();
        for (Hit h : hits) {
            if (h.has(mx, my)) {
                dragging = editing != null && h.x >= left() + 370 && h.y > top() + 130 ? h : null;
                h.action.run(mx, e.button());
                return true;
            }
        }
        return false;
    }
    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (dragging == null) return false;
        dragging.action.run(e.x() / k(), 0);
        return true;
    }
    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        dragging = null;
        return true;
    }
    @Override
    public boolean keyPressed(KeyEvent e) {
        if (Zayron.openKey.matches(e)) { onClose(); return true; }
        if (e.key() == 259 && !query.isEmpty()) { query = query.substring(0, query.length() - 1); return true; }
        return super.keyPressed(e);
    }
    @Override
    public boolean charTyped(CharacterEvent e) {
        if (query.length() < 20 && e.isAllowedChatCharacter()) { query += e.codepointAsString(); editing = null; }
        return true;
    }
    @Override
    public void removed() { Mod.save(); }
}
