package untitledsmp;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class Mod implements ModInitializer {
    @Override
    public void onInitialize() {
        Identifier id = Identifier.fromNamespaceAndPath("untitledsmp", "required");
        Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));

        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(Items.FISHING_ROD) || !stack.getHoverName().getString().equals("Nuke Shot"))
                return InteractionResult.PASS;
            if (level instanceof ServerLevel world) {
                Vec3 target = player.pick(200, 1.0f, false).getLocation();
                for (int ring = 0; ring <= 5; ring++) {
                    int count = Math.max(1, ring * 6);
                    for (int i = 0; i < count; i++) {
                        double a = 2 * Math.PI * i / count;
                        PrimedTnt tnt = new PrimedTnt(world,
                            target.x + Math.cos(a) * ring * 4, target.y + 40,
                            target.z + Math.sin(a) * ring * 4, player);
                        tnt.setDeltaMovement(Vec3.ZERO);
                        tnt.setFuse(70);
                        world.addFreshEntity(tnt);
                    }
                }
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        });
    }
}
