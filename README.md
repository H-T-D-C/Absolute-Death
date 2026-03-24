# Absolute Death - Forge 1.20.1 Mod

`/kill` より強い処理で、対象エンティティを死亡処理を通さずに消滅させる Mod です。

---

## killコマンドとの違い

| 項目 | `/kill` | `/absolutedeath` |
|---|---|---|
| 不死のトーテム | 発動する | 死亡処理を通さないため実質無効 |
| ゾンビ化 (村人 -> ゾンビ等) | 発生する | 発生しない |
| アイテムドロップ | 発生する | 発生しない |
| 経験値オーブ | 発生する | 発生しない |
| 死亡アニメーション/サウンド | 発生する | 発生しない |
| Witherの特殊フェーズ | 条件により発生 | スキップして消去 |
| Wardenの怒り | 引き継がれることがある | ターゲット怒りを解除してから消去 |
| 処理タイミング | 死亡処理経由 | 即時 `discard()` |

---

## コマンド

```mcfunction
/absolutedeath <targets>
/absolutedeath radius <r>
/absolutedeath all
```

- `/absolutedeath <targets>`: 指定したエンティティを消滅
- `/absolutedeath radius <r>`: 実行者中心の半径 `r` ブロック内にいる、プレイヤー以外の `LivingEntity` を消滅
- `/absolutedeath all`: 現在ワールド内のプレイヤー以外の `LivingEntity` を消滅

> 権限レベル 2 以上 (OP) が必要です。

### 使用例

```mcfunction
# 最寄りのゾンビ1体
/absolutedeath @e[type=zombie,limit=1,sort=nearest]

# 半径50ブロック内
/absolutedeath radius 50

# ワールド内一掃
/absolutedeath all
```

---

## ビルド

### 前提

- JDK 17
- Minecraft 1.20.1
- Forge 47.4.18

### 実行コマンド

Windows (PowerShell):

```powershell
.\gradlew.bat build
```

macOS/Linux:

```bash
./gradlew build
```

生成物は `build/libs/absolutedeath-1.0-beta.jar` です。

---

## 開発実行

Windows (PowerShell):

```powershell
.\gradlew.bat runClient
```

---

## 技術メモ

中核は `AbsoluteDeathProcessor.obliterate()` です。

- `LivingEntity` に対して死亡ルートではなく直接除去ルートを使う
- `deathTime` の調整や一部特殊Mob向け処理を行ったうえで `discard()`
- `discard()` は `RemovalReason.DISCARDED` でエンティティを削除し、次のサーバー tick でリストから除外される

このため通常の死亡処理に紐づくドロップ/経験値/演出が発生しません。

---

## ライセンス

All Rights Reserved
