package untitledsmp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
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
        Menu() { super(Component.literal("UnTitledSMP")); }

        @Override
        protected void init() {
            String[] names = {"Nuke Shot", "Stab Shot", "Wolf Rod", "Wither Shot",
                "Warden Rod", "RailGun", "Rain Rod"};
            for (int i = 0; i < names.length; i++) {
                String n = names[i];
                String item = n.equals("RailGun") ? "crossbow" : "fishing_rod";
                int damage = n.equals("RailGun") ? 464 : 63;
                addRenderableWidget(Button.builder(Component.literal(n), b -> {
                    minecraft.player.connection.sendCommand(
                        "give @s " + item + "[custom_name=\"" + n + "\",damage=" + damage + "]");
                    onClose();
                }).bounds(width / 2 - 155 + (i % 2) * 160, 30 + (i / 2) * 24, 150, 20).build());
            }
        }
    }
}
