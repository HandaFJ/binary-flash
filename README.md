# 2進数フラッシュ暗算

[app_game.webm](https://github.com/user-attachments/assets/f3892022-fe2b-46df-a82f-7222e2bf4398)

次々に表示される2進数を足し合わせ、合計を10進数で答える Android アプリです。正誤と回答速度を記録します。

Kotlin と Jetpack Compose で作成しています。

## 遊び方

|<img width="1280" height="2856" alt="app_top" src="https://github.com/user-attachments/assets/6a33601e-1b62-4800-a72c-38f417f90128" />|<img width="1280" height="2856" alt="app_result" src="https://github.com/user-attachments/assets/b74b3138-e146-483c-9250-2588a6a3aaf1" />|<img width="1280" height="2856" alt="app_custom" src="https://github.com/user-attachments/assets/377527fe-bc5f-4dd6-bb33-8a422c13b308" />|
|:---|:---|:---|
|メイン画面|結果|カスタム画面|

1. 難易度を選ぶと、カウントダウンの後に出題が始まります
2. 表示される2進数を足していきます
3. 合計を10進数で入力して「確定」を押します
4. 結果画面で、正解・回答タイム・ビット分解を確認できます

## 難易度

| 難易度   | ビット数 | 出題数 | 表示時間    | 空白時間  |
| -------- | -------- | ------ | ----------- | --------- |
| 初級     | 3        | 4      | 1000ms      | 300ms     |
| 中級     | 4        | 5      | 700ms       | 200ms     |
| 上級     | 6        | 7      | 450ms       | 150ms     |
| カスタム | 2〜8     | 2〜20  | 150〜3000ms | 0〜1500ms |

カスタム画面では、0の除外、連続重複の防止、音、振動も切り替えられます。戦績（ベストタイム・連勝数・正解数）は端末内に保存されます。

## ビルド方法

Android Studio でこのフォルダを開き、Gradle Sync の後に実行します。

コマンドラインの場合:

```bash
# macOS / Linux
./gradlew :app:assembleDebug

# Windows
gradlew.bat :app:assembleDebug
```

APK は `app/build/outputs/apk/debug/` に出力されます。対応する Android のバージョンは `app/build.gradle.kts` を参照してください。

## 構成

```
app/src/main/java/com/example/binaryflash/
├── MainActivity.kt   # 起点と配色
├── model/            # データモデル、出題生成
├── storage/          # 戦績の保存（SharedPreferences）
├── audio/            # 合図音
├── haptic/           # 触覚フィードバック
└── ui/               # 画面と画面遷移
```
