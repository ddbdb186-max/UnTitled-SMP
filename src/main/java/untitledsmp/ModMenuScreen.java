package untitledsmp;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

public class ModMenuScreen extends Screen {
    private enum Tab {
        RODS("Silah & Çubuklar"),
        BOTS("Botlar & Kitler"),
        NULL_SCENE("Null Sahnesi"),
        WORLD("Dünya & Ayarlar");

        final String label;
        Tab(String label) { this.label = label; }
    }

    private Tab currentTab = Tab.RODS;

    public ModMenuScreen() {
        super(Component.literal("Unstable SMP Control Menu"));
    }

    @Override
    protected void init() {
        clearWidgets();

        int tabW = 92;
        int gap = 4;
        int totalTabsW = Tab.values().length * tabW + (Tab.values().length - 1) * gap;
        int startX = (this.width - totalTabsW) / 2;
        int tabY = 18;

        for (int i = 0; i < Tab.values().length; i++) {
            Tab t = Tab.values()[i];
            int bx = startX + i * (tabW + gap);
            Button tabBtn = Button.builder(Component.literal(t.label), btn -> {
                currentTab = t;
                init();
            }).bounds(bx, tabY, tabW, 20).build();
            tabBtn.active = (currentTab != t);
            addRenderableWidget(tabBtn);
        }

        int contentTop = 48;
        int colW = 140;
        int colGap = 10;
        int leftCol = this.width / 2 - colW - colGap / 2;
        int rightCol = this.width / 2 + colGap / 2;

        switch (currentTab) {
            case RODS -> buildRodsTab(contentTop, leftCol, rightCol, colW);
            case BOTS -> buildBotsTab(contentTop, leftCol, rightCol, colW);
            case NULL_SCENE -> buildNullTab(contentTop, leftCol, rightCol, colW);
            case WORLD -> buildWorldTab(contentTop, leftCol, rightCol, colW);
        }

        addRenderableWidget(Button.builder(Component.literal("Kapat"), btn -> onClose())
            .bounds(this.width / 2 - 50, this.height - 28, 100, 20).build());
    }

    private void buildRodsTab(int top, int leftX, int rightX, int w) {
        List<String> items = List.of(
            "Nuke Shot", "Stab Shot", "Wolf Rod", "Wither Shot",
            "Warden Rod", "Null Rod", "Null Ender Pearl Rod", "Rain Rod", "RailGun"
        );
        for (int i = 0; i < items.size(); i++) {
            String name = items.get(i);
            int y = top + (i / 2) * 26;
            int x = (i % 2 == 0) ? leftX : rightX;

            addRenderableWidget(Button.builder(Component.literal("Tetik: " + name), btn -> withServerPlayer((lvl, p) ->
                Mod.triggerRodFromMenu(lvl, p, name))).bounds(x, y, w, 20).build());

            int giveX = (i % 2 == 0) ? rightX : leftX;
            if (i % 2 == 1 || i == items.size() - 1) {
                int gy = (i % 2 == 1) ? y : y + 26;
                addRenderableWidget(Button.builder(Component.literal("Al: " + name), btn -> withServerPlayer((lvl, p) ->
                    Mod.giveRodItem(p, name))).bounds(giveX, gy, w, 20).build());
            }
        }
    }

    private void buildBotsTab(int top, int leftX, int rightX, int w) {
        List<String> bots = List.of(
            "FlameFrags", "Wemmbu", "SpokeIsHere", "ManePear",
            "ParrotX2", "Ashswagg", "PrinceZam", "Arachn1d_", "eggchan"
        );
        for (int i = 0; i < bots.size(); i++) {
            String bot = bots.get(i);
            int y = top + (i / 2) * 24;
            int x = (i % 2 == 0) ? leftX : rightX;
            addRenderableWidget(Button.builder(Component.literal("Spawn + Kit: " + bot), btn ->
                withServerPlayer((lvl, p) -> Mod.spawnBotFromMenu(lvl, p, bot)))
                .bounds(x, y, w, 20).build());
        }

        int extraY = top + ((bots.size() + 1) / 2) * 24 + 6;
        addRenderableWidget(Button.builder(Component.literal("Üçlü Ekip (Flame/Wemmbu/Mane)"), btn ->
            withServerPlayer((lvl, p) -> {
                Mod.spawnBotFromMenu(lvl, p, "FlameFrags");
                Mod.spawnBotFromMenu(lvl, p, "Wemmbu");
                Mod.spawnBotFromMenu(lvl, p, "ManePear");
            })).bounds(leftX, extraY, w * 2 + 10, 20).build());
    }

    private void buildNullTab(int top, int leftX, int rightX, int w) {
        addRenderableWidget(Button.builder(Component.literal("Null Commander Sahnesi"), btn ->
            withServerPlayer((lvl, p) -> Mod.triggerRodFromMenu(lvl, p, "Null Rod")))
            .bounds(leftX, top, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Null Pearl Cannon At"), btn ->
            withServerPlayer((lvl, p) -> Mod.triggerRodFromMenu(lvl, p, "Null Ender Pearl Rod")))
            .bounds(rightX, top, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Null Bot Sayısı -"), btn -> {
            Mod.nullBotCount = Math.max(1, Mod.nullBotCount - 1);
            init();
        }).bounds(leftX, top + 28, w / 2 - 2, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Null Bot Sayısı +"), btn -> {
            Mod.nullBotCount = Math.min(20, Mod.nullBotCount + 1);
            init();
        }).bounds(leftX + w / 2 + 2, top + 28, w / 2 - 2, 20).build());

        addRenderableWidget(Button.builder(Component.literal("TeamJoin Null"), btn ->
            withServerPlayer((lvl, p) -> Mod.run(lvl, "execute as %s run vexbot teamjoin null", p.getName().getString())))
            .bounds(rightX, top + 28, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Bekleyen Görevleri Temizle"), btn ->
            Mod.clearPendingTasks()).bounds(leftX, top + 56, w * 2 + 10, 20).build());
    }

    private void buildWorldTab(int top, int leftX, int rightX, int w) {
        addRenderableWidget(Button.builder(Component.literal("Warden Sayısı -"), btn -> {
            Mod.wardenCount = Math.max(1, Mod.wardenCount - 1);
            init();
        }).bounds(leftX, top, w / 2 - 2, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Warden Sayısı +"), btn -> {
            Mod.wardenCount = Math.min(15, Mod.wardenCount + 1);
            init();
        }).bounds(leftX + w / 2 + 2, top, w / 2 - 2, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Hava: Güneşli"), btn ->
            withServerPlayer((lvl, p) -> Mod.run(lvl, "weather clear"))).bounds(rightX, top, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Hava: Yağmur"), btn ->
            withServerPlayer((lvl, p) -> Mod.run(lvl, "weather rain 180s"))).bounds(leftX, top + 28, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Hava: Fırtına"), btn ->
            withServerPlayer((lvl, p) -> Mod.run(lvl, "weather thunder 180s"))).bounds(rightX, top + 28, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Zaman: Gündüz"), btn ->
            withServerPlayer((lvl, p) -> Mod.run(lvl, "time set day"))).bounds(leftX, top + 56, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Zaman: Gece"), btn ->
            withServerPlayer((lvl, p) -> Mod.run(lvl, "time set night"))).bounds(rightX, top + 56, w, 20).build());
    }

    private void withServerPlayer(PlayerAction action) {
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.getSingleplayerServer() == null) return;
        var server = this.minecraft.getSingleplayerServer();
        var clientPlayer = this.minecraft.player;
        server.execute(() -> {
            Player sp = server.getPlayerList().getPlayer(clientPlayer.getUUID());
            if (sp != null && sp.level() instanceof ServerLevel sl) {
                action.run(sl, sp);
            }
        });
    }

    @FunctionalInterface
    private interface PlayerAction {
        void run(ServerLevel level, Player player);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 6, 0xFFFFFF);
        if (currentTab == Tab.NULL_SCENE) {
            graphics.drawString(this.font, "Aktif Null Bot Sayısı: " + Mod.nullBotCount,
                this.width / 2 - 145, 134, 0xA0A0FF);
        } else if (currentTab == Tab.WORLD) {
            graphics.drawString(this.font, "Aktif Warden Sayısı: " + Mod.wardenCount,
                this.width / 2 - 145, 134, 0xA0FFA0);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
