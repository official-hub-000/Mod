# Experimental compiled action audit

Audit of HubBook-MicroHub-experimental and MicroHub-experimental from release `hubbook-microhub-experimental-6df8f60fed77`.
Exact string occurrences outside Hush classes are compared with component intent-filter actions in the compiled MicroHub manifest. This is not a call graph: literals may not be intents sent to MicroHub; dynamic strings are not covered.

- Hush-listed rewritten or preserved action literals found: 21
- Of these, names not declared in any MicroHub component intent filter: 18
- A declaration does not prove a component is exported, accessible, implemented, correctly targeted, or secure.
- Registration, delivery, account login, coexistence, and security alerts remain untested.

| HubBook literal | Occurrences | Target declared | Original declared |
| --- | ---: | --- | --- |
| `com.google.android.c2dm.intent.RECEIVE` | 1 | True | True |
| `com.google.android.c2dm.intent.REGISTER` | 2 | True | True |
| `app.microhub.android.gms.auth.account.authapi.START` | 1 | False | True |
| `app.microhub.android.gms.auth.api.credentials.service.START` | 1 | False | True |
| `app.microhub.android.gms.auth.api.identity.service.authorization.START` | 1 | False | True |
| `app.microhub.android.gms.auth.api.identity.service.credentialsaving.START` | 1 | False | True |
| `app.microhub.android.gms.auth.api.identity.service.signin.START` | 1 | False | True |
| `app.microhub.android.gms.auth.api.signin.service.START` | 1 | False | True |
| `app.microhub.android.gms.auth.blockstore.service.START` | 1 | False | True |
| `app.microhub.android.gms.auth.GOOGLE_SIGN_IN` | 2 | False | True |
| `app.microhub.android.gms.auth.service.START` | 1 | False | True |
| `app.microhub.android.gms.clearcut.service.START` | 1 | False | True |
| `app.microhub.android.gms.common.telemetry.service.START` | 1 | False | True |
| `app.microhub.android.gms.fido.fido2.regular.START` | 2 | False | True |
| `app.microhub.android.gms.location.places.GeoDataApi` | 1 | False | True |
| `app.microhub.android.gms.location.places.PlaceDetectionApi` | 1 | False | True |
| `app.microhub.android.gms.safetynet.service.START` | 1 | False | True |
| `app.microhub.android.gms.signin.service.START` | 1 | False | True |
| `com.google.iid.TOKEN_REQUEST` | 2 | True | True |
| `app.microhub.android.gms.identitycredentials.service.START` | 1 | False | False |
| `app.microhub.android.gms.auth.api.phone.service.SmsRetrieverApiService.START` | 1 | False | True |

See `MICROHUB_ACTION_AUDIT.json` for the full machine-readable results.
