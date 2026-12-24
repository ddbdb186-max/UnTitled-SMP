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
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class Mod implements ModInitializer {
    static final Set<String> RODS = Set.of("Nuke Shot", "Stab Shot", "Wolf Rod",
        "Wither Shot", "Warden Rod", "Rain Rod");
    record Task(int time, ServerLevel world, String cmd) {}
    static final List<Task> TASKS = new ArrayList<>();

    static void run(ServerLevel w, String format, Object... args) {
        MinecraftServer s = w.getServer();
        s.getCommands().performPrefixedCommand(
            s.createCommandSourceStack().withLevel(w).withSuppressedOutput(),
            String.format(Locale.ROOT, format, args));
    }

    static void later(ServerLevel w, int ticks, String format, Object... args) {
        TASKS.add(new Task(w.getServer().getTickCount() + ticks, w,
            String.format(Locale.ROOT, format, args)));
    }

    @Override
    public void onInitialize() {
        Identifier id = Identifier.fromNamespaceAndPath("untitledsmp", "required");
        Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (Task t : new ArrayList<>(TASKS))
                if (server.getTickCount() >= t.time()) {
                    run(t.world(), "%s", t.cmd());
                    TASKS.remove(t);
                }
        });

        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            String name = stack.getHoverName().getString();
            boolean rod = stack.is(Items.FISHING_ROD) && RODS.contains(name)
                && player.fishing != null;
            boolean gun = stack.is(Items.CROSSBOW) && name.equals("RailGun")
                && CrossbowItem.isCharged(stack);
            if (!rod && !gun) return InteractionResult.PASS;
            if (level instanceof ServerLevel world) {
                if (rod) player.fishing.discard();
                fire(world, player, name);
                run(world, "playsound minecraft:entity.item.break player @a %f %f %f",
                    player.getX(), player.getY(), player.getZ());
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
                // 1 saniye sonra cik ve aninda patla
                for (double y = t.y; y > -64; y -= 3)
                    later(w, 20, "summon tnt %f %f %f {fuse:0,NoGravity:1b}", t.x, y, t.z);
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
                later(w, 2400, "kill @e[tag=%s]", tag);
            }
            case "Wither Shot" -> {
                for (int ring = 1; ring <= 9; ring++) {
                    double radius = ring * 1.8;
                    int count = 6 + ring * 4;
                    for (int i = 0; i < count; i++) {
                        double a = 2 * Math.PI * i / count;
                        double zig = i % 2 == 0 ? 0.8 : -0.8;
                        later(w, ring * 5, "summon wither_skull %f %f %f "
                            + "{dangerous:1b,Motion:[0.0,-0.6,0.0],acceleration_power:0.05d}",
                            t.x + Math.cos(a) * (radius + zig), t.y + 40 + zig,
                            t.z + Math.sin(a) * (radius + zig));
                    }
                }
            }
            case "Warden Rod" -> {
                for (int i = 0; i < 10; i++) {
                    double a = 2 * Math.PI * i / 10;
                    run(w, "summon warden %f %f %f {PersistenceRequired:1b}",
                        t.x + Math.cos(a) * 4, t.y + 12, t.z + Math.sin(a) * 4);
                }
            }
            case "RailGun" -> {
                Vec3 d = p.getLookAngle();
                String tag = "ut_arrow_" + r.nextInt(1000000);
                for (int i = 0; i < 100; i++)
                    run(w, "summon arrow %f %f %f {Tags:[\"%s\"],Motion:[%f,%f,%f],damage:100.0d,pickup:0b}",
                        p.getX() + d.x * 2, p.getEyeY() + d.y * 2, p.getZ() + d.z * 2, tag,
                        d.x * 4 + r.nextGaussian() * 0.05,
                        d.y * 4 + r.nextGaussian() * 0.05,
                        d.z * 4 + r.nextGaussian() * 0.05);
                later(w, 100, "kill @e[tag=%s]", tag);
            }
            case "Rain Rod" -> run(w, "weather rain 180s");
        }
    }
}
