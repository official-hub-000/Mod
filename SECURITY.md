# Security policy

## Reporting

Do not include APKs, signing keys, account data, or other sensitive material in a public issue. Open a minimal issue describing the affected component and impact, and request a private contact path.

## Security boundaries

- Input APKs are untrusted files.
- ZIP parsing enforces size, entry-count, path, expansion, and compression-ratio limits; these defenses still need independent audit and fuzz testing.
- Patch modules must fail closed on incompatible versions.
- Remote patch catalogs, if added, must be signature-verified.
- Downloaded patch code must never be executed without a separate, explicit trust model.
- Local signing identities must remain in app-private storage unless the user explicitly exports them.

The current prototype is suitable for development and controlled testing, not unattrusted batch processing at scale.
