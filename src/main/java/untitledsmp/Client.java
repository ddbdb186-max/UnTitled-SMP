package untitledsmp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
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
    static final String[] BOTS = {"FlameFrags", "Wemmbu", "SpokeIsHere", "ManePear",
        "ParrotX2", "Ashswagg", "PrinceZam", "Loppezz", "Arachn1d_", "eggchan",
        "Lomedy", "NotSkrilley"};
    static final String[] TRIMS = {"silence redstone", "silence amethyst", "ward diamond",
        "eye emerald", "vex gold", "flow lapis", "spire gold", "tide copper",
        "wild quartz", "bolt emerald", "rib amethyst", "sentry iron"};
    static int size = 100, wait = 0, pending = -1;

    static void sound(float pitch) {
        Minecraft.getInstance().getSoundManager()
            .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
    }

    static void equip(Minecraft mc, int b) {
        String bot = BOTS[b];
        String[] t = TRIMS[b].split(" ");
        String armor = "[trim={pattern:\"" + t[0] + "\",material:\"" + t[1]
            + "\"},enchantments={protection:4}]";
        String[] items = {
            "armor.head with netherite_helmet" + armor,
            "armor.chest with netherite_chestplate" + armor,
            "armor.legs with netherite_leggings" + armor,
            "armor.feet with netherite_boots" + armor,
            "weapon.mainhand with netherite_sword[enchantments={sharpness:5}]",
            "weapon.offhand with totem_of_undying",
            "hotbar.1 with mace[enchantments={density:5}]",
            "hotbar.2 with netherite_axe[enchantments={sharpness:5}]",
            "hotbar.3 with golden_apple 64",
            "hotbar.4 with ender_pearl 16",
            "hotbar.5 with totem_of_undying"};
        mc.player.connection.sendCommand("skin set mojang " + bot + " " + bot);
        for (String item : items)
            mc.player.connection.sendCommand(
                "item replace entity @e[name=" + bot + ",limit=1] " + item);
    }

    @Override
    public void onInitializeClient() {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.untitledsmp.menu", GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick())
                if (mc.player != null) { sound(1.6f); mc.setScreen(new Menu()); }
            if (pending >= 0 && mc.player != null && --wait <= 0) {
                equip(mc, pending);
                pending = -1;
            }
        });
    }

    static class Menu extends Screen {
        static final int W = 360, H = 210;
        final String[] tabs = {"Home", "Orbitals", "Kits", "Bots", "Teams", "Maps", "Settings"};
        final Item[] tabIcons = {Items.OAK_DOOR, Items.TNT, Items.DIAMOND_CHESTPLATE,
            Items.PLAYER_HEAD, Items.SHIELD, Items.FILLED_MAP, Items.COMPARATOR};
        final String[] names = {"Nuke Shot", "Stab Shot", "Wolf Rod", "Wither Shot",
            "Warden Rod", "RailGun", "Rain Rod"};
        final Item[] icons = {Items.TNT, Items.BEDROCK, Items.BONE, Items.WITHER_SKELETON_SKULL,
            Items.SCULK_SHRIEKER, Items.CROSSBOW, Items.WATER_BUCKET};
        final int[] sizes = {45, 50, 60, 65, 100};
        int tab = 1;
        final long opened = System.currentTimeMillis();
        long switched = opened;

        Menu() { super(Component.literal("UnTitledSMP")); }

        @Override
        public boolean isPauseScreen() { return false; }

        float scale() {
            return Math.max(0.1f,
                Math.min((width - 10f) / W, (height - 10f) / H) * size / 100f);
        }

        float ease(long start, int ms) {
            float t = Math.min(1f, (System.currentTimeMillis() - start) / (float) ms);
            return 1 - (1 - t) * (1 - t) * (1 - t);
        }

        void box(GuiGraphics g, int x, int y, int w, Item icon, String text, double mx, double my) {
            boolean hover = mx >= x && mx < x + w && my >= y && my < y + 22;
            int sx = x + (int) ((1 - ease(switched, 250)) * 40);
            g.fill(sx, y, sx + w, y + 22, hover ? 0xFF302A50 : 0xFF1C1C25);
            if (hover) g.fill(sx, y, sx + 2, y + 22, 0xFF8B6CFF);
            g.renderItem(new ItemStack(icon), sx + 5, y + 3);
            g.drawString(font, text, sx + 27, y + 7, hover ? 0xFFC9B8FF : 0xFFFFFFFF);
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            float s = scale() * (0.7f + 0.3f * ease(opened, 220));
            double mx = (mouseX - (width - W * s) / 2) / s;
            double my = (mouseY - (height - H * s) / 2) / s;
            g.pose().pushMatrix();
            g.pose().translate((width - W * s) / 2, (height - H * s) / 2);
            g.pose().scale(s, s);
            int pulse = (int) (40 * Math.sin(System.currentTimeMillis() / 500.0));
            int glow = 0xFF000000 | ((140 + pulse) << 16) | (100 << 8) | 255;
            g.fill(-2, -2, W + 2, H + 2, glow);
            g.fill(0, 0, W, H, 0xFF121217);
            g.fill(100, 0, 101, H, 0xFF2A2A35);
            g.drawString(font, "UnTitledSMP", 8, 10, glow);
            for (int i = 0; i < tabs.length; i++) {
                int y = 28 + i * 24;
                if (i == tab) g.fill(4, y, 96, y + 22, 0xFF2A2545);
                g.renderItem(new ItemStack(tabIcons[i]), 10, y + 3);
                g.drawString(font, tabs[i], 32, y + 7, 0xFFDDDDDD);
            }
            g.drawString(font, tabs[tab], 112, 10, 0xFFFFFFFF);
            g.drawString(font, "X", W - 16, 10, 0xFFFFFFFF);
            if (tab == 1) {
                for (int i = 0; i < names.length; i++)
                    box(g, 112, 32 + i * 24, 240, icons[i], names[i], mx, my);
            } else if (tab == 3) {
                for (int i = 0; i < BOTS.length; i++)
                    box(g, 112 + (i % 2) * 122, 32 + (i / 2) * 24, 118,
                        Items.PLAYER_HEAD, BOTS[i], mx, my);
            } else if (tab == 6) {
                for (int i = 0; i < sizes.length; i++)
                    box(g, 112, 32 + i * 24, 240, Items.PAPER, "Menu boyutu %" + sizes[i]
                        + (size == sizes[i] ? " (secili)" : ""), mx, my);
            } else {
                g.drawString(font, tab == 0 ? "Soldan bir bolum sec." : "Yakinda...",
                    112, 36, 0xFF9090A0);
            }
            g.pose().popMatrix();
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
            float s = scale();
            double x = (e.x() - (width - W * s) / 2) / s;
            double y = (e.y() - (height - H * s) / 2) / s;
            if (x >= W - 24 && x < W && y >= 0 && y < 26) { sound(0.8f); onClose(); return true; }
            if (x >= 4 && x < 96 && y >= 28 && y < 28 + tabs.length * 24) {
                tab = (int) (y - 28) / 24;
                switched = System.currentTimeMillis();
                sound(1.2f);
                return true;
            }
            if (x >= 112 && x < W - 8 && y >= 32 && minecraft.player != null) {
                int i = (int) (y - 32) / 24;
                if (tab == 6 && i < sizes.length) { size = sizes[i]; sound(1.4f); return true; }
                if (tab == 1 && i < names.length) {
                    boolean gun = names[i].equals("RailGun");
                    minecraft.player.connection.sendCommand("give @s "
                        + (gun ? "crossbow" : "fishing_rod") + "[custom_name=\"" + names[i]
                        + "\",damage=" + (gun ? 464 : 63) + "]");
                    sound(2f);
                    onClose();
                    return true;
                }
                int b = i * 2 + (x >= 234 ? 1 : 0);
                if (tab == 3 && b < BOTS.length) {
                    minecraft.player.connection.sendCommand("vexbot spawn " + BOTS[b]);
                    pending = b;
                    wait = 40;
                    sound(2f);
                    onClose();
                    return true;
                }
            }
            return super.mouseClicked(e, dbl);
        }
    }
}
