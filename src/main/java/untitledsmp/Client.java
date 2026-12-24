package untitledsmp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class Client implements ClientModInitializer {
    static int size = 100;

    @Override
    public void onInitializeClient() {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.untitledsmp.menu", GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick())
                if (mc.player != null) mc.setScreen(new Menu());
        });
    }

    static class Menu extends Screen {
        static final int W = 360, H = 230;
        final String[] tabs = {"Home", "Orbitals", "Kits", "Bots", "Teams", "Maps", "Settings"};
        final String[] names = {"Nuke Shot", "Stab Shot", "Wolf Rod", "Wither Shot",
            "Warden Rod", "RailGun", "Rain Rod", "Null Rod"};
        final Item[] icons = {Items.TNT, Items.BEDROCK, Items.BONE, Items.WITHER_SKELETON_SKULL,
            Items.SCULK_SHRIEKER, Items.CROSSBOW, Items.WATER_BUCKET, Items.ENDER_PEARL};
        final String[] bots = {"FlameFrags", "Wemmbu", "SpokeIsHere", "ManePear", "ParrotX2",
            "Ashswagg", "PrinceZam", "Loppezz", "Arachn1d_", "eggchan", "Lomedy", "NotSkrilley"};
        final int[] sizes = {45, 50, 60, 65, 100};
        int tab = 1;

        Menu() { super(Component.literal("UnTitledSMP")); }

        @Override
        public boolean isPauseScreen() { return false; }

        float scale() {
            return Math.max(0.1f, Math.min((width - 10f) / W, (height - 10f) / H) * size / 100f);
        }

        void box(GuiGraphics g, int x, int y, int w, Item icon, String text, double mx, double my) {
            boolean hover = mx >= x && mx < x + w && my >= y && my < y + 22;
            g.fill(x, y, x + w, y + 22, hover ? 0xFF302A50 : 0xFF1C1C25);
            g.renderItem(new ItemStack(icon), x + 5, y + 3);
            g.drawString(font, text, x + 27, y + 7, 0xFFFFFFFF);
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            float s = scale();
            double mx = (mouseX - (width - W * s) / 2) / s;
            double my = (mouseY - (height - H * s) / 2) / s;
            g.pose().pushMatrix();
            g.pose().translate((width - W * s) / 2, (height - H * s) / 2);
            g.pose().scale(s, s);
            g.fill(-2, -2, W + 2, H + 2, 0xFF8B6CFF);
            g.fill(0, 0, W, H, 0xFF121217);
            g.drawString(font, "UnTitledSMP", 8, 10, 0xFF8B6CFF);
            for (int i = 0; i < tabs.length; i++) {
                int y = 28 + i * 24;
                if (i == tab) g.fill(4, y, 96, y + 22, 0xFF2A2545);
                g.drawString(font, tabs[i], 12, y + 7, 0xFFDDDDDD);
            }
            g.drawString(font, tabs[tab], 112, 10, 0xFFFFFFFF);
            g.drawString(font, "X", W - 16, 10, 0xFFFFFFFF);
            if (tab == 1) {
                for (int i = 0; i < names.length; i++)
                    box(g, 112, 32 + i * 24, 240, icons[i], names[i], mx, my);
            } else if (tab == 3) {
                for (int i = 0; i < bots.length; i++)
                    box(g, 112 + (i % 2) * 122, 32 + (i / 2) * 24, 118,
                        Items.PLAYER_HEAD, bots[i], mx, my);
            } else if (tab == 6) {
                for (int i = 0; i < sizes.length; i++)
                    box(g, 112, 32 + i * 24, 240, Items.PAPER, "Menu boyutu %" + sizes[i], mx, my);
            } else {
                g.drawString(font, tab == 0 ? "Soldan bir bolum sec." : "Yakinda...",
                    112, 36, 0xFF9090A0);
            }
            g.pose().popMatrix();
        }

        void done() {
            minecraft.getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.5f));
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
            float s = scale();
            double x = (e.x() - (width - W * s) / 2) / s;
            double y = (e.y() - (height - H * s) / 2) / s;
            if (x >= W - 24 && x < W && y >= 0 && y < 26) { done(); onClose(); return true; }
            if (x >= 4 && x < 96 && y >= 28 && y < 28 + tabs.length * 24) {
                tab = (int) (y - 28) / 24;
                done();
                return true;
            }
            if (x >= 112 && x < W - 8 && y >= 32 && minecraft.player != null) {
                int i = (int) (y - 32) / 24;
                int b = i * 2 + (x >= 234 ? 1 : 0);
                if (tab == 6 && i < sizes.length) {
                    size = sizes[i];
                } else if (tab == 1 && i < names.length) {
                    boolean gun = names[i].equals("RailGun");
                    minecraft.player.connection.sendCommand("give @s "
                        + (gun ? "crossbow" : "fishing_rod") + "[custom_name=\"" + names[i]
                        + "\",damage=" + (gun ? 464 : 63) + "]");
                    onClose();
                } else if (tab == 3 && b < bots.length) {
                    minecraft.player.connection.sendCommand("vexbot spawn " + bots[b]);
                    minecraft.player.connection.sendCommand("skin set mojang " + bots[b] + " " + bots[b]);
                    onClose();
                }
                done();
                return true;
            }
            return super.mouseClicked(e, dbl);
        }
    }
}
