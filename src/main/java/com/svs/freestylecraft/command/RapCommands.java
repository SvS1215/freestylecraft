package com.svs.freestylecraft.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.svs.freestylecraft.client.BattleMenuScreen;
import com.svs.freestylecraft.core.BattleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.util.Map;

public class RapCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("rap")
                .then(Commands.literal("coop")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            BattleManager.joinCoop(player);
                            return 1;
                        }))
                .then(Commands.literal("pause")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            BattleManager.togglePause(player);
                            return 1;
                        }))
                .then(Commands.literal("say")
                        .then(Commands.argument("line", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String line = StringArgumentType.getString(ctx, "line");
                                    BattleManager.submitLine(player, line);
                                    return 1;
                                })))
                .then(Commands.literal("stats")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            Map<String, Integer> wins = BattleManager.getWins(player.getUUID());
                            if (wins.isEmpty()) {
                                player.sendSystemMessage(Component.literal("Перемог поки немає / No wins yet."));
                            } else {
                                wins.forEach((mob, count) ->
                                        player.sendSystemMessage(Component.translatable("freestylecraft.hud.wins", mob, count)));
                            }
                            return 1;
                        }))
                .then(Commands.literal("menu")
                        .executes(ctx -> {
                            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                                    Minecraft.getInstance().setScreen(new BattleMenuScreen()));
                            return 1;
                        }))
        );
    }
}
