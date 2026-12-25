# Version compatibility policy

The project maintains a short hard-coded list of verified app versions per target (currently Instagram `461.0.0.0.65` and YouTube `21.51.370`, declared in `MetaCompatibilities`), each followed by a version-agnostic `AppTarget(version = null)` fallback so newer builds remain selectable experimentally. Pinned versions are added only after harness verification against that exact APK.

This is not proof that the bytecode patch is universal. Each target app can change its Application class, startup flow, storage behavior, or internal configuration loader. Therefore:

- Keep the package identity as the app selector.
- Use resilient structural discovery rather than fixed obfuscated class names wherever possible.
- Make runtime file writing idempotent and non-fatal.
- Detect failure and skip rather than crash the target app.
- Test current releases and record observed compatibility; pin a version only after harness verification against that exact APK.
- Do not describe the patch as fully universal until cross-version tests establish that claim.

The desired policy is universal-by-design with graceful compatibility checks, not a false guarantee that every future build will work.
