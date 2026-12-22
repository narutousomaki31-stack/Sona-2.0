package dev.sona;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.*;
import net.minecraft.util.Identifier;

public final class Ui {
    private static final StyleSpriteSource.Font REGULAR = new StyleSpriteSource.Font(Identifier.of("sona", "regular"));
    private static final StyleSpriteSource.Font BOLD = new StyleSpriteSource.Font(Identifier.of("sona", "semibold"));

    public static void text(DrawContext c, String s, int x, int y, int color, boolean bold) {
        Text t = Text.literal(s).setStyle(Style.EMPTY.withFont(bold ? BOLD : REGULAR));
        c.drawText(MinecraftClient.getInstance().textRenderer, t, x, y, color, false);
    }

    public static void round(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int in = (int) Math.round(r - Math.sqrt(r * r - d * d));
            c.fill(x + in, y + i, x + w - in, y + i + 1, color);
            c.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
    }
}
