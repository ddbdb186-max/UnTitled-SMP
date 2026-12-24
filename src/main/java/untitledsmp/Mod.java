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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Mod implements ModInitializer {
    static final Set<String> RODS = Set.of(
        "Nuke Shot", "Stab Shot", "Wolf Rod", "Wither Shot",
        "Warden Rod", "Rain Rod", "Null Rod", "Null Ender Pearl Rod"
    );

    static final Set<String> BOTS = Set.of(
        "FlameFrags", "Wemmbu", "SpokeIsHere", "ManePear",
        "ParrotX2", "Ashswagg", "PrinceZam", "Loppezz",
        "Arachn1d_", "eggchan", "Lomedy", "NotSkrilley"
    );

    static int nullBotCount = 5;
    static int wardenCount = 6;

    static final Map<String, String[]> TRIMS = Map.ofEntries(
        Map.entry("FlameFrags", new String[]{"rib redstone", "rib redstone", "rib gold", "silence gold"}),
        Map.entry("Wemmbu", new String[]{null, "raiser amethyst", "sentry amethyst", "raiser amethyst"}),
        Map.entry("SpokeIsHere", new String[]{"rib netherite", "rib redstone", "rib netherite", "rib netherite"}),
        Map.entry("ManePear", new String[]{"rib resin", "rib resin", "rib resin", "rib resin"}),
        Map.entry("eggchan", new String[]{"silence amethyst", "silence amethyst", "silence amethyst", "silence amethyst"}),
        Map.entry("ParrotX2", new String[]{"coast emerald", "coast emerald", "tide diamond", "tide diamond"}),
        Map.entry("PrinceZam", new String[]{"wild gold", "wild gold", "sentry gold", "sentry gold"}),
        Map.entry("Ashswagg", new String[]{"silence amethyst", "silence amethyst", "silence quartz", "silence quartz"}),
        Map.entry("Arachn1d_", new String[]{"snout redstone", null, null, null})
    );

    static final String[] ARMOR = {
        "head with netherite_helmet",
        "chest with netherite_chestplate",
        "legs with netherite_leggings",
        "feet with netherite_boots"
    };

    record Task(int time, ServerLevel world, String cmd, Runnable action) {}

    static final List<Task> TASKS = new ArrayList<>();
    static final int MAX_PENDING_TASKS = 600;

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
            String.format(Locale.ROOT, format, args),
            null
        ));
    }

    static void laterRun(ServerLevel w, int ticks, Runnable action) {
        if (TASKS.size() >= MAX_PENDING_TASKS) return;
        TASKS.add(new Task(
            w.getServer().getTickCount() + Math.max(0, ticks),
            w,
            null,
            action
        ));
    }

    static void clearBlocksNoDrop(ServerLevel w, int x1, int y1, int z1, int x2, int y2, int z2, boolean breakObsidian) {
        int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
        int minY = Math.max(-64, Math.min(y1, y2)), maxY = Math.min(320, Math.max(y1, y2));
        int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    Block b = w.getBlockState(pos).getBlock();
                    if (b == Blocks.AIR || b == Blocks.BEDROCK || b == Blocks.NETHER_PORTAL) continue;
                    if (!breakObsidian && b == Blocks.OBSIDIAN) continue;
                    w.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    static void damageAreaNoDrop(ServerLevel w, double cx, double cy, double cz, double radius, float amount, Entity source) {
        AABB box = new AABB(cx - radius, cy - radius, cz - radius, cx + radius, cy + radius, cz + radius);
        for (LivingEntity e : w.getEntitiesOfClass(LivingEntity.class, box)) {
            if (e.isAlive()) {
                e.hurt(w.damageSources().magic(), amount);
            }
        }
    }

    static void giveCommonEssentials(ServerLevel w, String bot) {
        later(w, 42, "item replace entity @e[name=\"%s\",limit=1] hotbar.3 with netherite_sword"
            + "[custom_name=\"Sword\",enchantments={sharpness:5,fire_aspect:2,sweeping_edge:3,unbreaking:3,mending:1}]", bot);
        later(w, 43, "item replace entity @e[name=\"%s\",limit=1] hotbar.4 with netherite_axe"
            + "[custom_name=\"Axe\",enchantments={sharpness:5,efficiency:5,unbreaking:3,mending:1}]", bot);
        later(w, 44, "item replace entity @e[name=\"%s\",limit=1] hotbar.5 with netherite_pickaxe"
            + "[custom_name=\"Pickaxe\",enchantments={efficiency:5,fortune:3,unbreaking:3,mending:1}]", bot);
        later(w, 45, "item replace entity @e[name=\"%s\",limit=1] hotbar.6 with ender_pearl[count=16]", bot);
        later(w, 46, "item replace entity @e[name=\"%s\",limit=1] hotbar.7 with golden_apple[count=16]", bot);
        later(w, 47, "item replace entity @e[name=\"%s\",limit=1] hotbar.8 with ender_chest", bot);

        later(w, 48, "item replace entity @e[name=\"%s\",limit=1] inventory.9 with potion"
            + "[count=3,potion_contents={potion:\"minecraft:strong_strength\",custom_effects:[{id:\"minecraft:strength\",duration:6000,amplifier:1}]}]", bot);
        later(w, 49, "item replace entity @e[name=\"%s\",limit=1] inventory.10 with potion"
            + "[count=3,potion_contents={potion:\"minecraft:strong_swiftness\",custom_effects:[{id:\"minecraft:speed\",duration:6000,amplifier:1}]}]", bot);
        later(w, 50, "item replace entity @e[name=\"%s\",limit=1] inventory.11 with potion"
            + "[count=3,potion_contents={potion:\"minecraft:fire_resistance\",custom_effects:[{id:\"minecraft:fire_resistance\",duration:6000,amplifier:0}]}]", bot);
    }

    static void kit(ServerLevel w, String bot) {
        String[] trim = TRIMS.getOrDefault(bot, new String[4]);
        for (int i = 0; i < 4; i++) {
            String data = "enchantments={protection:4,unbreaking:3,mending:1}";
            if (trim[i] != null) {
                String[] s = trim[i].split(" ");
                data += ",trim={pattern:\"" + s[0] + "\",material:\"" + s[1] + "\"}";
            }
            later(w, 40, "item replace entity @e[name=\"%s\",limit=1] armor.%s[%s]", bot, ARMOR[i], data);
        }

        if (bot.equals("ManePear")) {
            later(w, 41, "item replace entity @e[name=\"%s\",limit=1] armor.chest with netherite_chestplate"
                + "[enchantments={protection:4,unbreaking:3,mending:1},trim={pattern:\"eye\",material:\"resin\"}]", bot);
        }

        giveCommonEssentials(w, bot);

        switch (bot) {
            case "FlameFrags" -> {
                later(w, 44, "item replace entity @e[name=\"%s\",limit=1] hotbar.0 with netherite_spear"
                    + "[custom_name=\"Carbonizer\",enchantments={lunge:3,sharpness:5,fire_aspect:2,knockback:2,looting:3,unbreaking:3,mending:1}]", bot);
                later(w, 46, "item replace entity @e[name=\"%s\",limit=1] hotbar.1 with netherite_sword"
                    + "[custom_name=\"Fragger\",enchantments={sharpness:5,fire_aspect:2,sweeping_edge:3,unbreaking:3,mending:1}]", bot);
                later(w, 48, "item replace entity @e[name=\"%s\",limit=1] hotbar.2 with netherite_sword"
                    + "[custom_name=\"The Flame\",enchantments={sharpness:5,fire_aspect:2,looting:3,unbreaking:3,mending:1}]", bot);
                later(w, 50, "item replace entity @e[name=\"%s\",limit=1] weapon.offhand with shield"
                    + "[custom_name=\"Flame Shield\",banner_patterns=["
                    + "{pattern:\"flower\",color:\"yellow\"},"
                    + "{pattern:\"rhombus\",color:\"black\"},"
                    + "{pattern:\"gradient_up\",color:\"red\"},"
                    + "{pattern:\"small_stripes\",color:\"yellow\"}],"
                    + "enchantments={unbreaking:3,mending:1}]", bot);
            }
            case "Wemmbu" -> {
                later(w, 44, "item replace entity @e[name=\"%s\",limit=1] hotbar.0 with mace"
                    + "[custom_name=\"Gambit\",enchantments={density:5,mending:1,fire_aspect:2,unbreaking:3,wind_burst:2}]", bot);
                later(w, 46, "item replace entity @e[name=\"%s\",limit=1] hotbar.1 with mace"
                    + "[custom_name=\"Crucible\",enchantments={breach:4,density:5,unbreaking:3,fire_aspect:2,mending:1}]", bot);
                later(w, 48, "item replace entity @e[name=\"%s\",limit=1] hotbar.2 with netherite_spear"
                    + "[custom_name=\"Spear\",enchantments={lunge:3,sharpness:5,fire_aspect:2,unbreaking:3,mending:1}]", bot);
                later(w, 50, "item replace entity @e[name=\"%s\",limit=1] inventory.12 with elytra"
                    + "[custom_name=\"Elytra\",enchantments={unbreaking:3,mending:1}]", bot);
                later(w, 52, "item replace entity @e[name=\"%s\",limit=1] inventory.13 with firework_rocket"
                    + "[count=16,fireworks={explosions:[{shape:\"large_ball\",colors:[I;16753920,16777215]}]}]", bot);
                later(w, 54, "item replace entity @e[name=\"%s\",limit=1] weapon.offhand with shield"
                    + "[custom_name=\"Wemmbu Shield\",banner_patterns=["
                    + "{pattern:\"half_horizontal\",color:\"purple\"},"
                    + "{pattern:\"piglin\",color:\"black\"}],"
                    + "enchantments={unbreaking:3,mending:1}]", bot);
            }
            case "ManePear" -> {
                later(w, 44, "item replace entity @e[name=\"%s\",limit=1] hotbar.0 with netherite_spear"
                    + "[custom_name=\"Mane Spear\",enchantments={lunge:3,sharpness:5,fire_aspect:2,unbreaking:3,mending:1}]", bot);
                later(w, 46, "item replace entity @e[name=\"%s\",limit=1] hotbar.1 with mace"
                    + "[custom_name=\"Mace\",enchantments={density:5,breach:4,wind_burst:3,fire_aspect:2,unbreaking:3,mending:1}]", bot);
                later(w, 48, "item replace entity @e[name=\"%s\",limit=1] inventory.12 with elytra"
                    + "[custom_name=\"Elytra\",enchantments={unbreaking:3,mending:1}]", bot);
            }
            case "SpokeIsHere" -> {
                later(w, 44, "execute as @e[name=\"%s\",limit=1] run vexbot null totemofnull", bot);
                later(w, 46, "item replace entity @e[name=\"%s\",limit=1] weapon.offhand with "
                    + "totem_of_undying[custom_name=\"Totem of Null\",enchantment_glint_override=true]", bot);
                later(w, 48, "item replace entity @e[name=\"%s\",limit=1] hotbar.0 with netherite_sword"
                    + "[custom_name=\"Spoke Blade\",enchantments={sharpness:5,fire_aspect:2,unbreaking:3,mending:1}]", bot);
                later(w, 50, "item replace entity @e[name=\"%s\",limit=1] hotbar.1 with shield"
                    + "[custom_name=\"Spoke Shield\",banner_patterns=["
                    + "{pattern:\"gradient_up\",color:\"lime\"},"
                    + "{pattern:\"gradient_up\",color:\"light_blue\"},"
                    + "{pattern:\"gradient_up\",color:\"yellow\"},"
                    + "{pattern:\"gradient_up\",color:\"red\"},"
                    + "{pattern:\"stripe_center\",color:\"white\"}],"
                    + "enchantments={unbreaking:3,mending:1}]", bot);
            }
            case "eggchan" -> {
                later(w, 44, "item replace entity @e[name=\"%s\",limit=1] hotbar.0 with netherite_sword"
                    + "[custom_name=\"Eggchan Blade\",enchantments={sharpness:5,fire_aspect:2,unbreaking:3,mending:1}]", bot);
                later(w, 46, "item replace entity @e[name=\"%s\",limit=1] weapon.offhand with writable_book"
                    + "[custom_name=\"Eggchan Codex\",enchantment_glint_override=true]", bot);
            }
            case "ParrotX2" -> later(w, 44, "item replace entity @e[name=\"%s\",limit=1] hotbar.0 with netherite_sword"
                + "[custom_name=\"Farlands Edge\",enchantments={sharpness:5,unbreaking:3,mending:1}]", bot);
            case "PrinceZam" -> later(w, 44, "item replace entity @e[name=\"%s\",limit=1] hotbar.0 with netherite_axe"
                + "[custom_name=\"Zam Axe\",enchantments={sharpness:5,efficiency:5,unbreaking:3,mending:1}]", bot);
            case "Ashswagg" -> later(w, 44, "item replace entity @e[name=\"%s\",limit=1] hotbar.0 with netherite_sword"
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
                    if (t.cmd() != null) run(t.world(), "%s", t.cmd());
                    if (t.action() != null) t.action().run();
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
                for (int wave = 0; wave < 4; wave++) {
                    int delay = wave * 4;
                    double rad = 4.0 + wave * 3.0;
                    later(w, delay, "summon firework_rocket %f %f %f {LifeTime:1,"
                        + "FireworksItem:{id:\"minecraft:firework_rocket\",count:1,components:{\"minecraft:fireworks\":"
                        + "{explosions:[{shape:\"large_ball\",colors:[I;16753920,16724787]}]}}}}", t.x, t.y + 2 + wave * 4, t.z);
                    laterRun(w, delay, () -> {
                        clearBlocksNoDrop(w, (int) (t.x - rad), (int) (t.y - 3), (int) (t.z - rad),
                            (int) (t.x + rad), (int) (t.y + 5), (int) (t.z + rad), false);
                        damageAreaNoDrop(w, t.x, t.y, t.z, rad + 2.0, 45.0f, p);
                    });
                }
            }
            case "Stab Shot" -> {
                int bx = (int) Math.floor(t.x);
                int bz = (int) Math.floor(t.z);
                for (int y = -64; y <= 320; y += 3) {
                    final int sy = y;
                    laterRun(w, 6 + Math.max(0, (320 - y) / 40), () -> {
                        BlockPos center = new BlockPos(bx, sy, bz);
                        if (w.getBlockState(center).is(Blocks.OBSIDIAN)) return;
                        clearBlocksNoDrop(w, bx - 1, sy, bz - 1, bx + 1, sy + 2, bz + 1, false);
                        damageAreaNoDrop(w, bx + 0.5, sy + 1.0, bz + 0.5, 2.5, 40.0f, p);
                    });
                }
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
                for (int ring = 1; ring <= 6; ring++) {
                    double radius = ring * 2.0;
                    int count = 6 + ring * 3;
                    for (int i = 0; i < count; i++) {
                        double a = 2 * Math.PI * i / count;
                        double wx = t.x + Math.cos(a) * radius;
                        double wz = t.z + Math.sin(a) * radius;
                        later(w, ring * 3, "summon wither_skull %f %f %f "
                            + "{dangerous:1b,Motion:[0.0,-0.65,0.0],acceleration_power:0.06d}",
                            wx, t.y + 32, wz);
                    }
                    laterRun(w, ring * 3 + 12, () -> {
                        clearBlocksNoDrop(w, (int) (t.x - radius), (int) (t.y - 3), (int) (t.z - radius),
                            (int) (t.x + radius), (int) (t.y + 4), (int) (t.z + radius), true);
                        damageAreaNoDrop(w, t.x, t.y, t.z, radius + 2.0, 32.0f, p);
                    });
                }
            }
            case "Warden Rod" -> {
                String wTag = "ut_warden_" + r.nextInt(1000000);
                int count = Math.max(1, wardenCount);
                for (int i = 0; i < count; i++) {
                    double a = 2 * Math.PI * i / count;
                    run(w, "summon warden %f %f %f {Tags:[\"%s\"]}",
                        t.x + Math.cos(a) * 3.5, t.y + 4, t.z + Math.sin(a) * 3.5, wTag);
                }
                later(w, 400, "kill @e[tag=%s]", wTag);
            }
            case "Null Ender Pearl Rod" -> {
                String me = p.getName().getString();
                run(w, "execute as %s at @s run vexbot null pearlcannon", me);
                damageAreaNoDrop(w, t.x, t.y, t.z, 4.5, 22.0f, p);
            }
            case "Null Rod" -> {
                String me = p.getName().getString();
                int px = p.getBlockX(), py = p.getBlockY(), pz = p.getBlockZ();
                int x = px, y = py, z = pz + 5;
                String cmdBot = "_________";

                // 1. Ana nether portali ve ses efekti
                run(w, "fill %d %d %d %d %d %d obsidian", x - 1, y - 1, z, x + 2, y + 3, z);
                run(w, "fill %d %d %d %d %d %d nether_portal[axis=x]", x, y, z, x + 1, y + 2, z);
                run(w, "playsound minecraft:item.goat_horn.sound.0 master @a %d %d %d 2.0 1.0", x + 1, y + 1, z);

                // 2. Komutani portalin icinde/hemen arka-on kisimda spawnlayip portala dogru yuruttur
                later(w, 8, "execute as %s positioned %d %d %d run vexbot spawn %s", me, x + 1, y, z + 1, cmdBot);
                for (int i = 0; i < 4; i++) {
                    later(w, 12, "item replace entity @e[name=\"%s\",limit=1] armor.%s"
                        + "[enchantments={protection:4,unbreaking:3},trim={pattern:\"silence\",material:\"amethyst\"}]",
                        cmdBot, ARMOR[i]);
                }
                later(w, 14, "item replace entity @e[name=\"%s\",limit=1] hotbar.0 with crossbow"
                    + "[charged_projectiles=[{id:\"minecraft:firework_rocket\",count:1,components:{\"minecraft:fireworks\":"
                    + "{explosions:[{shape:\"large_ball\",colors:[I;1118481,16777215]}]}}}]]", cmdBot);

                // 3. Yuruyerek portala girip/ciksin, yukari bakip fisekli arbaleti ateslesin
                later(w, 16, "execute as %s run vexbot control %s look north", me, cmdBot);
                later(w, 18, "execute as %s run vexbot control %s forward", me, cmdBot);
                later(w, 28, "execute as %s run vexbot control %s stop", me, cmdBot);
                later(w, 30, "execute as %s run vexbot control %s look up", me, cmdBot);
                later(w, 34, "execute as %s run vexbot control %s hotbar 1", me, cmdBot);
                later(w, 38, "execute as %s run vexbot control %s use", me, cmdBot);

                // 4. Geri portala yuruyup icinden gecerek kaybolsun
                later(w, 50, "execute as %s run vexbot control %s look south", me, cmdBot);
                later(w, 53, "execute as %s run vexbot control %s forward", me, cmdBot);
                later(w, 62, "execute as %s run vexbot control %s stop", me, cmdBot);
                later(w, 63, "gamerule showDeathMessages false");
                later(w, 64, "kill @e[name=\"%s\",limit=1]", cmdBot);
                later(w, 67, "gamerule showDeathMessages true");

                // 5. Etrafta ve havada yer/hava portallari + Null bot cikisi
                int nCount = Math.max(1, Math.min(20, nullBotCount));
                int[][] portals = {
                    {-7, 0, 2}, {7, 0, 2}, {-10, 0, -3}, {10, 0, -3}, {0, 0, 9},
                    {-6, 5, 3}, {6, 6, 3}, {0, 8, 5}, {-4, 10, -2}, {4, 9, -2}
                };
                for (int i = 0; i < portals.length; i++) {
                    int ox = x + portals[i][0], oy = y + portals[i][1], oz = z + portals[i][2];
                    int at = 69 + i * 2;
                    later(w, at, "fill %d %d %d %d %d %d obsidian", ox - 1, oy - 1, oz, ox + 2, oy + 3, oz);
                    later(w, at + 1, "fill %d %d %d %d %d %d nether_portal[axis=x]", ox, oy, oz, ox + 1, oy + 2, oz);
                    later(w, 132, "fill %d %d %d %d %d %d air", ox - 1, oy - 1, oz, ox + 2, oy + 3, oz);
                }

                for (int f = 0; f < 4; f++) {
                    int fx = x + (f - 1) * 4;
                    int fy = y + 13 + (f % 2) * 2;
                    int fz = z + 4;
                    later(w, 74 + f * 5, "summon firework_rocket %d %d %d {LifeTime:1,"
                        + "FireworksItem:{id:\"minecraft:firework_rocket\",count:1,components:{\"minecraft:fireworks\":"
                        + "{explosions:[{shape:\"burst\",colors:[I;16777215,1118481]}]}}}}", fx, fy, fz);
                }

                later(w, 76, "execute as %s positioned %d %d %d run vexbot null portalspawn ~ ~ ~ %d %d cluster",
                    me, x + 1, y, z, nCount, nCount);
                later(w, 82, "execute as %s run vexbot teamjoin null", me);

                // 6. Ana portali temizle
                later(w, 132, "fill %d %d %d %d %d %d air", x - 1, y, z, x + 2, y + 3, z);
                later(w, 133, "fill %d %d %d %d %d %d grass_block", x - 1, y - 1, z, x + 2, y - 1, z);
            }
            case "RailGun" -> {
                Vec3 eye = p.getEyePosition();
                Vec3 dir = p.getLookAngle().normalize();
                for (int step = 1; step <= 48; step++) {
                    Vec3 pt = eye.add(dir.scale(step * 1.2));
                    AABB hitBox = new AABB(pt.x - 2.6, pt.y - 2.2, pt.z - 2.6, pt.x + 2.6, pt.y + 2.2, pt.z + 2.6);
                    for (LivingEntity target : w.getEntitiesOfClass(LivingEntity.class, hitBox)) {
                        if (target != p && target.isAlive()) {
                            target.hurt(w.damageSources().playerAttack(p), 9999.0f);
                            if (target.isAlive()) {
                                target.setHealth(0.0f);
                                target.die(w.damageSources().playerAttack(p));
                            }
                        }
                    }
                }
            }
            case "Rain Rod" -> run(w, "weather rain 180s");
        }
    }
}
