package dev.sona;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class SonaClient implements ClientModInitializer {
    private boolean sprinting;

    @Override
    public void onInitializeClient() {
        Modules.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.sona.gui",
                InputUtil.Type.KEYSYM, 344, KeyBinding.Category.create(Identifier.of("sona", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new SonaScreen());
            boolean zoom = false;
            for (Module m : Modules.ALL) {
                boolean down = mc.currentScreen == null && m.key > 0 && InputUtil.isKeyPressed(mc.getWindow(), m.key);
                if (m == Modules.ZOOM) zoom = down && m.enabled;
                else if (down && !m.down) { m.enabled = !m.enabled; Modules.save(); }
                m.down = down;
            }
            Modules.zooming = zoom;
            if (Modules.SPRINT.enabled) { mc.options.sprintKey.setPressed(true); sprinting = true; }
            else if (sprinting) { mc.options.sprintKey.setPressed(false); sprinting = false; }
        });
        HudElementRegistry.addLast(Identifier.of("sona", "hud"), (c, tick) -> hud(c));
    }

    private static void hud(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        if (Modules.FPS.enabled) label(c, mc.getCurrentFps() + " FPS", (int) Modules.FPS.value);
        if (Modules.COORDS.enabled) label(c, String.format("XYZ %d %d %d", mc.player.getBlockX(),
                mc.player.getBlockY(), mc.player.getBlockZ()), (int) Modules.COORDS.value);
        if (Modules.KEYS.enabled) {
            int y = (int) Modules.KEYS.value;
            key(c, "W", 28, y, 20, mc.options.forwardKey.isPressed());
            key(c, "A", 6, y + 22, 20, mc.options.leftKey.isPressed());
            key(c, "S", 28, y + 22, 20, mc.options.backKey.isPressed());
            key(c, "D", 50, y + 22, 20, mc.options.rightKey.isPressed());
            key(c, "SPACE", 6, y + 44, 64, mc.options.jumpKey.isPressed());
        }
        if (Modules.ARMOR.enabled) {
            int y = (int) Modules.ARMOR.value;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                c.drawItem(stack, 6, y);
                if (stack.isDamageable()) label(c, String.valueOf(stack.getMaxDamage() - stack.getDamage()), 26, y + 2);
                y += 18;
            }
        }
    }

    private static void label(DrawContext c, String s, int y) { label(c, s, 6, y); }

    private static void label(DrawContext c, String s, int x, int y) {
        Ui.text(c, s, x, y, 0xFFC4B5FD, true);
    }

    private static void key(DrawContext c, String s, int x, int y, int w, boolean on) {
        Ui.round(c, x, y, w, 20, 4, on ? 0xE07C3AED : 0xB0100D16);
        Ui.text(c, s, x + (w > 20 ? 18 : 7), y + 6, 0xFFFFFFFF, true);
    }
}
