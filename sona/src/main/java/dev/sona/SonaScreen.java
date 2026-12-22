package dev.sona;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import java.util.List;

public class SonaScreen extends Screen {
    private static final String[] TABS = {"All", "HUD", "Movement", "Visual"};
    private String tab = "All", query = "";
    private Module binding, sliding;
    private float scroll, target, open;
    private int x, y, w, h;

    public SonaScreen() { super(Text.literal("SONA CLIENT")); }

    private List<Module> visible() {
        return Modules.ALL.stream().filter(m -> (tab.equals("All") || m.category.equals(tab))
                && m.name.toLowerCase().contains(query.toLowerCase())).toList();
    }

    private static int rowHeight(Module m) { return m.expanded ? (m.label == null ? 56 : 80) : 34; }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) { }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        w = Math.min(380, width - 16); h = Math.min(250, height - 16);
        open = Math.min(1, open + delta * 0.25f);
        x = (width - w) / 2; y = (height - h) / 2 + (int) ((1 - open) * (1 - open) * 18);
        c.fill(0, 0, width, height, (int) (open * 140) << 24);
        Ui.round(c, x - 1, y - 1, w + 2, h + 2, 11, 0xFF4C1D95);
        Ui.round(c, x, y, w, h, 10, 0xFF0D0B12);
        Ui.text(c, "SONA", x + 14, y + 11, 0xFFA78BFA, true);
        Ui.text(c, "CLIENT", x + 44, y + 11, 0xFF8B8798, false);
        Ui.round(c, x + w - 134, y + 6, 122, 18, 6, 0xFF1A1622);
        Ui.text(c, query.isEmpty() ? "Type to search" : query + "_", x + w - 127, y + 11, query.isEmpty() ? 0xFF6B667A : 0xFFFFFFFF, false);
        for (int i = 0; i < TABS.length; i++) {
            int tx = x + 12 + i * 66;
            boolean on = tab.equals(TABS[i]), hover = in(mx, my, tx, y + 30, 62, 18);
            if (on || hover) Ui.round(c, tx, y + 30, 62, 18, 6, on ? 0xFF3B1F6E : 0xFF1A1622);
            Ui.text(c, TABS[i], tx + 9, y + 35, on ? 0xFFFFFFFF : 0xFF8B8798, on);
        }
        List<Module> list = visible();
        int total = list.stream().mapToInt(m -> rowHeight(m) + 6).sum();
        target = Math.clamp(target, 0, Math.max(0, total - (h - 62)));
        scroll += (target - scroll) * Math.min(1, delta * 0.6f);
        c.enableScissor(x, y + 54, x + w, y + h - 8);
        int ry = y + 54 - Math.round(scroll);
        for (Module m : list) {
            boolean hover = in(mx, my, x + 12, ry, w - 24, rowHeight(m)) && inList(mx, my);
            Ui.round(c, x + 12, ry, w - 24, rowHeight(m), 8, hover ? 0xFF201A2C : 0xFF17131F);
            Ui.text(c, m.name, x + 22, ry + 13, m.enabled ? 0xFFFFFFFF : 0xFF9C98A8, true);
            m.anim += ((m.enabled ? 1 : 0) - m.anim) * Math.min(1, delta * 0.5f);
            Ui.round(c, x + w - 48, ry + 10, 26, 14, 7, m.enabled ? 0xFF7C3AED : 0xFF2E293A);
            Ui.round(c, x + w - 46 + Math.round(m.anim * 12), ry + 12, 10, 10, 5, 0xFFFFFFFF);
            if (m.expanded) {
                String bind = binding == m ? "press a key (Esc clears)" : m.key <= 0 ? "none"
                        : InputUtil.Type.KEYSYM.createFromCode(m.key).getLocalizedText().getString();
                Ui.text(c, (m == Modules.ZOOM ? "Hold key: " : "Keybind: ") + bind, x + 22, ry + 37, 0xFFC4B5FD, false);
                if (m.label != null) {
                    if (sliding == m) m.value = Math.round(m.min + (m.max - m.min) * Math.clamp((mx - x - 110f) / (w - 140), 0, 1));
                    Ui.text(c, m.label + " " + (int) m.value, x + 22, ry + 61, 0xFF9C98A8, false);
                    Ui.round(c, x + 110, ry + 63, w - 140, 4, 2, 0xFF2E293A);
                    Ui.round(c, x + 110, ry + 63, Math.max(4, (int) ((w - 140) * (m.value - m.min) / (m.max - m.min))), 4, 2, 0xFF8B5CF6);
                }
            }
            ry += rowHeight(m) + 6;
        }
        c.disableScissor();
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private boolean inList(double mx, double my) { return in(mx, my, x, y + 54, w, h - 62); }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        for (int i = 0; i < TABS.length; i++)
            if (in(mx, my, x + 12 + i * 66, y + 30, 62, 18)) { tab = TABS[i]; target = 0; return true; }
        if (!inList(mx, my)) return false;
        int ry = y + 54 - Math.round(scroll);
        for (Module m : visible()) {
            if (in(mx, my, x + 12, ry, w - 24, rowHeight(m))) {
                if (my < ry + 34) {
                    if (click.button() == 1) m.expanded = !m.expanded;
                    else m.enabled = !m.enabled;
                    Modules.save();
                } else if (my < ry + 54) binding = m;
                else if (m.label != null) sliding = m;
                return true;
            }
            ry += rowHeight(m) + 6;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (sliding != null) { sliding = null; Modules.save(); }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        target -= (float) vertical * 24;
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (binding != null) {
            binding.key = input.key() == 256 ? -1 : input.key();
            binding = null;
            Modules.save();
            return true;
        }
        if (input.key() == 259 && !query.isEmpty()) { query = query.substring(0, query.length() - 1); return true; }
        if (input.key() == 344) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (binding == null && query.length() < 18) { query += input.asString(); target = 0; }
        return true;
    }

    @Override
    public void close() { Modules.save(); super.close(); }

    @Override
    public boolean shouldPause() { return false; }
}
