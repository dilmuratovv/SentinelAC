SentinelAC 2.9.0: banned-mod channels move to SentinelGuard.

- **Mod channel blocking is removed from SentinelAC.** The `mod-sentinel` check (kick for announced plugin channels such
  as `baritone:*`) now lives in [SentinelGuard 2.4.0](https://github.com/dilmuratovv/SentinelGuard) (`mods:` section):
  one place for the list, with staff alerts, the `/sus` list, kick or alert-only, client brands and `/sg mods <player>`.
  SentinelAC no longer kicks anyone for a plugin channel. An existing `mod-sentinel:` section and `messages.kick` in
  `config.yml` are simply ignored; nothing needs to be edited. Install SentinelGuard 2.4.0 at the same time if you
  relied on the old kick.
- `/sac channels <player>` still lists what a client announced; `/sac info` shows the rate policy only.
- Every combat, movement and packet check is unchanged.

Tests: 99 unit tests; artifact verification (standalone source engine, Java 21 bytecode, Paper 1.21-26.3); the protocol
smoke probe now checks that a client announcing `baritone:channel` is **not** kicked by SentinelAC; the suite live test
checks that SentinelGuard kicks it instead (Paper 26.2, 26.3 and 1.21.11).

The attached JAR is signed with the Sentinel suite certificate (`CN=Sentinel Suite`, SHA-256 `64:10:FE:2E:43:F2:23:F6:BD:55:94:BA:20:26:F2:54:0B:36:D7:26:F1:2D:69:4E:4C:B5:BF:22:03:C3:82:91`, self-signed). Checksums are in `SHA256SUMS.txt`.
