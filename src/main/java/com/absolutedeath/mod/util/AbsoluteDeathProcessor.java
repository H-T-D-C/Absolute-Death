package com.absolutedeath.mod.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.warden.Warden;

/**
 * AbsoluteDeathProcessor
 *
 * killコマンドとの違い:
 *  - killコマンド  : HPを-999などにして「死亡処理」を通す → 不死Totem発動・ゾンビ化・ドロップ発生
 *  - このクラス    : 死亡処理を一切通さず、存在を直接ワールドから除去する
 *
 * 具体的にやること:
 *  1. LivingEntity の場合、内部フラグを操作して死亡ループを防ぐ
 *  2. setHealth(0) ではなく discard() で即座にエンティティをワールドから削除
 *  3. ドロップ・経験値・死亡アニメーション・サウンドが一切発生しない
 *  4. Witherなど特殊ボスも同様に処理
 */
public class AbsoluteDeathProcessor {

    /**
     * エンティティを「絶対消滅」させる。
     * Player への使用は呼び出し側で弾くこと。
     */
    public static void obliterate(Entity entity, ServerLevel level) {
        if (entity == null || entity.isRemoved()) return;

        if (entity instanceof LivingEntity living) {
            obliterateLiving(living);
        } else {
            // 非LivingEntity (ボート・矢など) はそのまま discard
            entity.discard();
        }
    }

    private static void obliterateLiving(LivingEntity living) {
        // --- Step 1: 不死・再生系の無効化 ---
        // HPを強制的に0未満にしておく (ゾンビ化判定のヘルスチェックを回避するため)
        living.setHealth(-Float.MAX_VALUE);

        // --- Step 2: 死亡アニメーション中フラグを解除してループ防止 ---
        // (死亡アニメーション中に discard すると内部で二重処理が起きる場合があるため先にリセット)
        living.deathTime = 20; // 死亡アニメーション終了済み扱い

        // --- Step 3: ドロップ抑制 ---
        // LivingEntity#dropAllDeathLoot は死亡ダメージソース経由でのみ呼ばれる。
        // discard() はそのパスを通らないため、ドロップは自然に発生しない。

        // --- Step 4: Witherのシールド・爆発処理を無効化 ---
        if (living instanceof WitherBoss wither) {
            // Witherは特定HPで爆発するが、discard前にHPを0にしてそのフェーズをスキップ
            wither.setHealth(0f);
        }

        // --- Step 5: Wardenの振動検知・召喚処理を無効化 ---
        if (living instanceof Warden warden) {
            // 1.20.1系はclearAnger(Entity)のため、ターゲットがある時のみ解除する
            Entity target = warden.getTarget();
            if (target != null) {
                warden.clearAnger(target);
            }
        }

        // --- Step 6: タグ・乗り物の解除 ---
        // 乗り物に乗っていた場合はdismountする
        if (living.isPassenger()) {
            living.stopRiding();
        }
        // 誰かを乗せていた場合も降ろす
        living.ejectPassengers();

        // --- Step 7: 存在をワールドから完全削除 ---
        // discard() は Entity#remove(RemovalReason.DISCARDED) を呼び、
        // 次のサーバーTickでエンティティリストから除外される。
        // 経験値オーブの生成・死亡パーティクル・サウンドは一切発生しない。
        living.discard();
    }
}
