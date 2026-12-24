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
        static final int W = 360, H = 236;
        final String[] tabs = {"Home", "Orbitals", "Kits", "Bots", "Teams", "Maps", "Settings"};
        final String[] tabSubtitles = {
            "Unstable SMP kontrol merkezi, hizli aksiyonlar ve durum ozeti.",
            "Olta ve enerji silahlarini ver: patlama, isinlanma ve alan etkileri.",
            "VexBot kitlerini aninda ver ve ozel ekipmanlari test et.",
            "Oyuncu botlarini cagir, trimlerini ve loadoutlarini kontrol et.",
            "Takim islemleri ve Null / SMP koordinasyonu.",
            "Ozel arenalar ve harita tetikleyicileri.",
            "Arayuz olcegi ve bot sayisi ayarlari."
        };
        final String[] homeActions = {
            "2v1000 Map Baslat",
            "Null Rod Al",
            "RailGun Al",
            "Null Pearl Cannon",
            "Wemmbu Spawnla",
            "eggchan Spawnla",
            "Ayarlara Git"
        };
        final Item[] homeIcons = {
            Items.MAP, Items.FISHING_ROD, Items.CROSSBOW, Items.ENDER_PEARL,
            Items.PLAYER_HEAD, Items.PLAYER_HEAD, Items.COMPARATOR
        };
        final String[] names = {
            "Nuke Shot", "Stab Shot", "Wolf Rod", "Wither Shot",
            "Warden Rod", "RailGun", "Rain Rod", "Null Rod", "Null Ender Pearl Rod"
        };
        final Item[] icons = {
            Items.TNT, Items.BEDROCK, Items.BONE, Items.WITHER_SKELETON_SKULL,
            Items.SCULK_SHRIEKER, Items.CROSSBOW, Items.WATER_BUCKET, Items.ENDER_PEARL, Items.ENDER_PEARL
        };
        final String[] vexbotKits = {
            "db_flamefrags",
            "db_wemmbu",
            "db_wemmbu_old",
            "db_wemmbu_boosfercrew",
            "db_wemmbu_invisibleknight",
            "db_wemmbu_2v1000",
            "db_flamefrags_spearcart",
            "db_flamefrags_post_mafia",
            "db_flamefrags_postmafia",
            "db_flamefrags_mace",
            "db_flamefrags_mafia",
            "db_flamefrags_mesa",
            "db_wemmbu_mesa",
            "db_project01",
            "db_project02",
            "db_flamefrags_g0dofwar"
        };
        final String[] maps = {
            "2v1000"
        };
        final String[] bots = {
            "FlameFrags", "Wemmbu", "SpokeIsHere", "ManePear", "ParrotX2",
            "Ashswagg", "PrinceZam", "Loppezz", "Arachn1d_", "eggchan", "Lomedy", "NotSkrilley"
        };
        final int[] sizes = {45, 50, 60, 65, 100};
        final int[] nullCounts = {5, 10};
        final int[] wardenCounts = {3, 6, 10};
        int tab = 0;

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

        void giveRod(String itemName) {
            if (minecraft == null || minecraft.player == null) return;
            minecraft.player.connection.sendCommand(
                "give @s fishing_rod[custom_name=\"" + itemName + "\",damage=0]");
        }

        void giveRailGun() {
            if (minecraft == null || minecraft.player == null) return;
            minecraft.player.connection.sendCommand(
                "give @s crossbow[custom_name=\"RailGun\",max_damage=1,damage=0,charged_projectiles=[{id:\"minecraft:arrow\",count:1}]]");
        }

        void start2v1000() {
            if (minecraft == null || minecraft.player == null) return;
            String playerName = minecraft.player.getName().getString();
            minecraft.player.connection.sendCommand(
                "execute as " + playerName + " at @s run vexbot 2v1000");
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
            g.fill(0, 0, 100, H, 0xFF171620);
            g.drawString(font, "UnTitledSMP", 8, 10, 0xFF8B6CFF);
            for (int i = 0; i < tabs.length; i++) {
                int y = 28 + i * 24;
                if (i == tab) g.fill(4, y, 96, y + 22, 0xFF2A2545);
                g.drawString(font, tabs[i], 12, y + 7, i == tab ? 0xFFFFFFFF : 0xFFDDDDDD);
            }
            g.drawString(font, tabs[tab], 112, 8, 0xFFFFFFFF);
            g.drawString(font, tabSubtitles[tab], 112, 19, 0xFF9A98B0);
            g.drawString(font, "X", W - 16, 10, 0xFFFFFFFF);
            if (tab == 0) {
                g.fill(112, 30, 352, 54, 0xFF1A1926);
                g.drawString(font, "Null Bot: " + Mod.nullBotCount + "  |  Warden: " + Mod.wardenCount + "  |  Boyut: %" + size,
                    118, 38, 0xFFC8BEFF);
                for (int i = 0; i < homeActions.length; i++) {
                    int y = 58 + i * 24;
                    box(g, 112, y, 240, homeIcons[i], homeActions[i], mx, my);
                }
            } else if (tab == 1) {
                for (int i = 0; i < names.length; i++)
                    box(g, 112, 32 + i * 21, 240, icons[i], names[i], mx, my);
            } else if (tab == 2) {
                for (int i = 0; i < vexbotKits.length; i++) {
                    int col = i % 2;
                    int row = i / 2;
                    box(g, 112 + col * 122, 32 + row * 24, 118, Items.CHEST, vexbotKits[i], mx, my);
                }
            } else if (tab == 3) {
                for (int i = 0; i < bots.length; i++)
                    box(g, 112 + (i % 2) * 122, 32 + (i / 2) * 24, 118,
                        Items.PLAYER_HEAD, bots[i], mx, my);
            } else if (tab == 5) {
                for (int i = 0; i < maps.length; i++)
                    box(g, 112, 32 + i * 24, 240, Items.MAP, maps[i], mx, my);
            } else if (tab == 6) {
                for (int i = 0; i < sizes.length; i++)
                    box(g, 112, 32 + i * 20, 118, Items.PAPER, "Boyut %" + sizes[i], mx, my);
                for (int i = 0; i < nullCounts.length; i++)
                    box(g, 234, 32 + i * 20, 118, Items.ENDER_PEARL, "Null: " + nullCounts[i]
                        + (Mod.nullBotCount == nullCounts[i] ? " *" : ""), mx, my);
                for (int i = 0; i < wardenCounts.length; i++)
                    box(g, 234, 74 + i * 20, 118, Items.SCULK_SHRIEKER, "Warden: " + wardenCounts[i]
                        + (Mod.wardenCount == wardenCounts[i] ? " *" : ""), mx, my);
            } else {
                g.drawString(font, "Yakinda...", 112, 36, 0xFF9090A0);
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
                String playerName = minecraft.player.getName().getString();
                if (tab == 0 && y >= 58) {
                    int i = (int) (y - 58) / 24;
                    if (i >= 0 && i < homeActions.length) {
                        switch (i) {
                            case 0 -> { start2v1000(); onClose(); }
                            case 1 -> { giveRod("Null Rod"); onClose(); }
                            case 2 -> { giveRailGun(); onClose(); }
                            case 3 -> {
                                minecraft.player.connection.sendCommand("vexbot null pearlcannon");
                                onClose();
                            }
                            case 4 -> {
                                minecraft.player.connection.sendCommand("vexbot spawn Wemmbu");
                                onClose();
                            }
                            case 5 -> {
                                minecraft.player.connection.sendCommand("vexbot spawn eggchan");
                                onClose();
                            }
                            case 6 -> tab = 6;
                        }
                    }
                } else if (tab == 1) {
                    int i = (int) (y - 32) / 21;
                    if (i >= 0 && i < names.length) {
                        String itemName = names[i];
                        if (itemName.equals("Null Ender Pearl Rod")) {
                            giveRod(itemName);
                            minecraft.player.connection.sendCommand("vexbot null pearlcannon");
                        } else if (itemName.equals("RailGun")) {
                            giveRailGun();
                        } else {
                            giveRod(itemName);
                        }
                        onClose();
                    }
                } else if (tab == 2) {
                    int row = (int) (y - 32) / 24;
                    int col = x >= 234 ? 1 : 0;
                    int idx = row * 2 + col;
                    if (row >= 0 && idx >= 0 && idx < vexbotKits.length) {
                        minecraft.player.connection.sendCommand(
                            "vexbot givekit " + vexbotKits[idx] + " " + playerName);
                        onClose();
                    }
                } else if (tab == 3) {
                    int row = (int) (y - 32) / 24;
                    int col = x >= 234 ? 1 : 0;
                    int idx = row * 2 + col;
                    if (row >= 0 && idx >= 0 && idx < bots.length) {
                        minecraft.player.connection.sendCommand("vexbot spawn " + bots[idx]);
                        onClose();
                    }
                } else if (tab == 5) {
                    int i = (int) (y - 32) / 24;
                    if (i == 0) {
                        start2v1000();
                        onClose();
                    }
                } else if (tab == 6) {
                    if (x < 230) {
                        int i = (int) (y - 32) / 20;
                        if (i >= 0 && i < sizes.length) size = sizes[i];
                    } else {
                        if (y < 72) {
                            int i = (int) (y - 32) / 20;
                            if (i >= 0 && i < nullCounts.length) Mod.nullBotCount = nullCounts[i];
                        } else {
                            int i = (int) (y - 74) / 20;
                            if (i >= 0 && i < wardenCounts.length) Mod.wardenCount = wardenCounts[i];
                        }
                    }
                }
                done();
                return true;
            }
            return super.mouseClicked(e, dbl);
        }
    }
}
