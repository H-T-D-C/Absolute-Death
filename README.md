# Absolute Death — Forge 1.20.1 Mod

敵モブを `/kill` より強力な処理で完全消滅させるMod。

---

## killコマンドとの違い

| 項目 | `/kill` | `/absolutedeath` |
|---|---|---|
| 不死のトーテム | **発動する** | 無効（スキップ） |
| ゾンビ化 (村人→ゾンビ等) | **発生する** | 無効 |
| アイテムドロップ | **発生する** | 発生しない |
| 経験値オーブ | **発生する** | 発生しない |
| 死亡アニメーション | **発生する** | 発生しない |
| 死亡サウンド | **発生する** | 発生しない |
| Witherの爆発フェーズ | **発生する** | スキップ |
| Wardenの怒り | **引き継がれる** | リセット |
| 処理速度 | 1Tick後死亡 | 即座に消去 |

---

## コマンド一覧

```
/absolutedeath <targets>      指定エンティティを消滅
/absolutedeath radius <r>     実行者の周囲r blocks内の全モブを消滅
/absolutedeath all            ワールド内の全モブを消滅
```

### 例

```bash
# 目の前のゾンビを消す
/absolutedeath @e[type=zombie,limit=1,sort=nearest]

# 半径50blocks内の全敵モブを消す
/absolutedeath radius 50

# ワールド全体のモブを一掃
/absolutedeath all
```

> **権限レベル2以上** (オペレーター) が必要です。

---

## ビルド方法

### 前提
- Java 17 (JDK)
- Forge MDK 1.20.1-47.2.0

### 手順

1. [Forge MDK](https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.2.0/forge-1.20.1-47.2.0-mdk.zip) をダウンロード・展開
2. MDKフォルダ内の `src/` を削除し、このリポジトリの `src/` に置き換える
3. `build.gradle`, `settings.gradle`, `gradle.properties` もこのリポジトリのものに置き換える
4. ビルド実行:

```bash
./gradlew build
```

5. `build/libs/absolutedeath-1.20.1-1.0.0.jar` が生成される
6. Minecraftの `mods/` フォルダに配置して完了

---

## 技術的な仕組み

`AbsoluteDeathProcessor.obliterate()` が核心。

```
通常の /kill の流れ:
  HPを0以下に → LivingEntity#die() → ドロップ/XP/アニメーション → remove()

Absolute Deathの流れ:
  HP操作 (ゾンビ化判定をスキップ) → deathTime=20 (アニメーション終了済みフラグ) 
  → discard() で DISCARDED 理由でワールドから即除去
  → 死亡ルートを通らないのでドロップ・XP・パーティクル・サウンドが一切発生しない
```

`Entity#discard()` は `RemovalReason.DISCARDED` でエンティティを削除し、
次のサーバーTickでエンティティリストから除外される。
これは Mojangが用意した「存在をなかったことにする」APIであり、
`kill` とは根本的に異なる削除パスを使っている。

---

## ライセンス

MIT
