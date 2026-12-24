package untitledsmp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class Client implements ClientModInitializer {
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
        final String[] tabs = {"Home", "Orbitals", "Kits", "Bots", "Teams", "Maps"};
        final Item[] tabIcons = {Items.OAK_DOOR, Items.TNT, Items.DIAMOND_CHESTPLATE,
            Items.PLAYER_HEAD, Items.SHIELD, Items.FILLED_MAP};
        final String[] names = {"Nuke Shot", "Stab Shot", "Wolf Rod", "Wither Shot",
            "Warden Rod", "RailGun", "Rain Rod"};
        final String[] info = {"Gokten TNT halkalari", "Bedrock'a kadar TNT", "20 guclu kurt",
            "Gokten wither kafalari", "10 warden", "100 ok birden", "3 dakika yagmur"};
        final Item[] icons = {Items.TNT, Items.BEDROCK, Items.BONE, Items.WITHER_SKELETON_SKULL,
            Items.SCULK_SHRIEKER, Items.CROSSBOW, Items.WATER_BUCKET};
        int tab = 1;

        Menu() { super(Component.literal("UnTitledSMP")); }

        @Override
        public boolean isPauseScreen() { return false; }

        @Override
        public void render(GuiGraphics g, int mx, int my, float delta) {
            int r = width - 10, b = height - 10;
            g.fill(10, 10, r, b, 0xF0121217);
            g.fill(105, 10, 106, b, 0xFF2A2A35);
            g.drawString(font, "UnTitledSMP", 18, 18, 0xFFFFFFFF);
            for (int i = 0; i < tabs.length; i++) {
                int y = 34 + i * 22;
                if (i == tab) {
                    g.fill(14, y, 101, y + 20, 0xFF2A2545);
                    g.fill(14, y, 16, y + 20, 0xFF8B6CFF);
                }
                g.renderItem(new ItemStack(tabIcons[i]), 20, y + 2);
                g.drawString(font, tabs[i], 42, y + 6, 0xFFDDDDDD);
            }
            g.drawString(font, tabs[tab], 114, 18, 0xFFFFFFFF);
            g.drawString(font, "X", r - 14, 18, 0xFFFFFFFF);
            if (tab == 1) {
                for (int i = 0; i < names.length; i++) {
                    int y = 34 + i * 24;
                    boolean hover = mx >= 112 && mx < r - 6 && my >= y && my < y + 22;
                    g.fill(112, y, r - 6, y + 22, hover ? 0xFF2C2C3A : 0xFF1C1C25);
                    g.renderItem(new ItemStack(icons[i]), 116, y + 3);
                    g.drawString(font, names[i], 138, y + 3, 0xFFFFFFFF);
                    g.drawString(font, info[i], 138, y + 13, 0xFF9090A0);
                    g.drawString(font, ">", r - 18, y + 7, 0xFF9090A0);
                }
            } else {
                g.drawString(font, tab == 0 ? "Soldan bir bolum sec." : "Yakinda...",
                    114, 40, 0xFF9090A0);
            }
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
            double x = e.x(), y = e.y();
            if (x >= width - 30 && y < 32) { onClose(); return true; }
            if (x >= 14 && x < 101 && y >= 34 && y < 34 + tabs.length * 22) {
                tab = (int) (y - 34) / 22;
                return true;
            }
            if (tab == 1 && x >= 112 && x < width - 16 && y >= 34 && y < 34 + names.length * 24) {
                String n = names[(int) (y - 34) / 24];
                boolean gun = n.equals("RailGun");
                minecraft.player.connection.sendCommand("give @s " + (gun ? "crossbow" : "fishing_rod")
                    + "[custom_name=\"" + n + "\",damage=" + (gun ? 464 : 63) + "]");
                onClose();
                return true;
            }
            return super.mouseClicked(e, dbl);
        }
    }
}
