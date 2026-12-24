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
            addRenderableWidget(Button.builder(Component.literal("Orbitals: Nuke Shot"), b -> {
                minecraft.player.connection.sendCommand(
                    "give @s fishing_rod[custom_name=\"Nuke Shot\",damage=63]");
                onClose();
            }).bounds(width / 2 - 100, height / 2 - 10, 200, 20).build());
        }
    }
}
