package untitledsmp;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class Mod implements ModInitializer {
    static final Set<String> NAMES = Set.of("Nuke Shot", "Stab Shot", "Wolf Rod",
        "Wither Shot", "Warden Rod", "RailGun", "Rain Rod");
    record Task(int time, ServerLevel world, String cmd) {}
    static final List<Task> TASKS = new ArrayList<>();

    static void run(ServerLevel w, String format, Object... args) {
        MinecraftServer s = w.getServer();
        s.getCommands().performPrefixedCommand(
            s.createCommandSourceStack().withLevel(w).withSuppressedOutput(),
            String.format(Locale.ROOT, format, args));
    }

    @Override
    public void onInitialize() {
        Identifier id = Identifier.fromNamespaceAndPath("untitledsmp", "required");
        Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (Task t : new ArrayList<>(TASKS))
                if (server.getTickCount() >= t.time()) {
                    run(t.world(), t.cmd());
                    TASKS.remove(t);
                }
        });

        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            String name = stack.getHoverName().getString();
            if (!NAMES.contains(name)) return InteractionResult.PASS;
            if (level instanceof ServerLevel world) {
                fire(world, player, name);
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        });
    }

    static void fire(ServerLevel w, Player p, String name) {
        Vec3 t = p.pick(200, 1.0f, false).getLocation();
        Random r = new Random();
        switch (name) {
            case "Nuke Shot" -> {
                run(w, "summon tnt %f %f %f {fuse:90}", t.x, t.y + 50, t.z);
                for (int ring = 1; ring <= 14; ring++) {
                    double radius = ring <= 4 ? ring * 1.5 : 6 + (ring - 4) * 3.5;
                    int count = ring <= 4 ? ring * 10 : 40;
                    for (int i = 0; i < count; i++) {
                        double a = 2 * Math.PI * i / count;
                        run(w, "summon tnt %f %f %f {fuse:90}",
                            t.x + Math.cos(a) * radius, t.y + 50, t.z + Math.sin(a) * radius);
                    }
                }
            }
            case "Stab Shot" -> {
                for (double y = t.y; y > -64; y -= 3)
                    run(w, "summon tnt %f %f %f {fuse:20,NoGravity:1b}", t.x, y, t.z);
            }
            case "Wolf Rod" -> {
                UUID u = p.getUUID();
                long hi = u.getMostSignificantBits(), lo = u.getLeastSignificantBits();
                String tag = "ut_wolf_" + r.nextInt(1000000);
                for (int i = 0; i < 20; i++)
                    run(w, "summon wolf %f %f %f {Tags:[\"%s\"],Owner:[I;%d,%d,%d,%d],"
                        + "active_effects:[{id:\"minecraft:speed\",duration:2400,amplifier:1},"
                        + "{id:\"minecraft:strength\",duration:2400,amplifier:1}]}",
                        p.getX(), p.getY(), p.getZ(), tag,
                        (int) (hi >> 32), (int) hi, (int) (lo >> 32), (int) lo);
                TASKS.add(new Task(w.getServer().getTickCount() + 2400, w, "kill @e[tag=" + tag + "]"));
            }
            case "Wither Shot" -> {
                for (int i = 0; i < 40; i++)
                    run(w, "summon wither_skull %f %f %f {dangerous:1b,Motion:[0.0,-1.5,0.0]}",
                        t.x + r.nextInt(17) - 8, t.y + 30 + r.nextInt(15), t.z + r.nextInt(17) - 8);
            }
            case "Warden Rod" -> {
                for (int i = 0; i < 10; i++)
                    run(w, "summon warden %f %f %f {PersistenceRequired:1b}",
                        t.x + r.nextInt(11) - 5, t.y + 2, t.z + r.nextInt(11) - 5);
            }
            case "RailGun" -> {
                Vec3 d = p.getLookAngle();
                for (int i = 0; i < 100; i++)
                    run(w, "summon arrow %f %f %f {Motion:[%f,%f,%f],damage:100.0d,pickup:0b}",
                        p.getX() + d.x * 2, p.getEyeY() + d.y * 2, p.getZ() + d.z * 2,
                        d.x * 4 + r.nextGaussian() * 0.05,
                        d.y * 4 + r.nextGaussian() * 0.05,
                        d.z * 4 + r.nextGaussian() * 0.05);
            }
            case "Rain Rod" -> run(w, "weather rain 180s");
        }
    }
}
