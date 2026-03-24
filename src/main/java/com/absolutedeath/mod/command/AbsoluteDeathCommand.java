package com.absolutedeath.mod.command;

import com.absolutedeath.mod.util.AbsoluteDeathProcessor;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Collection;

/**
 * AbsoluteDeath Command
 *
 * /absolutedeath <targets>
 *   - 対象エンティティをkillコマンドより強力な処理で即時消去する
 *   - 不死属性・ゾンビ化・ドロップ・経験値・死亡アニメーション等を完全無効化して除去
 *
 * /absolutedeath radius <r>
 *   - 実行者を中心に半径r内の全敵モブを消去
 *
 * /absolutedeath all
 *   - ワールド内の全敵モブを消去
 */
public class AbsoluteDeathCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {

        dispatcher.register(
            Commands.literal("absolutedeath")
                .requires(source -> source.hasPermission(2))

                // /absolutedeath <targets>
                .then(Commands.argument("targets", EntityArgument.entities())
                    .executes(ctx -> executeOnTargets(ctx,
                        EntityArgument.getEntities(ctx, "targets"))))

                // /absolutedeath radius <r>
                .then(Commands.literal("radius")
                    .then(Commands.argument("r", IntegerArgumentType.integer(1, 10000))
                        .executes(ctx -> executeRadius(ctx,
                            IntegerArgumentType.getInteger(ctx, "r")))))

                // /absolutedeath all
                .then(Commands.literal("all")
                    .executes(AbsoluteDeathCommand::executeAll))
        );
    }

    // --- /absolutedeath <targets> ---
    private static int executeOnTargets(CommandContext<CommandSourceStack> ctx,
                                        Collection<? extends Entity> targets) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();

        int count = 0;
        for (Entity entity : targets) {
            if (entity instanceof Player) {
                source.sendFailure(Component.literal(
                    "[AbsoluteDeath] プレイヤーには使用できません: " + entity.getName().getString()));
                continue;
            }
            AbsoluteDeathProcessor.obliterate(entity, level);
            count++;
        }

        if (count > 0) {
            final int removedCount = count;
            source.sendSuccess(() -> Component.literal(
                "[AbsoluteDeath] " + removedCount + " 体のエンティティを消滅させました。"), true);
        }
        return count;
    }

    // --- /absolutedeath radius <r> ---
    private static int executeRadius(CommandContext<CommandSourceStack> ctx, int radius) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();

        double cx = source.getPosition().x;
        double cy = source.getPosition().y;
        double cz = source.getPosition().z;
        double r2 = (double) radius * radius;

        int count = 0;
        for (Entity e : level.getAllEntities()) {
            if (e instanceof Player || !(e instanceof LivingEntity)) {
                continue;
            }
            if (e.distanceToSqr(cx, cy, cz) > r2) {
                continue;
            }
            AbsoluteDeathProcessor.obliterate(e, level);
            count++;
        }

        final int removedCount = count;
        source.sendSuccess(() -> Component.literal(
            "[AbsoluteDeath] 半径 " + radius + " 内の " + removedCount + " 体を消滅させました。"), true);
        return count;
    }

    // --- /absolutedeath all ---
    private static int executeAll(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();

        int count = 0;
        for (Entity e : level.getAllEntities()) {
            if (e instanceof Player || !(e instanceof LivingEntity)) {
                continue;
            }
            AbsoluteDeathProcessor.obliterate(e, level);
            count++;
        }

        final int removedCount = count;
        source.sendSuccess(() -> Component.literal(
            "[AbsoluteDeath] ワールド内の全モブ " + removedCount + " 体を消滅させました。"), true);
        return count;
    }
}
