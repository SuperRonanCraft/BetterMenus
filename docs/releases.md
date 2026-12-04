# Automatic MineCentral releases

BetterMenus follows the other plugins: a push to `master` reads
`pom.xml`, builds/tests with Java 21 and Maven, and publishes a GitHub Release
for a new non-SNAPSHOT version. The release includes one JAR and the menu schema.
An existing release (including a draft) is never overwritten. Snapshot versions
are tested but not published. The revived plugin is published from `master`.

The website receives GitHub's signed `release.published` webhook, validates the
JAR, stores it in private Garage, and adds the version to the BetterMenus page.
No website code deployment is needed for each plugin release.

## One-time setup

- Repository: `SuperRonanCraft/BetterMenus` (private).
- Website catalog key: `bettermenus` (not the editable slug).
- Webhook URL: `https://www.minecentral.net/api/webhooks/github/releases`.
- GitHub webhook: JSON, Releases events, SSL verification enabled.
- Generate a unique 32-byte secret; put the same value in GitHub and the
  repository mapping inside Coolify's runtime `GITHUB_RELEASE_WEBHOOKS_JSON`.
  Append to existing mappings, never replace other plugin entries.
- The website runtime `GITHUB_SCHEMA_TOKEN` needs Contents: read access to this
  private repository. Its existing access to other plugin repositories is not
  enough. Keep all secrets outside Git and redeploy after runtime changes.

## Publish

Once the endpoint configuration is verified, change the Maven version from
`0.1.0-SNAPSHOT` to the intended release version, commit, and push to the release
branch. Check Actions, then GitHub Releases, then the webhook's Recent Deliveries
and the matching MineCentral plugin page. A successful import returns HTTP 200;
a signed GitHub ping returns 204. Redelivery of a release is safe and deduplicated.
If a draft remains after failed asset upload, inspect it before retrying: the
workflow deliberately will not replace or publish existing releases automatically.

The menu schema is a multi-file-editor schema, not a BetterSync config.yml schema.
Do not register it in the website's config.yml schema-fetch pipeline.

Changing the release branch later requires updating both branch checks in
`.github/workflows/release.yml`; changing GitHub's default branch alone is insufficient.
