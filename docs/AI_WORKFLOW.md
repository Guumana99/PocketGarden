# AI 駆動開発の進め方（Claude Code）

このプロジェクトは、仕様を 1 メッセージで渡し、AI が実装・テスト・エミュレータ確認・マージまで
行う形で進めてきた。そこで分かったことをまとめる。

## 1 回の依頼の流れ

1. `feature/<内容>` ブランチを切る。
2. 関係するコードを読む（全部は読まない。`grep` で場所を絞ってから読む）。
3. ドメイン → データ → UI の順に実装し、こまめにビルドする。
4. 関連するテストクラスだけ実行する。落ちたら「コードが悪いのか、期待値が古いのか」を必ず切り分ける。
5. エミュレータで見る。スクリーンショットは切り出して拡大してから確認する。
6. コミット → `git merge --no-ff` で `main` へ → ブランチ削除。
7. 報告する。**未確認の点と、仕様として決めた点を先に書く。**

## 依頼の書き方で効いたこと

- 番号付きの要件、守ること（「既存テストを壊さない」「画像は足さない」）、完了条件（「main にマージ」）を書く。
- テスト方針を書く（「全件は回さない。関連するものだけ」）。書かれていなければ全件を回すことになる。
- 曖昧な指示（「オープンするたびに報酬」など）は、両方の解釈を満たす形で実装し、報告で明示してきた。
- 同じ依頼文を貼り直すと、AI は「すでに実装済み」と判断して点検だけ行う。追加したい点があれば書くこと。

## コンテキストの管理

- 会話が長くなると前半は要約に置き換わる。**決まりごとは会話ではなくファイルに書く**
  （この 6 ファイルと、コード中の KDoc）。
- ドキュメントはすべて `docs/` にある。Claude Code が自動で読むのはリポジトリ直下の `CLAUDE.md` だけなので、
  `docs/CLAUDE.md` は**自動では読まれない**。新しいスレッドでは最初に「`docs/CLAUDE.md` を読んで」と伝える。
  ほかのファイルは必要なときに読ませる。
- 大きいファイル（`GardenCanvas.kt` は 1500 行超）は全体を読まず、`grep -n` で行番号を取って前後だけ読む。
- 永続メモ（`~/.claude/projects/.../memory/`）には「ブランチ運用の決まり」だけを入れてある。
  コードから分かることはメモに入れない。

## どのテストを回すか

| 触った場所 | 回すクラス |
|---|---|
| 作物の成長・天候・枯れ | `CalculateOfflineProgressUseCaseTest` `WitherAndWeatherTest` `RiverAndWeatherTest` |
| 日の区切り・時間帯・時間帯の光・天気の決め方と保存・ゲームの時計（#75） | `DaysAndWeatherTest`（＋季節の日数 `SeasonsTest`、生き物の時間帯と雪 `CreatureVisitTest`） |
| 地面・建物の絵（アンカー・倍率・アトラスの大きさ）、建物の向き、風車の羽根 | `BuildingArtTest`（＋数を見る 4 クラス、効果 `ShopAndEffectsTest`、見本の庭 `OnboardingTest`） |
| 収穫のしかた（単発・連続）・枯れた作物の撤去・DB v13 | `HarvestTypeTest`（＋絵 `BundledArtTest`、稼ぎの規則 `ProgressionTest`、作物を増減したら数を見る 4 クラス） |
| 配置・水やり・収穫・購入 | `GardenActionUseCasesTest` `HoeTest` `FloorAndFenceTest` `GroundsAndRocksTest`（地面どうしの接し方、岩と芝生） |
| ショップ・価格・解放・建物効果 | `ShopAndEffectsTest` `ProgressionTest` |
| 図鑑 | `CollectionTest` |
| 肥料で栄養がゆっくり満ちる（`Soil.levelAt`）・その演出（`FeedingLook`）・DB v21 | `SoilTest` `FeedingLookTest` `MigrationSchemaTest`（＋状態の計算 `GardenActionUseCasesTest` `OnboardingTest`） |
| 建築・解体・移動 | `ConstructionTest` `StoreObjectTest` |
| 庭の拡張の導線（お便り・工房の板・広げる） | `ExpansionGuideTest`（＋拡張の規則 `SymbolBuildingTest` `ProgressionTest`、手紙 `PostTest`） |
| ショップ（3 軒の店・棚・カード・購入・所持数・一言の札・ボーナスの札・文言） | `ShopShelvesTest` `ShopStageContentTest`（Robolectric）（＋購入の規則 `ShopAndEffectsTest` `SymbolBuildingTest`） |
| 編集モード・模様替えの規則・パネルのボタン | `GardenLayoutTest` `ObjectStatusPanelTest`（Robolectric）（＋グリッド表示 `CameraModeTest`） |
| シンボル建物・庭の拡張 | `SymbolBuildingTest`（＋数を見る `ProgressionTest` `CollectionTest` `StoreObjectTest` `ShopAndEffectsTest`） |
| 建物の裏の判定・半透明・タップ位置 | `OcclusionTest` `IsometricEngineTest` `TapTargetsTest`（吹き出し・建物のタップ） |
| 大きい建物と手前の物・生き物の描く順（`FootprintOrder`） | `FootprintOrderTest`（＋生き物が足場から離れる `CreatureMotionTest`） |
| 屋根・ベンチ・岩の雪（`SnowCover` `PictureSnow`）、縁の雪（`EdgeSnow`） | `SnowCoverTest` `EdgeSnowTest` `HutFlipTest` `WellFlipTest` |
| タイトルの前回の庭の絵（`TitleSnapshot`） | `TitleSnapshotTest` |
| #book60 の作物 4 種・苔・かかし・バードバス・うさぎ（白い冬毛）・かたつむり | `Book60Test`（＋生き物の表 `CreatureVisitTest` `CreatureMotionTest`、数を見る 4 クラス、図鑑の試算 `BookUnlockPaceTest`） |
| 通知の予約・設定の連動・権限の判定 | `NotificationsTest`（＋設定の保存 `SettingsRepositoryTest`） |
| 生き物の来訪・組み合わせ表 | `CreatureVisitTest` |
| ことりの移り歩き（FB1125：15〜40 秒ごとに柵の上・別の止まり場所・地面へ。`planBirdTour`） | `BirdTourTest`（＋`CreatureMotionTest` の金型 `GOLDEN_PRINTS`） |
| 持ち物の枠を買って増やす（FB1125：`BagExpansion`、1 枠 99 個） | `BagExpansionTest` `BagShelfTest`（工房の棚の 1 マス）（＋`ConstructionTest` `StoreObjectTest` `GardenActionUseCasesTest`） |
| お店のメッセージの消え方（下の札は 4 秒、ポップアップと同時に出さない：`CounterLine`） | `CounterLineTest` `FieldFeedbackTest` `PolishTest` |
| 生き物の動き（経路・入れないマス・ポン・飛来）、止まる場所（`CreaturePerches` `PlantTops`）・描く順、`CreatureSprites`、生き物の絵（`creatures_0.png`） | `CreatureMotionTest` `CodeArtTest` `AssetLedgerTest` |
| FB1114：白うさぎを呼ぶ・苔の育ち（`MossPatches`、DB v22）・作物の縮み・コテージの雪 | `Fb1114Test`（＋`CreatureCallTest` `MigrationSchemaTest` `CalculateOfflineProgressUseCaseTest` `EdgeSnowTest` `SnowCoverTest` `CropScaleTest`） |
| 自然メモの記録・DB（v8 の SQL とスキーマの一致） | `NatureNotesTest` |
| 生き物の季節の条件・自然メモの「あたらしい」・DB v11 | `NatureNotesEngineTest`（＋表の網羅 `CreatureVisitTest`） |
| リワード・1 日の回数 | `RewardTest` |
| 雨雲（状態・雨粒・光）、雨のあとのきらめき | `RainCloudTest`（＋画面の組み立て `PolishTest` `CameraModeTest`、アイコンの並びと広告の状態 `FieldFeedbackTest`） |
| 図鑑の絵の拡大 | `PictureZoomTest` |
| デバッグの「生き物を呼ぶ」 | `CreatureCallTest` |
| デバッグの「図鑑をすべて登録」 | `FieldFeedbackTest` |
| 川の流れ・岸の部品、石・橋・色変え・ベンチの向き | `ArtImportTest`（＋描画 `BundledArtTest` `AssetLedgerTest`） |
| 柵・縁石の種類と連結 | `FenceKindsTest` `FloorAndFenceTest` `FenceAutotileTest` |
| 風・影・耕した土 | `AtmosphereTest` `FlowAndSoilTest`（＋つながった畑・芝生の明暗・作物のアンカー `ConnectedGroundTest`） |
| 雨・雨乞いの粒 | `RainFieldTest` |
| 作物の絵の土の山の除去・アトラスの組み立て | `python -m unittest discover tools`（`test_asset_packer.py`） |
| カメラ・座標変換 | `IsometricEngineTest` `CameraModeTest` |
| 画像・アトラス・`tools/` | `BundledArtTest` `AssetPipelineTest` `WebpArtTest`（＋台帳 `AssetLedgerTest`）。絵は原本 `art/png/` に作り、`python tools/webp_art.py` でアプリの WebP に（`ASSETS.md`） |
| アセット台帳（`docs/ASSET_LEDGER.md`）、作物・ショップの品・生き物・アイコン・音の増減 | `AssetLedgerTest` |
| 上部の札（1 行に収める・文字の上限） | `TopStatusBarTest` |
| 文言・レイアウト・トースト | `PolishTest`（＋文言を見る `StoreObjectTest` `BundledArtTest`、文節の折り返し `PhraseLineBreakTest`、「」と吹き出し `WordingFb1111Test`）。文をまとめて直したら、エミュレータで `--ez audit_text true`（`TextAudit`）を流して `files/text_audit.tsv` を見る |
| 設定・音・BGM の曲の選び方と切り替え | `SettingsRepositoryTest` `AudioManagerTest`（時計の改ざん検出は #75 で廃止、`TimeTamperDetectionTest` も削除） |
| 設定画面・メニューの部品（Compose UI テスト、Robolectric） | `SettingsContentTest` `CozyComponentsTest` |
| タイトル・スターターガーデン・チュートリアル・機能の段階解放・季節・導きの間の道具の制限 | `OnboardingTest`（＋おくりもののダイアログ `GiftDialogTest`） |
| 庭の倍率の保存 | `SettingsRepositoryTest` `IsometricEngineTest` |
| もちものの並び替え・タブ・入手の記録（DB v9） | `InventorySortTest`（＋設定の保存 `SettingsRepositoryTest`） |
| ポストのアーカイブ・既読・ヒントと入荷のお便り（DB v12） | `PostTest`（＋季節の手紙 `SeasonsTest`） |
| 温室の連結・扉・屋根・壁のタップ・中の作物の大きさ | `GreenhouseLayoutTest` `GreenhouseDoorTest`（＋ボタン `ObjectStatusPanelTest`、DB `MigrationSchemaTest`）（＋タップ `TapTargetsTest`、絵 `BuildingArtTest` `AssetLedgerTest`、値段 `ProgressionTest` `ShopAndEffectsTest`、1 日の稼ぎ `ProgressionPaceTest`） |
| 四季・お便り・旬のショップ・植え付け制限・温室（DB v10） | `SeasonsTest`（＋棚や数を見る `ShopAndEffectsTest` `ProgressionTest` `CollectionTest` `HoeTest`） |

アイテムや図鑑ページを**増減**したら、数を固定値で見ているテストが落ちる
（`ProgressionTest` `CollectionTest` `StoreObjectTest` `ShopAndEffectsTest`）。これは期待値の更新でよい。

### テストの癖

- 枠を `InventorySlot(...)` と丸ごと比べるテストは、入手の通し番号を外して比べる（`slot.contents()`、`GardenActionUseCasesTest.kt` の末尾）。

- テスト用の偽リポジトリ `FakeGardenRepository` は `GardenActionUseCasesTest.kt` の末尾にある（`till()` `discover()` `progress` など）。
  `GardenRepository` にメソッドを足したら、ここにも足す。
- UI は Compose の実機テストが無い。代わりに、**計算を純関数に切り出してテスト**する
  （`Wind` `Daylight` `SoilTexture` `CameraFrame` `popScale` `RiverAutotile.frameFor`）。
  描画関数そのものは、ソースを文字列として読んで「〜を呼んでいない」を確かめるテストがある（`PolishTest` `CameraModeTest`）。
  リファクタリングで関数名や並びを変えると、これらが落ちる。
- JVM テストには `javax.imageio` がコンパイル時に見えない。画像を読むテストはリフレクション経由（`BundledArtTest` の `Picture`）。
- `SettingsRepositoryTest` の「observers are told about each change」は、まれにタイミングで落ちる。再実行で通る。

## 環境の落とし穴（Windows 11 / Git Bash）

### シェル

- 既定の `java` は 1.8。`JAVA_HOME` を JDK 21 に向けてから Gradle を呼ぶ（`CLAUDE.md` 参照）。
- **ヒアドキュメントの中にアポストロフィ（`'`）があると失敗することがある**（`<<'EOF'` と引用しても
  「unexpected EOF while looking for matching」で止まった）。Kotlin のコメントや英文に `'` が
  あるなら、スクリプトはヒアドキュメントではなく**ファイルとして書いてから実行**する。
- `python -c "..."` の中で Windows パスにバックスラッシュを書かない。`cygpath -w` で渡し、スクリプト側は `sys.argv` で受ける。
- 待つときは `ping -n <秒> 127.0.0.1 >/dev/null`。`sleep` は使えない。
- Bash ツールは呼び出しごとに作業ディレクトリが戻ることがある。毎回 `cd` を絶対パスで書く。
- Python は `$HOME/AppData/Local/Programs/Python/Python312/python.exe`（Pillow、numpy 入り）。

### ファイルの編集

- 既存ファイルの書き換えは、**完全一致を確かめてから置換する Python スクリプト**が確実だった
  （`assert s.count(old) == 1`）。一致しなければ何も書かずに止まるので、半端な状態にならない。
- ただし 1 つのスクリプトで複数ファイルを順に書くと、途中の失敗で**前半だけ適用**される。
  失敗したら `git status` で適用済みを確かめ、残りだけを流し直す。
- 改行コードは CRLF と LF が混在しうる。読むときに `\r\n` → `\n` へ正規化し、`newline="\n"` で書く。
- Write ツールは「読んだ後に変更されたファイル」への上書きを拒む。その場合は置換スクリプトか Edit を使う。

### エミュレータ

- 起動：`emulator.exe -avd Pixel_10 -no-window -no-audio -no-boot-anim -no-snapshot-save`（バックグラウンド）。
- `adb` は必ず `-s emulator-5554`。USB の実機が繋がっていることがある。
- 起動直後はアプリが重く、**最初の数回のタップは取りこぼす**。起動後 50〜60 秒待ち、
  結果をスクリーンショットで確かめてから次へ進む。
- 起動するとまずタイトル画面。「はじめる」は y≈2034、「つづきから」は y≈2195（初回は灰色）。
  新しい庭は 11×11 の更地で何も置かれていない（#79）。チュートリアルは練習用の庭で進む：ようこそ→中央 (5,5) をクワで 2＋2 回→ショップでミントの苗→植える→水→肥料→時間を進める→収穫。終えるか「とばす」と、中央におくりものの箱が置かれる。
  導きの間はその段階の道具しか押せない（#46）。
- コテージ（Lv.6）など後半の物を試すときは、開発者メニュー（🛠）の「+500 コイン・Lv+1」を押す。温室（Lv.18）は 17 回。季節は「次の季節へ」で進める。
  建築を待たずに完成させるには「+1 時間」（建築の残り時間も進む）。#43 から井戸・風車・小屋は 1 回、コテージは 2 回押す。
- 画面は 1080×2424（420dpi）。新しい庭（11×11、既定倍率 ×0.55、中央）のマスの中心は `x = 540 + (gx - gy) * 92.4`、`y = 1213 + (gx + gy - 10) * 46.2`
  （2026-10-24 に実測。(0,0)・(10,10)・(8,3)・(2,7)・(3,6)・おくりものの (5,5) をタップして選択パネルの「マス (x, y)」で一致を確認。画面に入るのは |gx - gy| ≦ 5 のマス。広げた 13×13 では未測定）。
  下部ツールバーは y≈2242（絵文字 2183〜2256・文字 2256〜2302 の中ほど。y≈2270 でも文字の上で押せる）、x はクワ ≈278、持ち物 ≈635、ショップ ≈803（2026-10-24 の `uiautomator dump`。肥料は ≈456）。
  画面の手直しでまた変わりうる。ずれたら `uiautomator dump` で取り直す。
- エミュレータのデータは起動ごとに初期状態に戻っていた。そのため**旧データからの移行はエミュレータでは確かめられていない**。実機への上書きインストールで確認する。
  また、起動すると**アプリが古い APK に戻っていることがある**（2026-10-24：10-20 に入れた版と、そのときの庭で立ち上がった）。確認の前に必ず最新の APK を作って入れ直す：
  `timeout 560 ./gradlew assembleDebug --console=plain` のあと `adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk`。
  入ったかは `adb -s emulator-5554 shell dumpsys package com.studioguu.miniaturegarden | grep lastUpdateTime` の時刻で確かめる。
- 1 秒未満の演出（フェード、弾ける演出、風）は、スクリーンショットでは確認できない。
  連続撮影の差分で「動いている」ことまでは言えるが、見た目の良し悪しは実機で見てもらう。
- 動画解析の道具（ffmpeg、OpenCV）は入っていない。
- `-no-window` で起動したエミュレータは描画がとても遅い（#70：3.2 倍に拡大したタイトルの庭で 1 フレーム約 0.6〜0.7 秒、`dumpsys gfxinfo`）。
  フレームの重さの比較や、動きの滑らかさの確認には使えない。短い動き（0.4 秒のポンなど）は、確認用の一時パッチで時計を遅くして連続スクリーンショットで見た。
- 生き物の確認：スターターガーデンに柵は無くなった（#28）。「ことり」の条件（ベンチと柵 3 本）は自分で柵を置いてそろえる。
  来るかどうかは 5 分ごとの抽選（50%）なので、長いと 10 分以上待つ。来たかどうかは図鑑の「いきもの」タブで確かめるのが確実（トーストは数秒で消える）。
- 画面の操作は座標より文字で探す方が確実：`uiautomator dump` で text / content-desc の bounds を取り、その中心をタップ。
  Git Bash では dump も `MSYS_NO_PATHCONV=1` を付ける（`/sdcard` が書き換えられる）。レベルアップの札は開発者メニューの上に出るので、「OK」→「+500 コイン・Lv+1」を繰り返す。
- 通知の確認：柵（建築 20 秒）を置いてホームに戻り、30 秒ほど待って
  `adb -s emulator-5554 shell dumpsys notification --noredact | grep -A3 miniaturegarden`。通知欄は `cmd statusbar expand-notifications`。
  Git Bash では `MSYS_NO_PATHCONV=1` を付けないと `/sdcard/...` などのパスが書き換えられる。

## 報告の書き方

- 最初にマージ先のコミットとテスト件数。全件を回していないなら、そう書く。
- 次に、**確認できていないこと**と**依頼と違う点・自分で決めた点**。
- そのあと、項目ごとの内容。ファイル名の羅列ではなく、動作を書く。
- 既存テストを書き換えたら、件数と理由を書く。
- 依頼文の前提が事実と違うとき（存在しないファイル名、すでに実装済みの機能、使っていない画像）は、
  合わせずに指摘する。
