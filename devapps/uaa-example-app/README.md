#  How to run this uaa-example-app for various authentication type(s)

Ready-to-use profiles (including spring-group) are defined in the format: uaa_\<auth-type>_\<mode>
* **auth-type** are: anonymous, local, apikey, certificate, ldap, oauth2, oauth2_jwt, oauth2_opaque, oauth2_multi_tenants, saml, saml_custom_metadata, pat, pat_keycloak
* **mode** is optional.
    + If it is not defined, advanced principal extension's api(s) are used.
    + If it is defined as **basic**, only uaa-authentication's api(s) are used.

For example:
* uaa_local
* uaa_local_basic
* uaa_oauth2
* uaa_oauth2_basic

The application is able to run all authentication types simultaneously using the profile **uaa_all_types** or **uaa_all_types_basic**

> **_NOTE:_** The mode **basic** and principal extension are mutual exclusion, they cannot be used together even with different auth-types. For example, it's not possible to use uaa_local_basic and uaa_ldap together.


For quick run there is possibility to run it without profile which means **LOCAL** authentication type.

    gradle startExampleApp


## Start application:

1. All auth-types profile:

   gradle startExampleApp

2. **oauht2** auth-type using jwt follow:

   gradle startExampleApp -Pprofiles=uaa_oauth2

3. **saml** auth-type with uaa-backend enabled:

   gradle startExampleApp -Pprofiles=uaa_saml,uaa_backend

### **API KEY** authentication:

Below is base64 certificate string, we can use for testing.

LS0tLS1CRUdJTiBDRVJUSUZJQ0FURS0tLS0tCk1JSUZrRENDQTNpZ0F3SUJBZ0lVU0loV3hEYllJUGZkU0pHZjB6UHhwa20xTE9vd0RRWUpLb1pJaHZjTkFRRUwKQlFBd2NERUxNQWtHQTFVRUJoTUNSRVV4RXpBUkJnTlZCQWdNQ2xOdmJXVXRVM1JoZEdVeER6QU5CZ05WQkFjTQpCazExYm1samFERU1NQW9HQTFVRUNnd0RUVWROTVJRd0VnWURWUVFMREF0RVpYWmxiRzl3YldWdWRERVhNQlVHCkExVUVBd3dPVkhKaGFXNXBibWRUWlhKMlpYSXdIaGNOTWpNeE1UQXlNVGN5T1RBeVdoY05NelV3TVRFNU1UY3kKT1RBeVdqQm5NUXN3Q1FZRFZRUUdFd0pFUlRFVE1CRUdBMVVFQ0F3S1UyOXRaUzFUZEdGMFpURVBNQTBHQTFVRQpCd3dHVFhWdWFXTm9NUXd3Q2dZRFZRUUtEQU5OUjAweEZEQVNCZ05WQkFzTUMwUmxkbVZzYjNCdFpXNTBNUTR3CkRBWURWUVFEREFWaFpHMXBiakNDQWlJd0RRWUpLb1pJaHZjTkFRRUJCUUFEZ2dJUEFEQ0NBZ29DZ2dJQkFPdTAKUFZQKzZaWGRGOHZ5ek5nbDBFa01Zd2hnTmRHK0pHY1dWOFpRZkZTSkRRZWJ2eE1Pcnkva2Q2Yy9nWk94RjM1TgpDaURHZ2lIOE5ZbStha2JiY01rOU5vckRWZUhsSXAvWlZmZi9GV05HY09YRUNKYUhDVVNzQ2FJWmFJdlR3THhRCkFaOXdudEUwdzU0SHpCWGZZeVI0dVVlY3V4RnhGSzluaHdOMi9yYkkybGlLNHFuUm1sZFI5QlhHWlkyWXN3V28KTkFuWGcvbnpYbm1DYWh3NGpxcXV4N0R3UWdpWnEyTnZ0cUtaU21ndXpTRFRvRzc4L2pqSzFzUTZqSHVUQmUzRwo0QTV1WTFkeWxxbEhzcHYvNVZXSXpoNEplL20zQi93NWgzemVzT0haejB1cUlPekZWQytuOTFpM3JIWkZ1eDVSCnpOUjg1ZVIwMERydllITzRrTENHRHkyMnJjSGJObE05RVd3RXVEOGh6RkNjbnk2VGNwMlR0U09ON2tnd2VycFgKR1FPZWJsaXNmNDJJQ1MxdEhUWWh6TCs2Mk16cUFpMzRVRGZQemdVNnJKOHY3TTRsSS8vdjcwSWsvbUtNWHdWWgpadndzMXRzQXNxelU4VGtJOEg5aVNuWHpYTTFBak9OQkJoK1VZT3FTOCt1N0FSdHZlMk0rVDF3Yll4d3hDRFFtCjNVNGgvdlo5Ym5raXpOM1RRbFVzcjFCNDYvT3RKRHRxeU9QTVprdUdvajdLNlN6RmcrN3NQK1N3UW56eExiMmUKeitOeVhWTzRNaE9uVGhYZDFIQ2gxVEZhaHdUT2FiQTI4emMwUGhXSjZTTmdVVW1UZ21hZGw3QUwrUVR1ODlKTApLRkVaVEZYUnVWSEFibnBrQlBPQ1c1K256R0JuQ0t0UHNVNGFIS2VEQWdNQkFBR2pLekFwTUJnR0JTcUNGSUVBCkJBOE1EVUZrYldsdUxFMWhibUZuWlhJd0RRWUZLb0lVZ2dBRUJBd0NWazR3RFFZSktvWklodmNOQVFFTEJRQUQKZ2dJQkFGSVArcmtvd2xpNmhRb3VEb0tkS2VGVTNXOExHZTZadjhBK29sUjFQWG1lbWJOUE9Wek9Wb0xRQ3dRbApFdjRVTWZiMktpdUkxdUpzOE5XU0lVNk1ybDd0SHJ6YUxJOW43ZllqcWZmRDAzSVJSeGs0aXl6YWxsN1VVRzJKCm9JdEZDOEluRnBreXR2Q00zWmhyMmw3eHpZNFhINGJRMkJuYWlnWlp3VTJDWGFlZGVhaU5GYmZjUU1RUE1ZUHMKM2Yrako4VzF3dmo3QUg2WHZMZms4WUZYY25PdElyalBsRUc4cFU1Y0R6MmpiOXYzb0JEY01OOHB6M3N3eE1Hcgo2K2UrdXFjNk9ObGEwNVR4UFpNajhaQm9uT3YrUGdROTU5Qi9jYnMycVhqYkVQUGRxVWpTV0tVV1hIR3o3cUI5CjNTN3FQZUg5RnpYSGNSS3YrUjVFV0hCMStoWGhDVVQ0bThUdHVoZDlsU0Q3cjJ1VVF0TmRXMkovWTBLaUVkalcKa01ENjVQZHhrd00yOW1Sa2J5dkgzMlROWXVDRWRMV0gzWFFnbDZqcnUwajRrSEI4WWdhajZiMnhIQUh6eGxJbApBemd3TVhEd2traklxVk5oa3BHRnIzVXNCZUFKZmJCZmYrK0J0czBkb24xRUpaVDF3UG5QeFlUclZjekQyTjdMClRLRDdXb3M1VHBQSDEvZitzQ1dYak5HU3ZrNmJFekExclBjbXlxV1k4U0VReG55NmtJUk51THpPR05wSHUxQmIKRWdaMEdhMnZvaWpzRkQvVVhwRmtHL0NHMDBRalRTbUN1cFVzK3c5R1FUdHhkclhKSHQwOVhlY0Q1Tjl6cmo2UwpMbVlOZmZBSHhFQ1JqSkk3SWdwa2hoOWV6MGI1TGpRcE5zUkpUMFN0MzZRdit5V1oKLS0tLS1FTkQgQ0VSVElGSUNBVEUtLS0tLQ==

### **PERSONAL ACCESS TOKEN (PAT)** authentication:

    gradle startExampleApp -Pprofiles=uaa_pat

A PAT cannot create itself, so the `pat` profile activates **LOCAL** next to **PERSONAL_ACCESS_TOKEN**: sign in with
`admin/admin`, then open the token screen from the user menu (entry *Personal access tokens*) of the example client at
http://localhost:3000.

What the profile demonstrates:

* **Own storage.** `JpaPatTokenStore` (`authentication/pat`) persists tokens in the H2 database of the `embedded_db`
  profile through `PatTokenEntity` / `PatTokenRepository`. UAA's in-memory store is for development only — since
  `JpaPatTokenStore` is a `@Component`, it replaces the `@ConditionalOnMissingBean` default. Table `pat_token` is created
  by Hibernate; the immutable columns (`token_id`, `secret_hash`, `username`, `created_at`) are mapped
  `updatable = false`. Inspect the rows at http://localhost:8080/console (JDBC URL `jdbc:h2:mem:security_permission`,
  user `sa`, no password) — an in-memory database, so every restart starts from an empty table.
* **Cached token storage.** `pat.cached-token-storage=true`, so UAA wraps `JpaPatTokenStore` in its caching decorator
  and the per-request `findById` no longer hits the database; the BCrypt comparison still runs on every request. Both
  cache names are registered in `spring.cache.cache-names` (see `config/application.properties`) because UAA looks them
  up by name and defines **no TTL** — the application owns the lifetime. `patTokenCache` is mandatory in this mode and
  the startup fails fast without it; `keycloakUserRecordCache` is optional and its absence only costs an Admin API call
  per request. Revocation evicts the entry, so it takes effect at once on this instance — across instances the delay is
  the TTL. `PatCacheConfiguration` is where this application makes that decision: 5 minutes for `patTokenCache`, one
  minute for `keycloakUserRecordCache`. Spring Boot creates the caches named in `spring.cache.cache-names` with the
  JCache default configuration, which never expires, so a `JCacheManagerCustomizer` replaces the two of them — it runs
  after the caches exist, hence destroy and re-create.
* **Scheduled clean-up.** `pat.cleanup.enabled=true` registers UAA's `PatTokenCleaner`, which calls
  `PatTokenStore.deleteExpired(cutoff)` on the cron of `pat.cleanup.cron` — every two minutes here instead of UAA's daily
  midnight default, so a revoked or expired row can be watched disappearing from the H2 console. The job is off in UAA by
  default, and the cutoff it passes is `now - pat.cleanup.retention` (UAA default 30 days, 5 minutes in this profile),
  counted from `expiresAt` for an expired row and `revokedAt` for a revoked one. That grace period exists because an
  expired token keeps showing up in its owner's token list — the listing is where they read why their client stopped
  working. `JpaPatTokenStore` deletes both kinds of row, same as UAA's in-memory default; a deployment that has to prove
  who held which token implements the method as a report instead. Expired and revoked tokens never count against
  `max-tokens-per-user` either, so the cap only ever counts tokens that still work.
* **Whitelist.** Only `/loadAllCompanies` and `/loadProductDocuments` accept a PAT. The management endpoints under
  `/pat` are deliberately **not** whitelisted, so a leaked token can neither mint new tokens nor
  revoke its own traces.
* **Drop-in UI.** `<UaaPatManagement />` from `@com.mgmtp.a12.uaa/uaa-authentication-pat-ui` is mounted in both client
  flavors — nothing is added to the Redux store, no saga is registered. It is passed `allowNonExpiring={false}` and
  `defaultLifetimeDays={30}`, mirroring `pat.allow-non-expiring` and `pat.default-lifetime` above: no endpoint publishes
  those settings, so the create dialog only knows the lifetime is mandatory (and starts at 30 days) because the project
  says so. The token list holds no revoked tokens — the endpoint leaves them out, since a revocation is permanent.
* **Using a token.** The "Use a token" panel below the token list sends `Authorization: PAT <token>` to
  `/loadAllCompanies` with a plain `fetch`, i.e. without a session cookie — what a CI job or a script does.

#### Keycloak-backed principals

    gradle startExampleApp -Pprofiles=uaa_pat_keycloak

A token stores nothing but its owner's username, so every request has to look that user up somewhere. The example ships
both answers and switches between them with `uaa.example.pat.keycloak-principals`:

| value | roles and attributes come from | active beans |
| --- | --- | --- |
| `false` (profile `pat`, default) | this application's local user store (`users/local_users.yaml`) | `LocalUserPatGrantedAuthorityConverter`, `PatPropertyExtractor` |
| `true` (profile `pat_keycloak`) | the `UAARealm` of the local Keycloak | `uaa-authentication-pat-keycloak` |

`uaa-authentication-pat-keycloak` is a dependency in **every** profile, but its auto-configuration only activates once
`…pat.keycloak.auth-server-url` is set, which the `pat_keycloak` profile does. The example flag exists because both
sides cannot run together: the Keycloak converter is `@ConditionalOnMissingBean(PatGrantedAuthorityConverter.class)`, so
the local one would silently win.

Reading the realm needs **no client registration and no client secret** — authentication goes through Keycloak's
built-in public `admin-cli` client with the password grant. The realm import (`devapps/deployment/mnt/keycloak/UAARealm.json`)
contains a dedicated user `pat-reader` / `pat-reader` that holds nothing but `view-users` and `view-realm` of the
`realm-management` client, i.e. read-only access; `config/application-pat_keycloak.properties` points at it.

Both sides yield the same authorization result for `admin`, which is the point of the demonstration: the realm user
carries the realm roles `Manager` and `Admin` and the attribute `nationality=VN`, matching the local user entry, so
`/loadAllCompanies` answers 200 either way. To see the difference, change the roles of `admin` in the Keycloak console
and repeat the request — the existing token follows, because it carries no authorities of its own, as soon as the
`keycloakUserRecordCache` entry is gone — which takes at most the **one minute** `PatCacheConfiguration` sets as its
TTL. That minute is exactly the window in which a role change in Keycloak is not yet effective. UAA defines no TTL on
purpose: how stale a cached authorization decision may be is a deployment decision.

The same holds for the account itself, not only for its roles: switching `admin` to **disabled** in the Keycloak console
— or deleting the user — makes every token of that user answer 401 within the same minute, without any token being
revoked. That is `KeycloakPatPrincipalConverter`: it extends the default `PatPrincipalConverter` and rejects the request
with a `DisabledException` before building a principal at all. The local side has no equivalent — a `LocalUser` carries no
`enabled` flag, so with profile `pat` only the token's own state (revoked, expired) counts.

This profile needs the IDP of the docker-compose setup (`devapps/deployment`) to be running.
