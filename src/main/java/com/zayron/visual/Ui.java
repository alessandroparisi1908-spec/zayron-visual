package com.zayron.visual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.*;
import net.minecraft.resources.Identifier;

/** Disegno in "pixel del mockup" (immagine larga 1672), poi scalato. */
public final class Ui {
    public static final int WHITE = 0xFFF2EEFA, GREY = 0xFFC9C2DA, GREEN = 0xFF6BE58A, PANEL = 0x140F24;
    private static final Style UI = style("ui"), BOLD = style("bold");

    private static Style style(String n) {
        return Style.EMPTY.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("zayronvisual", n)));
    }
    public static float scale() { return Minecraft.getInstance().getWindow().getGuiScaledWidth() / 1672f; }

    public static int alpha(int rgb, float a) { return (rgb & 0xFFFFFF) | ((int) (a * 255) << 24); }
    public static int panel() { return alpha(PANEL, Mod.num("Tema", 1)); }

    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int c) {
        r = Math.min(r, Math.min(w, h) / 2);
        g.fill(x, y + r, x + w, y + h - r, c);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int in = r - (int) Math.round(Math.sqrt(r * r - d * d));
            g.fill(x + in, y + i, x + w - in, y + i + 1, c);
            g.fill(x + in, y + h - i - 1, x + w - in, y + h - i, c);
        }
    }
    public static void box(GuiGraphics g, int x, int y, int w, int h, int r, int fill, int border) {
        round(g, x, y, w, h, r, border);
        round(g, x + 2, y + 2, w - 4, h - 4, r - 2, fill);
    }
    public static int width(String s, boolean bold) {
        return Minecraft.getInstance().font.width(Component.literal(s).withStyle(bold ? BOLD : UI));
    }
    public static void text(GuiGraphics g, String s, int x, int y, int c, boolean bold) {
        g.drawString(Minecraft.getInstance().font, Component.literal(s).withStyle(bold ? BOLD : UI), x, y, c, false);
    }
    public static void center(GuiGraphics g, String s, int cx, int y, int c, boolean bold) {
        text(g, s, cx - width(s, bold) / 2, y, c, bold);
    }
    /** Logo Z inclinato, dentro un quadrato di lato s. */
    public static void logo(GuiGraphics g, int x, int y, int s, int c) {
        int bar = s / 5;
        g.fill(x + s / 5, y, x + s, y + bar, c);
        for (int i = bar; i < s - bar; i++) {
            int lx = x + (s - i) * (s - s / 3) / s;
            g.fill(lx, y + i, lx + s / 4, y + i + 1, c);
        }
        g.fill(x, y + s - bar, x + s * 4 / 5, y + s, c);
    }
}
