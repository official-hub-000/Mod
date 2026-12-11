# Inputs needed for app and game adapters

Universal patches can be completed from the APK alone. App-specific DEX/resource patches cannot be implemented safely without real version fixtures.

## For each social app adapter

Provide:

- Exact APK version name and version code
- A legally obtained copy of that APK for local testing
- ABI and device/Android version for smoke tests
- The requested features in priority order
- Whether the adapter may require a fresh install
- A contact or process for reporting version regressions

Do not commit proprietary APKs to the public repository. Store fixtures in approved private storage and commit only hashes, structural signatures, and synthetic test data.

## For each game adapter

Provide:

- Package name and exact version code
- Game engine if known
- ABI list
- Asset paths and formats to override
- Whether the game uses anti-cheat or integrity checks
- Expected behavior for online and offline modes
- A legally obtained test copy

Anti-cheat bypass, license circumvention, account-security bypass, and piracy-related changes are out of scope.

## Definition of done for an adapter

- Exact supported versions are declared
- Unsupported versions fail before output is written
- Transformation has unit tests
- Signed output verifies
- Clean install and cold start pass
- Affected feature passes on a real device
- Stock behavior is documented
- Rollback and data-backup guidance is written
