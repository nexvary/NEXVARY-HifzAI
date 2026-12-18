# سجل حقوق المصادر والأصول — Third-party Content Register

This ledger does not grant rights. Records must be supported by upstream documentation or an explicit authorization.

| Asset / dataset | Version / origin | Owner | License / permission proof | SHA256 / provenance | Status |
|---|---|---|---|---|---|
| Full Quran canonical corpus | Tanzil Uthmani v1.1, source `dotquran/corpus/src/resources/uthmani.txt` | Tanzil Project | CC BY 3.0, verbatim no changes; preserve original notice and tanzil.net link | exact Git blob `9813920ae5afce9e50d2ac44562457e29bb4bfca` | **Imported; scholarly/display review pending** |
| Egypt/Saudi recitation audio | No production assets bundled | TBD | Not granted to this project | TBD | **BLOCKED** |
| Tafsir / translations | None bundled | TBD | TBD | TBD | **BLOCKED** |
| Third-party Quran font/imagery | None approved | TBD | TBD | TBD | **BLOCKED** |
| Demo Surah Al-Ikhlas fixture | 4 prototype verses | Reference: Quran.com/112 | Not a full approved edition | Unit test fixture only | **DEMO ONLY** |

Before any row is marked approved, provide the **precise asset and version**, verified source, license obligations for storage/redistribution/alterations, lawful usage scope, original text accuracy where appropriate, integrity hash and review date. Reference any separate rights file in `NOTICE.md`.

The repository's MIT license governs only code to which the project can grant MIT rights. It does not override a content owner or provider's rights.

## Verified font addition 2026-10-14
- Amiri Quran: upstream https://github.com/aliftype/amiri, commit d3d0c5cb6fe7196cb4a58608fc5c8ecd2e6e80fa; OFL-1.1; unmodified font and full license bundled. SHA-256 in NOTICE.md. Unicode coverage checked; Android visual inspection pending.
- Direct official Tanzil byte comparison: docs/OFFICIAL_CORPUS_COMPARISON.json. Full bytes match, without changing the existing asset. This is technical verification, not committee approval.

## Structural metadata
Tanzil official metadata 1.0, unmodified quran-data.xml, copyright and cc-by label preserved verbatim. Source and SHA-256 in NOTICE.md and QuranPartitions.kt. Used for 30 juz and 604 Madani page boundaries, not an assertion of identical printed-page layout. The source states cc-by without a version; clarification is a recorded final rights-review blocker.

## Academy console test tooling
Playwright 1.62.1 / playwright-core 1.62.1 (Apache-2.0) and optional macOS fsevents 2.3.2 (MIT) are pinned in `academy/test/package-lock.json`. They are development/test dependencies, not bundled in the Android APK. No third-party academy application code or audio/model assets are imported. Browser binaries are installed on the CI runner for tests, not redistributed with the app. See https://github.com/microsoft/playwright/blob/main/LICENSE .

## بحث الصوت بتاريخ 2026-10-15
لا تسجيلات خارجية مستوردة. وثائق المصادر وحدود التحقق في LOCAL_AUDIO_IMPLEMENTATION.md. ملفات WAV التي تولدها اختبارات Android نغمات اصطناعية مؤقتة من كود المشروع، وليست قرآنًا أو تسجيل شيخ أو مجموعة تقييم ASR، ولا تُحزم داخل تطبيق المستخدم.

## نموذج تفريغ تجريبي محلي
Whisper Tiny (أوزان MIT) وwhisper.cpp/ggml 1.9.5 (MIT) مثبتة الإصدارات والبصمات في LOCAL_ASR_MODEL.md. نُسخ الترخيص كاملة في assets، وإشعارات NDK الفعلية تُضاف أثناء البناء. الترخيص لا يثبت الدقة أو صلاحية الحكم على التلاوة؛ لا عينات كلام قرآني لتقييم مستقل، ولا اعتماد علمي. لا تسجيلات مشايخ مستوردة.

## 0.6.0-dev

[Internal scope, evidence and outstanding checks](LOCAL_060.md). Prior reports retain their original source scope. All release and submission gates remain blocked.

## 0.7 recording ledger
Zero authorized recordings. The executable register uses CatalogRecording and RecitationRights. Each recording requires its own row. Keep permission originals privately with the reviewer. Match the actual reciter, riwayah, verse, boundaries and bytes before enabling a row. Playback or offline permission alone cannot authorize distribution.

| Recording ID | Reciter ID | Surah and ayah | Riwayah | HTTPS source | Bytes and SHA-256 | License document | Playback and offline scope | Expiry and revocation | Reviewer approval | Reference review | Timing verified | Distribution document |
|---|---|---|---|---|---|---|---|---|---|---|---|---|

## 0.8 recording register
The single packaged source is app/src/main/assets/recitation-register.json. Zero approved items. tools/verify_recording_register.py runs before building. An import-only row must have no packaged file or distribution claim. A packaged row needs a separate distribution evidence digest and exact bytes under recitations. Require distinct opaque reviewer IDs and approval digests for rights and verse identity, active dated permission, matching reader and Hafs reference. Store source documents privately. The checks validate structure and consistency only. Off-device reviewers must verify identities, dates, evidence and listening results before any addition. Remove expired or withdrawn items from the active register and rebuild. Do not add private URLs or reviewer names.
