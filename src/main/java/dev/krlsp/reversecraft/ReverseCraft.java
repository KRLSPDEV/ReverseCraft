package dev.krlsp.reversecraft;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class ReverseCraft implements ModInitializer {
    public static final String MOD_ID = "reversecraft";
    private static final String[] WORDS = {
        "Grass Block", "Oak Log", "Diamond Ore", "Crafting Table",
        "Redstone Lamp", "Enchantment Table", "Obsidian", "Cobblestone",
        "Emerald Block", "Netherite Ingot", "Glowstone", "Bookshelf"
    };
    private static final Map<UUID, String> ACTIVE_WORDS = new ConcurrentHashMap<>();
    private static final Map<UUID, int[]> SCORES = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("reversecraft")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    String word = WORDS[ThreadLocalRandom.current().nextInt(WORDS.length)];
                    ACTIVE_WORDS.put(player.getUUID(), word);
                    player.sendSystemMessage(Component.literal("REVERSECRAFT » SAY IT BACKWARDS")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
                    player.sendSystemMessage(Component.literal(word).withStyle(ChatFormatting.AQUA));
                    player.sendSystemMessage(Component.literal("Submit with: /reversecraft answer <your_answer>")
                        .withStyle(ChatFormatting.GRAY));
                    return 1;
                })
                .then(Commands.literal("answer")
                    .then(Commands.argument("word", StringArgumentType.greedyString())
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            String target = ACTIVE_WORDS.get(player.getUUID());
                            if (target == null) {
                                player.sendSystemMessage(Component.literal("Start a round first with /reversecraft")
                                    .withStyle(ChatFormatting.RED));
                                return 0;
                            }
                            String expected = new StringBuilder(target).reverse().toString();
                            String answer = StringArgumentType.getString(context, "word").trim();
                            int[] score = SCORES.computeIfAbsent(player.getUUID(), ignored -> new int[2]);
                            score[1]++;
                            if (answer.equalsIgnoreCase(expected)) {
                                score[0]++;
                                player.sendSystemMessage(Component.literal("CORRECT! +1 point")
                                    .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
                            } else {
                                player.sendSystemMessage(Component.literal("Not quite! Answer: " + expected)
                                    .withStyle(ChatFormatting.RED));
                            }
                            int accuracy = score[1] == 0 ? 0 : score[0] * 100 / score[1];
                            player.sendSystemMessage(Component.literal("Score: " + score[0] + "/" + score[1]
                                + "  |  Accuracy: " + accuracy + "%").withStyle(ChatFormatting.YELLOW));
                            ACTIVE_WORDS.remove(player.getUUID());
                            player.sendSystemMessage(Component.literal("Next round: /reversecraft")
                                .withStyle(ChatFormatting.GRAY));
                            return 1;
                        }))
                )
            )
        );
    }
}
