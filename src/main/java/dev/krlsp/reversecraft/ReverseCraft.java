package dev.krlsp.reversecraft;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ReverseCraft implements ModInitializer {
    public static final String MOD_ID = "reversecraft";
    private static final Map<UUID, Block> PENDING_UNLOCK = new ConcurrentHashMap<>();
    private static final Map<UUID, int[]> SCORES = new ConcurrentHashMap<>();

    // Every registered block is locked by default, including blocks added by other mods.
    // Air is excluded because it is not a real, obtainable world block.
    private static boolean isLockable(Block block) {
        return block != Blocks.AIR && block != Blocks.CAVE_AIR && block != Blocks.VOID_AIR;
    }

    private static String blockName(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath().replace('_', ' ');
    }

    private static boolean isUnlocked(ServerPlayer player, Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return player.getTags().contains("reversecraft:unlocked/" + id);
    }

    private static void requestUnlock(ServerPlayer player, Block block) {
        if (!isLockable(block) || isUnlocked(player, block)) return;
        PENDING_UNLOCK.put(player.getUUID(), block);
        String name = blockName(block);
        player.sendSystemMessage(Component.literal("🔒 REVERSECRAFT BLOCK LOCKED")
            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        player.sendSystemMessage(Component.literal("Speak this block name backwards: " + name)
            .withStyle(ChatFormatting.AQUA));
        player.sendSystemMessage(Component.literal("Voice input is not connected yet. For now, type: /reversecraft answer <backwards name>")
            .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void onInitialize() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (!(player instanceof ServerPlayer serverPlayer)) return true;
            Block block = state.getBlock();
            if (!isLockable(block) || isUnlocked(serverPlayer, block)) return true;
            requestUnlock(serverPlayer, block);
            return false;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClientSide || !(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
            Block block = world.getBlockState(hit.getBlockPos()).getBlock();
            if (!isLockable(block) || isUnlocked(serverPlayer, block)) return InteractionResult.PASS;
            requestUnlock(serverPlayer, block);
            return InteractionResult.FAIL;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("reversecraft")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    player.sendSystemMessage(Component.literal("ReverseCraft » Every registered block starts locked. Interact with a block to begin its challenge.")
                        .withStyle(ChatFormatting.GOLD));
                    return 1;
                })
                .then(Commands.literal("answer")
                    .then(Commands.argument("word", StringArgumentType.greedyString())
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            Block target = PENDING_UNLOCK.get(player.getUUID());
                            if (target == null) {
                                player.sendSystemMessage(Component.literal("You have no pending block unlock challenge.")
                                    .withStyle(ChatFormatting.RED));
                                return 0;
                            }
                            String expected = new StringBuilder(blockName(target)).reverse().toString();
                            String answer = StringArgumentType.getString(context, "word").trim();
                            int[] score = SCORES.computeIfAbsent(player.getUUID(), ignored -> new int[2]);
                            score[1]++;
                            if (!answer.equalsIgnoreCase(expected)) {
                                player.sendSystemMessage(Component.literal("Not quite! Reverse the complete block name, including spaces.")
                                    .withStyle(ChatFormatting.RED));
                                return 0;
                            }
                            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(target);
                            player.addTag("reversecraft:unlocked/" + id);
                            PENDING_UNLOCK.remove(player.getUUID());
                            score[0]++;
                            player.sendSystemMessage(Component.literal("UNLOCKED! " + blockName(target))
                                .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
                            player.sendSystemMessage(Component.literal("This block is now unlocked for your player.")
                                .withStyle(ChatFormatting.GRAY));
                            return 1;
                        })))
            )
        );
    }
}
