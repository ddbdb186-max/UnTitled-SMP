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

    static final Map<String, String[]> TRIMS = Map.of(
        "FlameFrags", new String[]{"rib redstone", "rib redstone", "rib gold", "silence gold"},
        "Wemmbu", new String[]{null, "raiser amethyst", "raiser amethyst", "raiser amethyst"},
        "SpokeIsHere", new String[]{"rib netherite", "rib redstone", "rib netherite", "rib netherite"}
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
            String data = "enchantments={protection:4}";
            if (trim[i] != null) {
                String[] s = trim[i].split(" ");
                data += ",trim={pattern:\"" + s[0] + "\",material:\"" + s[1] + "\"}";
            }
            later(w, 60, "item replace entity @e[name=%s,limit=1] armor.%s[%s]", bot, ARMOR[i], data);
        }

        switch (bot) {
            case "FlameFrags" -> {
                // Carbonizer (buyulu spear/mizrak - ayni isim ve buyu)
                later(w, 62, "item replace entity @e[name=%s,limit=1] weapon.mainhand with trident"
                    + "[custom_name=\"Carbonizer\",enchantments={sharpness:5,unbreaking:3,loyalty:3,fire_aspect:2}]", bot);
                // Fragger ve The Flame (kilic) + ayni bannerli kalkan (offhand)
                later(w, 64, "item replace entity @e[name=%s,limit=1] inventory.1 with netherite_sword"
                    + "[custom_name=\"Fragger\",enchantments={sharpness:5,fire_aspect:2,sweeping_edge:3,unbreaking:3}]", bot);
                later(w, 66, "item replace entity @e[name=%s,limit=1] inventory.2 with netherite_sword"
                    + "[custom_name=\"The Flame\",enchantments={sharpness:5,fire_aspect:2,looting:3,unbreaking:3}]", bot);
                later(w, 68, "item replace entity @e[name=%s,limit=1] weapon.offhand with shield"
                    + "[custom_name=\"Flame Shield\",banner_patterns=[{pattern:\"stripe_center\",color:\"red\"},"
                    + "{pattern:\"border\",color:\"black\"}],enchantments={unbreaking:3}]", bot);
            }
            case "Wemmbu" -> {
                // Elytra
                later(w, 62, "item replace entity @e[name=%s,limit=1] armor.chest with elytra"
                    + "[custom_name=\"Wemmbu Elytra\",enchantments={unbreaking:3,mending:1}]", bot);
                // Gambit (mace - wind_burst:2 + diger buyuler)
                later(w, 64, "item replace entity @e[name=%s,limit=1] weapon.mainhand with mace"
                    + "[custom_name=\"Gambit\",enchantments={wind_burst:2,density:5,breach:4,unbreaking:3}]", bot);
                // Crucible (mace - wind_burst olmadan, breach + diger buyuler)
                later(w, 66, "item replace entity @e[name=%s,limit=1] inventory.1 with mace"
                    + "[custom_name=\"Crucible\",enchantments={breach:4,density:5,unbreaking:3,fire_aspect:2}]", bot);
            }
            case "SpokeIsHere" -> {
                // Sol eline VexBot /vexbot null totemofnull ile Totem of Null
                later(w, 62, "execute as @e[name=%s,limit=1] run vexbot null totemofnull", bot);
                later(w, 64, "item replace entity @e[name=%s,limit=1] weapon.offhand with "
                    + "totem_of_undying[custom_name=\"Totem of Null\",enchantment_glint_override=true]", bot);
            }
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
                String cmdBot = "NullCmd_" + (1000 + r.nextInt(9000));
                String nullSkin = "null"; // VexBot skins / team skins klasorundeki siyah null skin

                // 1. Portal cercevesi ve portal bloklari
                run(w, "fill %d %d %d %d %d %d obsidian", x - 1, y - 1, z, x + 2, y + 3, z);
                run(w, "fill %d %d %d %d %d %d nether_portal[axis=x]", x, y, z, x + 1, y + 2, z);

                // 2. VexBot spawn komutuyla botu portal icinde cagir
                later(w, 12, "execute as %s positioned %d %d %d run vexbot spawn %s",
                    me, x + 1, y, z, cmdBot);

                // 3. VexBot skins / team skins klasorundeki siyah null skinini uygula
                later(w, 16, "execute as %s run vexbot skin set %s %s", me, cmdBot, nullSkin);

                // 4. Portaldan disari yuruyerek ciksin ve ekipmanlarini alsin
                later(w, 22, "tp @e[name=%s,limit=1] %d %d %d 0 0", cmdBot, x + 1, y, z - 2);
                String[] mats = {"netherite", "quartz", "netherite", "netherite"};
                for (int i = 0; i < 4; i++) {
                    later(w, 24, "item replace entity @e[name=%s,limit=1] armor.%s[trim={pattern:\"flow\",material:\"%s\"}]",
                        cmdBot, ARMOR[i], mats[i]);
                }
                later(w, 24, "item replace entity @e[name=%s,limit=1] weapon.mainhand with crossbow", cmdBot);
                later(w, 24, "item replace entity @e[name=%s,limit=1] weapon.offhand with firework_rocket", cmdBot);

                // Biraz ileri yurumesi icin kisa adim
                later(w, 34, "tp @e[name=%s,limit=1] %d %d %d 0 -20", cmdBot, x + 1, y, z - 3);

                // 5. Havaya baksin (pitch -85) ve fisek'li crossbow'u atsin
                later(w, 46, "tp @e[name=%s,limit=1] ~ ~ ~ ~ -85", cmdBot);
                later(w, 48, "playsound minecraft:item.crossbow.shoot hostile @a %d %d %d 1.0 1.0", x + 1, y + 1, z - 3);
                later(w, 48, "summon firework_rocket %d %d %d {Motion:[0.0,1.4,0.0],LifeTime:24,"
                    + "FireworksItem:{id:\"minecraft:firework_rocket\",count:1,components:{\"minecraft:fireworks\":"
                    + "{explosions:[{shape:\"large_ball\",colors:[I;16777215,1118481]}]}}}}", x + 1, y + 2, z - 3);

                // 6. Portala geri yuruyup girsin ve commander botunu temizlesin
                later(w, 72, "tp @e[name=%s,limit=1] %d %d %d 0 0", cmdBot, x + 1, y, z - 1);
                later(w, 82, "tp @e[name=%s,limit=1] %d %d %d 0 0", cmdBot, x + 1, y, z);
                later(w, 88, "kill @e[name=%s]", cmdBot);

                // 7. Portaldan 5 adet Null ciksin ve takima katilsin
                later(w, 94, "execute as %s positioned %d %d %d run vexbot null portalspawn ~ ~ ~ 5 5 cluster",
                    me, x + 1, y, z);
                later(w, 99, "fill %d %d %d %d %d %d air", x - 1, y, z, x + 2, y + 3, z);
                later(w, 100, "fill %d %d %d %d %d %d grass_block", x - 1, y - 1, z, x + 2, y - 1, z);
                later(w, 110, "execute as %s run vexbot teamjoin null", me);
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
