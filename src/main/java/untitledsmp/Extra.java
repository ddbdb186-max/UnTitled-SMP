package untitledsmp;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;

public class Extra {
    static void init() {
        ServerEntityEvents.ENTITY_LOAD.register((e, w) -> {
            if (!e.getName().getString().equals("SpokeIsHere")) return;
            Mod.later(w, 1, "tag @e[name=SpokeIsHere] remove ut_totem");
            Mod.later(w, 65, "tag @e[name=SpokeIsHere] add ut_totem");
        });
        ServerTickEvents.END_SERVER_TICK.register(s -> {
            if (s.getTickCount() % 10 != 0) return;
            String totem = "totem_of_undying[custom_name=\"Totem of Null\"]";
            String popped = "execute as @e[name=SpokeIsHere,tag=ut_totem] unless items entity @s weapon.* "
                + totem + " unless items entity @s container.* " + totem + " run ";
            Mod.run(s.overworld(), "%s", popped + "execute as @e[tag=ut_null] at @s run tp @s ~ -500 ~");
            Mod.run(s.overworld(), "%s", popped + "tag @e[tag=ut_null] remove ut_null");
            Mod.run(s.overworld(), "%s", popped + "tag @s remove ut_totem");
        });
        CommandRegistrationCallback.EVENT.register((d, access, env) ->
            d.register(Commands.literal("utmap").executes(c -> {
                map(c.getSource().getLevel(), c.getSource().getPlayerOrException().getName().getString());
                return 1;
            })));
    }

    static void npc(ServerLevel w, String name, int x, int z, String metal, String... trims) {
        String tag = "ut_n" + x + "_" + z;
        Mod.later(w, 40, "summon mannequin %d 100 %d {profile:\"%s\",CustomName:\"%s\",hide_description:1b,"
            + "Rotation:[180f,0f],Tags:[\"ut_map\",\"%s\"]}", x, z, name, name, tag);
        String[] parts = {"head with %s_helmet", "chest with %s_chestplate",
            "legs with %s_leggings", "feet with %s_boots"};
        for (int i = 0; i < 4; i++) {
            String trim = trims.length == 0 ? "" : "[trim={pattern:\"dune\",material:\"" + trims[i] + "\"}]";
            Mod.later(w, 41, "item replace entity @e[tag=%s] armor.%s%s", tag, String.format(parts[i], metal), trim);
        }
        Mod.later(w, 41, "item replace entity @e[tag=%s] weapon.offhand with shield[base_color=\"blue\","
            + "banner_patterns=[{pattern:\"straight_cross\",color:\"white\"}]]", tag);
        Mod.later(w, 41, "item replace entity @e[tag=%s] weapon.mainhand with %s", tag,
            name.equals("LettuceK") ? "mace" : metal + "_sword");
    }

    static void map(ServerLevel w, String me) {
        Mod.run(w, "forceload add 9960 9960 10040 10040");
        Mod.later(w, 20, "kill @e[tag=ut_map]");
        Mod.later(w, 20, "fill 9960 99 9960 10040 99 10040 stone_bricks");
        Mod.later(w, 20, "fill 9960 100 9960 10040 104 10040 deepslate_bricks outline");
        Mod.later(w, 21, "fill 9961 100 9961 10039 104 10039 air");
        Mod.later(w, 30, "tp %s 10000 100 9990 0 0", me);
        npc(w, "LettuceK", 10000, 9998, "netherite", "quartz", "gold", "gold", "quartz");
        npc(w, "_venthatguy", 9997, 9999, "netherite");
        npc(w, "SargeLAW", 10003, 9999, "netherite");
        for (int i = 0; i < 10; i++)
            npc(w, "LAW_" + (i + 1), 9991 + i * 2, 10003, "diamond");
    }
}
