# GitHub Copilot Instructions — OneTapSound

Follow [AGENTS.md](../AGENTS.md) as the single source of truth for rules, stack constraints, and workflow.

For deeper context:
- Architecture & OEM invariants: [docs/ARCHITECTURE.md](../docs/ARCHITECTURE.md)
- Current progress, handoff & ADRs: [docs/PLAN.md](../docs/PLAN.md)
- RAG / curated file map: [llms.txt](../llms.txt)

## Non-Negotiable Guardrails

- Never add `INTERNET` permission, commit signing secrets (`keystore.properties`, `*.jks`), or export the secret settings route.
- Keep `domain/` pure Kotlin (no `android.*` imports); follow MVVM + UDF with `sealed interface UiState`.
- Add every user-facing string and `contentDescription` to both `app/src/main/res/values/strings.xml` and `app/src/main/res/values-ru/strings.xml`.
- Do not hardcode UI values or generate/simulate icons in code; reuse `app/src/main/res/drawable/ic_*.xml` and theme tokens.
- Keep AGP `9.3.3` built-in Kotlin (no `kotlin-android`) and pin `kotlinx-serialization-json` at `1.9.0` while on Kotlin `2.2.10`.
- Preserve `ApplySoundProfileUseCase` order (`DND Off → Ringer → Volumes [SYSTEM→NOTIFICATION→RING] → Display/Feedback → DND On`) and secret gesture (`tap` + `9s` hold within `3s`).
