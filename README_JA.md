<div align="center">

  <img src="assets/strumma-logo-256.png" width="160" height="160" alt="Strumma ロゴ">

  <h1>Strumma</h1>

  <p>
    <a href="README.md">English</a> · <a href="README_JA.md">日本語</a>
  </p>

  <p>
    <strong>あなたの音楽を、美しく。</strong>
    <br />
    <em>Kotlin と Jetpack Compose で作られた、高速でプライバシーを重視し、細部までカスタマイズできる Android 向け YouTube Music クライアントです。</em>
  </p>

  <p>
    <a href="#features"><b>機能</b></a> •
    <a href="#screenshots"><b>スクリーンショット</b></a> •
    <a href="#building"><b>ビルド</b></a> •
    <a href="PRIVACY.md"><b>プライバシー</b></a> •
    <a href="#license"><b>ライセンス</b></a>
  </p>

</div>

<hr />

**Strumma** は Android 向けの音楽プレイヤーです。リスニングはプライベートに、インターフェースはすっきりと、再生は思いどおりに動きます。

Strumma は **Akumaki** が制作しています。Rukamori および ArchiveTune コントリビューターによる ArchiveTune（© Rukamori and the ArchiveTune contributors）の改変版であり、GNU General Public License v3.0 の下で配布されています。詳細は [NOTICE](NOTICE) を参照してください。

> [!IMPORTANT]
> **地域による制限:** お住まいの地域で YouTube Music が提供されていない場合、初回のデータ取得には対応地域に設定した VPN またはプロキシが必要です。

---

## 📸 スクリーンショット

<div align="center" id="screenshots">

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_2.jpg" alt="ライブ歌詞" width="30%" />
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_4.jpg" alt="リスニング統計" width="30%" />
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_5.jpg" alt="アーティスト" width="30%" />
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_6.jpg" alt="アルバム" width="30%" />
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_7.jpg" alt="プレイヤー" width="30%" />
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_9.jpg" alt="設定" width="30%" />

</div>

---

## ✨ 機能

<div id="features">

### 再生
- 複数アカウントへの対応とすばやい切り替え
- 広告なしの再生とバックグラウンド再生
- SponsorBlock 対応
- サインイン後にプレイリスト、高評価した曲、登録チャンネルを表示
- ローカルファイルとローカル曲の再生
- プレイヤーと通知のカスタマイズ
- Android Auto 対応
- 高速な起動と軽快な動作

### オーディオ
- EBU R128 ラウドネスノーマライゼーション
- USB DAC へのビットパーフェクト出力
- テンポ、ピッチ、再生速度の調整
- 曲間のクロスフェード
- イコライザー、システムイコライザー、空間オーディオとの連携
- ハイレゾ再生モジュール

### 歌詞と発見
- 同期歌詞と単語単位の歌詞
- 歌詞の翻訳、AI 翻訳、ローマ字化
- 周囲で流れている曲の認識
- いつでも見られるリスニング統計

### 同期とソーシャル
- Spotify からのプレイリスト取り込み
- ローカルと Google ドライブへのバックアップと復元
- YouTube Music アカウントとの連携
- Last.fm、Libre.fm、カスタムスクロブル
- ListenBrainz への履歴同期
- Discord Rich Presence（ビルド時に Discord アプリケーションを設定した場合）

### インターフェース
- Material 3 Expressive デザイン
- アルバムアートに基づくダイナミックカラー
- 11 種類のプレイヤースタイルと 8 種類のプレイヤー背景
- スマートフォン、タブレット、テレビ、車載に対応したレイアウト
- 再生中のアニメーションアートワーク

### カスタマイズ
- 再生とインターフェースの詳細設定
- 代替ランチャーアイコン
- ジェスチャーのカスタマイズ
- アニメーションとレイアウトの調整

</div>

---

## 🧩 モジュール

Strumma は、ファイル、直接 URL、カタログからインストールできる `.arch` プロバイダーパッケージに対応しています。パッケージ仕様、JavaScript API、設定スキーマ、ロスレスストリームの結果、パッケージ作成コマンドについては [モジュール作成ガイド](MODULES.md)（英語）を参照してください。

## 🛠️ ビルド

<a id="building"></a>

[ビルドとコントリビューションのガイド](CONTRIBUTING.md)（英語）を参照してください。外部サービス（アップデート確認、Discord Rich Presence、Listen Together、ニュース）は、ビルド時に設定しない限り無効です。必要な設定項目はガイドに記載しています。

## 🌍 翻訳

Strumma には ArchiveTune から引き継いだコミュニティ翻訳が含まれています。翻訳の修正は、`app/src/main/res/values-*` 以下のファイルを編集するプルリクエストとして歓迎します。

---

## 🙏 オープンソースへの謝辞

Strumma は多くのオープンソースプロジェクトと人々の成果の上に成り立っています。

- **ArchiveTune**（Rukamori とコントリビューター）: Strumma の派生元となったプロジェクト。
- **Metrolist**（Mostafa Alagamy）: ArchiveTune の基盤となったフレームワーク。
- **InnerTune**（Zion Huang）: 最初の YouTube Music クライアント。
- **SimpMusic**（maxrave-dev）: 歌詞 API プロバイダー。
- **BetterLyrics**（Boidushya）: 単語単位の歌詞、ユニゾン、アートワークプロバイダーへの対応。
- **Material Color Utilities**、**Read You**、**Seal**: ライブラリと UI のヒント。
- このコードベースに含まれる成果を残したすべての翻訳者とコントリビューター。

サードパーティライブラリとそのライセンスの一覧は、アプリの **設定 → 情報 → オープンソースライセンス** で確認できます。

---

## ⚖️ 免責事項

Strumma は独立したサードパーティ製クライアントです。
- Google LLC および YouTube とは提携していません。
- YouTube の技術的保護を回避するものではありません。
- 公式チャネルで音楽を購入し、アーティストを応援してください。

<a id="license"></a>

## ⚖️ ライセンス

Strumma は **GNU General Public License v3.0** の下でライセンスされています。全文は [`LICENSE`](LICENSE)、著作権と帰属については [`NOTICE`](NOTICE) を参照してください。

Strumma の改変部分の著作権は Akumaki に帰属します。
ArchiveTune のオリジナル部分の著作権は Rukamori および ArchiveTune コントリビューターに帰属します。

Strumma は ArchiveTune の公式リリースではなく、ArchiveTune のメンテナーによって承認されたものでもありません。
