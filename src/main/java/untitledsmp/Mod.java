package untitledsmp;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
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
    static final Set<String> RODS = Set.of(
        "Nuke Shot", "Stab Shot", "Wolf Rod", "Wither Shot",
        "Warden Rod", "Rain Rod", "Null Rod"
    );

    static final Set<String> BOTS = Set.of(
        "FlameFrags", "Wemmbu", "SpokeIsHere", "ManePear",
        "ParrotX2", "Ashswagg", "PrinceZam", "Loppezz",
        "Arachn1d_", "eggchan", "Lomedy", "NotSkrilley"
    );

    static final Map<String, String[]> TRIMS = Map.ofEntries(
        Map.entry("FlameFrags", new String[]{"rib redstone", "rib redstone", "rib gold", "silence gold"}),
        Map.entry("Wemmbu", new String[]{"tide diamond", "raiser amethyst", "raiser amethyst", "raiser amethyst"}),
        Map.entry("SpokeIsHere", new String[]{"rib netherite", "rib redstone", "rib netherite", "rib netherite"}),
        Map.entry("ManePear", new String[]{"sentry gold", "sentry gold", "ward emerald", "ward emerald"}),
        Map.entry("eggchan", new String[]{"spire amethyst", "spire amethyst", "silence amethyst", "silence amethyst"}),
        Map.entry("ParrotX2", new String[]{"coast emerald", "coast emerald", "tide diamond", "tide diamond"}),
        Map.entry("PrinceZam", new String[]{"wild gold", "wild gold", "sentry gold", "sentry gold"}),
        Map.entry("Ashswagg", new String[]{"vex redstone", "vex redstone", "rib redstone", "rib redstone"})
    );

    static final String[] ARMOR = {
        "head with netherite_helmet",
        "chest with netherite_chestplate",
        "legs with netherite_leggings",
        "feet with netherite_boots"
    };

    record Task(int time, ServerLevel world, String cmd) {}

    static final List<Task> TASKS = new ArrayList<>();
    static final int MAX_PENDING_TASKS = 400; // 2 GB RAM icin kuyruk siniri

    static void run(ServerLevel w, String format, Object... args) {
        MinecraftServer s = w.getServer();
        s.getCommands().performPrefixedCommand(
            s.createCommandSourceStack().withLevel(w).withSuppressedOutput(),
            String.format(Locale.ROOT, format, args)
        );
    }

    static void later(ServerLevel w, int ticks, String format, Object... args) {
        if (TASKS.size() >= MAX_PENDING_TASKS) return;
        TASKS.add(new Task(
            w.getServer().getTickCount() + Math.max(0, ticks),
            w,
            String.format(Locale.ROOT, format, args)
        ));
    }

    static void kit(ServerLevel w, String bot) {
        String[] trim = TRIMS.getOrDefault(bot, new String[4]);
        for (int i = 0; i < 4; i++) {
            String data = "enchantments={protection:4,unbreaking:3}";
            if (trim[i] != null) {
                String[] s = trim[i].split(" ");
                data += ",trim={pattern:\"" + s[0] + "\",material:\"" + s[1] + "\"}";
            }
            later(w, 40, "item replace entity @e[name=%s,limit=1] armor.%s[%s]", bot, ARMOR[i], data);
        }

        switch (bot) {
            case "FlameFrags" -> {
                // Carbonizer (Netherite Spear + Lunge III + diger buyuler)
                later(w, 44, "item replace entity @e[name=%s,limit=1] weapon.mainhand with netherite_spear"
                    + "[custom_name=\"Carbonizer\",enchantments={lunge:3,sharpness:5,fire_aspect:2,knockback:2,looting:3,unbreaking:3,mending:1}]", bot);
                // Fragger ve The Flame (kiliclar)
                later(w, 46, "item replace entity @e[name=%s,limit=1] inventory.1 with netherite_sword"
                    + "[custom_name=\"Fragger\",enchantments={sharpness:5,fire_aspect:2,sweeping_edge:3,unbreaking:3,mending:1}]", bot);
                later(w, 48, "item replace entity @e[name=%s,limit=1] inventory.2 with netherite_sword"
                    + "[custom_name=\"The Flame\",enchantments={sharpness:5,fire_aspect:2,looting:3,unbreaking:3,mending:1}]", bot);
                // FlameFrags bannerli kalkan (offhand)
                later(w, 50, "item replace entity @e[name=%s,limit=1] weapon.offhand with shield"
                    + "[custom_name=\"Flame Shield\",banner_patterns=["
                    + "{pattern:\"flower\",color:\"yellow\"},"
                    + "{pattern:\"rhombus\",color:\"black\"},"
                    + "{pattern:\"gradient_up\",color:\"red\"},"
                    + "{pattern:\"small_stripes\",color:\"yellow\"}],"
                    + "enchantments={unbreaking:3,mending:1}]", bot);
            }
            case "Wemmbu" -> {
                // Elytra yok; Gambit (breach yok: density 5, mending 1, fire_aspect 2, unbreaking 3, wind_burst 2)
                later(w, 44, "item replace entity @e[name=%s,limit=1] weapon.mainhand with mace"
                    + "[custom_name=\"Gambit\",enchantments={density:5,mending:1,fire_aspect:2,unbreaking:3,wind_burst:2}]", bot);
                // Crucible (wind_burst olmadan breach + diger buyuler)
                later(w, 46, "item replace entity @e[name=%s,limit=1] inventory.1 with mace"
                    + "[custom_name=\"Crucible\",enchantments={breach:4,density:5,unbreaking:3,fire_aspect:2,mending:1}]", bot);
                // Wemmbu bannerli kalkan (offhand)
                later(w, 48, "item replace entity @e[name=%s,limit=1] weapon.offhand with shield"
                    + "[custom_name=\"Wemmbu Shield\",banner_patterns=["
                    + "{pattern:\"half_horizontal\",color:\"purple\"},"
                    + "{pattern:\"piglin\",color:\"black\"}],"
                    + "enchantments={unbreaking:3,mending:1}]", bot);
            }
            case "SpokeIsHere" -> {
                later(w, 44, "execute as @e[name=%s,limit=1] run vexbot null totemofnull", bot);
                later(w, 46, "item replace entity @e[name=%s,limit=1] weapon.offhand with "
                    + "totem_of_undying[custom_name=\"Totem of Null\",enchantment_glint_override=true]", bot);
                later(w, 48, "item replace entity @e[name=%s,limit=1] weapon.mainhand with netherite_sword"
                    + "[custom_name=\"Spoke Blade\",enchantments={sharpness:5,fire_aspect:2,unbreaking:3,mending:1}]", bot);
                later(w, 50, "item replace entity @e[name=%s,limit=1] inventory.1 with shield"
                    + "[custom_name=\"Spoke Shield\",banner_patterns=["
                    + "{pattern:\"gradient_up\",color:\"lime\"},"
                    + "{pattern:\"gradient_up\",color:\"light_blue\"},"
                    + "{pattern:\"gradient_up\",color:\"yellow\"},"
                    + "{pattern:\"gradient_up\",color:\"red\"},"
                    + "{pattern:\"stripe_center\",color:\"white\"}],"
                    + "enchantments={unbreaking:3,mending:1}]", bot);
            }
            case "ManePear" -> {
                later(w, 44, "item replace entity @e[name=%s,limit=1] weapon.mainhand with trident"
                    + "[custom_name=\"Mane Spear\",enchantments={sharpness:5,loyalty:3,unbreaking:3,mending:1}]", bot);
                later(w, 46, "item replace entity @e[name=%s,limit=1] inventory.1 with netherite_sword"
                    + "[custom_name=\"Speed Blade\",enchantments={sharpness:5,fire_aspect:2,sweeping_edge:3,unbreaking:3}]", bot);
            }
            case "eggchan" -> {
                later(w, 44, "item replace entity @e[name=%s,limit=1] weapon.mainhand with netherite_sword"
                    + "[custom_name=\"Eggchan Blade\",enchantments={sharpness:5,fire_aspect:2,unbreaking:3,mending:1}]", bot);
                later(w, 46, "item replace entity @e[name=%s,limit=1] weapon.offhand with writable_book"
                    + "[custom_name=\"Eggchan Codex\",enchantment_glint_override=true]", bot);
            }
            case "ParrotX2" -> later(w, 44, "item replace entity @e[name=%s,limit=1] weapon.mainhand with netherite_sword"
                + "[custom_name=\"Farlands Edge\",enchantments={sharpness:5,unbreaking:3,mending:1}]", bot);
            case "PrinceZam" -> later(w, 44, "item replace entity @e[name=%s,limit=1] weapon.mainhand with netherite_axe"
                + "[custom_name=\"Zam Axe\",enchantments={sharpness:5,efficiency:5,unbreaking:3,mending:1}]", bot);
            case "Ashswagg" -> later(w, 44, "item replace entity @e[name=%s,limit=1] weapon.mainhand with netherite_sword"
                + "[custom_name=\"Ash Blade\",enchantments={sharpness:5,fire_aspect:2,unbreaking:3}]", bot);
        }
    }

    @Override
    public void onInitialize() {
        Identifier id = Identifier.fromNamespaceAndPath("untitledsmp", "required");
        Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));

        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            String n = entity.getName().getString();
            if (BOTS.contains(n)) kit(world, n);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (TASKS.isEmpty()) return;
            int now = server.getTickCount();
            Iterator<Task> it = TASKS.iterator();
            while (it.hasNext()) {
                Task t = it.next();
                if (now >= t.time()) {
                    run(t.world(), "%s", t.cmd());
                    it.remove();
                }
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
                run(w, "summon tnt %f %f %f {fuse:90}", t.x, t.y + 45, t.z);
                for (int ring = 1; ring <= 8; ring++) {
                    double radius = ring * 2.5;
                    int count = Math.min(24, ring * 6);
                    for (int i = 0; i < count; i++) {
                        double a = 2 * Math.PI * i / count;
                        run(w, "summon tnt %f %f %f {fuse:90}",
                            t.x + Math.cos(a) * radius, t.y + 45, t.z + Math.sin(a) * radius);
                    }
                }
            }
            case "Stab Shot" -> {
                for (double y = t.y; y > -64; y -= 4)
                    later(w, 20, "summon tnt %f %f %f {fuse:0,NoGravity:1b}", t.x, y, t.z);
            }
            case "Wolf Rod" -> {
                UUID u = p.getUUID();
                long hi = u.getMostSignificantBits(), lo = u.getLeastSignificantBits();
                String tag = "ut_wolf_" + r.nextInt(1000000);
                for (int i = 0; i < 12; i++)
                    run(w, "summon wolf %f %f %f {Tags:[\"%s\"],Owner:[I;%d,%d,%d,%d],"
                        + "active_effects:[{id:\"minecraft:speed\",duration:2000,amplifier:1},"
                        + "{id:\"minecraft:strength\",duration:2000,amplifier:1}]}",
                        p.getX(), p.getY(), p.getZ(), tag,
                        (int) (hi >> 32), (int) hi, (int) (lo >> 32), (int) lo);
                later(w, 2000, "kill @e[tag=%s]", tag);
            }
            case "Wither Shot" -> {
                for (int ring = 1; ring <= 5; ring++) {
                    double radius = ring * 2.2;
                    int count = 5 + ring * 3;
                    for (int i = 0; i < count; i++) {
                        double a = 2 * Math.PI * i / count;
                        later(w, ring * 5, "summon wither_skull %f %f %f "
                            + "{dangerous:1b,Motion:[0.0,-0.55,0.0],acceleration_power:0.05d}",
                            t.x + Math.cos(a) * (radius + (i % 2 == 0 ? 0.6 : -0.6)),
                            t.y + 35,
                            t.z + Math.sin(a) * (radius + (i % 2 == 0 ? 0.6 : -0.6)));
                    }
                }
            }
            case "Warden Rod" -> {
                for (int i = 0; i < 6; i++) {
                    double a = 2 * Math.PI * i / 6;
                    run(w, "summon warden %f %f %f",
                        t.x + Math.cos(a) * 3.5, t.y + 10, t.z + Math.sin(a) * 3.5);
                }
            }
            case "Null Rod" -> {
                String me = p.getName().getString();
                int px = p.getBlockX(), py = p.getBlockY(), pz = p.getBlockZ();
                int x = px, y = py, z = pz + 5;
                String cmdTag = "ut_null_cmd_" + (1000 + r.nextInt(9000));

                // 1. Ana portal ve komutan cikisi
                run(w, "fill %d %d %d %d %d %d obsidian", x - 1, y - 1, z, x + 2, y + 3, z);
                run(w, "fill %d %d %d %d %d %d nether_portal[axis=x]", x, y, z, x + 1, y + 2, z);
                run(w, "playsound minecraft:item.goat_horn.sound.0 master @a %d %d %d 2.0 1.0", x + 1, y + 1, z);

                later(w, 12, "summon armor_stand %d %d %d {Tags:[\"%s\"],CustomName:\"_________\",CustomNameVisible:1b,"
                    + "ShowArms:1b,NoGravity:1b,Silent:1b,"
                    + "active_effects:[{id:\"minecraft:invisibility\",duration:400,amplifier:0,show_particles:0b}]}",
                    x + 1, y, z + 1, cmdTag);

                String[] mats = {"netherite", "quartz", "netherite", "netherite"};
                for (int i = 0; i < 4; i++) {
                    later(w, 14, "item replace entity @e[tag=%s,limit=1] armor.%s[trim={pattern:\"flow\",material:\"%s\"}]",
                        cmdTag, ARMOR[i], mats[i]);
                }
                later(w, 14, "item replace entity @e[tag=%s,limit=1] weapon.mainhand with crossbow", cmdTag);
                later(w, 14, "item replace entity @e[tag=%s,limit=1] weapon.offhand with firework_rocket", cmdTag);

                later(w, 22, "tp @e[tag=%s,limit=1] %d %d %d 0 0", cmdTag, x + 1, y, z - 2);
                later(w, 30, "tp @e[tag=%s,limit=1] %d %d %d 0 -20", cmdTag, x + 1, y, z - 3);

                // 2. Havaya bakip fisek atisi
                later(w, 40, "tp @e[tag=%s,limit=1] ~ ~ ~ ~ -85", cmdTag);
                later(w, 42, "playsound minecraft:item.crossbow.shoot hostile @a %d %d %d 1.0 1.0", x + 1, y + 1, z - 3);
                later(w, 42, "summon firework_rocket %d %d %d {Motion:[0.0,1.45,0.0],LifeTime:24,"
                    + "FireworksItem:{id:\"minecraft:firework_rocket\",count:1,components:{\"minecraft:fireworks\":"
                    + "{explosions:[{shape:\"large_ball\",colors:[I;1118481,16777215]}]}}}}", x + 1, y + 2, z - 3);

                // 3. Komutan portala doner ve etrafta Null portallari + 5'li cluster acilir
                later(w, 60, "tp @e[tag=%s,limit=1] %d %d %d 0 0", cmdTag, x + 1, y, z);
                later(w, 66, "kill @e[tag=%s]", cmdTag);

                int[][] offsets = {{5, 0, 0}, {-5, 0, 0}, {0, 0, 5}, {0, 4, -4}};
                for (int[] off : offsets) {
                    int ox = x + off[0], oy = y + off[1], oz = z + off[2];
                    later(w, 68, "fill %d %d %d %d %d %d obsidian", ox - 1, oy - 1, oz, ox + 2, oy + 3, oz);
                    later(w, 68, "fill %d %d %d %d %d %d nether_portal[axis=x]", ox, oy, oz, ox + 1, oy + 2, oz);
                    later(w, 125, "fill %d %d %d %d %d %d air", ox - 1, oy - 1, oz, ox + 2, oy + 3, oz);
                }

                later(w, 72, "execute as %s positioned %d %d %d run vexbot null portalspawn ~ ~ ~ 5 5 cluster",
                    me, x + 1, y, z);
                later(w, 78, "execute as %s run vexbot teamjoin null", me);

                // 4. Ana portali temizle (2 GB RAM dostu)
                later(w, 125, "fill %d %d %d %d %d %d air", x - 1, y, z, x + 2, y + 3, z);
                later(w, 126, "fill %d %d %d %d %d %d grass_block", x - 1, y - 1, z, x + 2, y - 1, z);
            }
            case "RailGun" -> {
                Vec3 d = p.getLookAngle();
                String tag = "ut_arrow_" + r.nextInt(1000000);
                for (int i = 0; i < 40; i++)
                    run(w, "summon arrow %f %f %f {Tags:[\"%s\"],Motion:[%f,%f,%f],damage:100.0d,pickup:0b}",
                        p.getX() + d.x * 2, p.getEyeY() + d.y * 2, p.getZ() + d.z * 2, tag,
                        d.x * 4 + r.nextGaussian() * 0.05,
                        d.y * 4 + r.nextGaussian() * 0.05,
                        d.z * 4 + r.nextGaussian() * 0.05);
                later(w, 80, "kill @e[tag=%s]", tag);
            }
            case "Rain Rod" -> run(w, "weather rain 180s");
        }
    }
}
