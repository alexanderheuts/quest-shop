package com.holysweet.questshop.server.commands;

import com.holysweet.questshop.service.CoinsService;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;


public final class CoinsCommands {
    private CoinsCommands() {}

    /** Attach under /hqs ... */
    public static LiteralArgumentBuilder<CommandSourceStack> subtree() {
        // /hqs coins ...
        return Commands.literal("coins")
                // /hqs coins
                .executes(c -> {
                    var src = c.getSource();
                    if (!(src.getEntity() instanceof ServerPlayer self)) {
                        src.sendFailure(Component.translatable("command.questshop.player_only"));
                        return 0;
                    }
                    return showCoins(src, self);
                })
                // /hqs coins get [player]
                .then(Commands.literal("get")
                        .executes(c -> {
                            var src = c.getSource();
                            if (!(src.getEntity() instanceof ServerPlayer self)) {
                                src.sendFailure(Component.translatable("command.questshop.player_only"));
                                return 0;
                            }
                            return showCoins(src, self);
                        })
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(src -> src.hasPermission(2))
                                .executes(c -> {
                                    var src = c.getSource();
                                    ServerPlayer target = EntityArgument.getPlayer(c, "player");
                                    return showCoins(src, target);
                                })))
                // /hqs coins add <player> <amount>
                .then(Commands.literal("add")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1, Integer.MAX_VALUE))
                                        .executes(c -> {
                                            var src = c.getSource();
                                            ServerPlayer target = EntityArgument.getPlayer(c, "player");
                                            int amount = IntegerArgumentType.getInteger(c, "amount");
                                            return addCoins(src, target, amount);
                                        }))))
                // /hqs coins remove <player> <amount>
                .then(Commands.literal("remove")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1, Integer.MAX_VALUE))
                                        .executes(c -> {
                                            var src = c.getSource();
                                            ServerPlayer target = EntityArgument.getPlayer(c, "player");
                                            int amount = IntegerArgumentType.getInteger(c, "amount");
                                            return addCoins(src, target, -amount);
                                        }))))
                // /hqs coins set <player> <amount>
                .then(Commands.literal("set")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                        .executes(c -> {
                                            var src = c.getSource();
                                            ServerPlayer target = EntityArgument.getPlayer(c, "player");
                                            int value = IntegerArgumentType.getInteger(c, "amount");
                                            return setCoins(src, target, value);
                                        }))));
    }

    private static int showCoins(CommandSourceStack src, ServerPlayer player) {
        int coins;
        try {
            coins = CoinsService.get(player.serverLevel(), player);
        } catch (IllegalStateException e) {
            src.sendFailure(Component.translatable("command.questshop.no_team", player.getName()));
            return 0;
        }
        src.sendSuccess(() ->
                Component.translatable("command.questshop.coins_show", player.getName(), coins), false);
        return 1;
    }

    private static int addCoins(CommandSourceStack src, ServerPlayer target, int delta) {
        int after;
        try {
            after = CoinsService.add(target.serverLevel(), target, delta);
        } catch (IllegalStateException e) {
            src.sendFailure(Component.translatable("command.questshop.no_team", target.getName()));
            return 0;
        }

        if (delta >= 0) {
            src.sendSuccess(() ->
                    Component.translatable("command.questshop.coins_added", delta, target.getName(), after), true);
        } else {
            src.sendSuccess(() ->
                    Component.translatable("command.questshop.coins_removed", -delta, target.getName(), after), true);
        }
        return 1;
    }

    private static int setCoins(CommandSourceStack src, ServerPlayer target, int value) {
        int after;
        try {
            after = CoinsService.set(target.serverLevel(), target, value);
        } catch (IllegalStateException e) {
            src.sendFailure(Component.translatable("command.questshop.no_team", target.getName()));
            return 0;
        }
        src.sendSuccess(() ->
                Component.translatable("command.questshop.coins_set", target.getName(), after), true);
        return 1;
    }

}