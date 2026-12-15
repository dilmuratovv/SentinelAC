SentinelAC 2.9.1: lag no longer floods staff chat with Timer and PositionBreakB alerts.

Only the defaults for NEW installs change. An existing `config.yml` and `punishments.yml` are left exactly as they are (they keep working; nothing needs to be edited).

- **Timer / TimerLimit** moved out of the `Simulation` group into their own `Timers` group. A lag burst is over in seconds, a timer cheat keeps going: violations expire after 60 s, alerts come every 100 violations, and the kick needs 400.
- **PositionBreakB** (raised thousands of times a week by ordinary building on a survival server) has its own group: logged for `/sus`, alerts every 100, never kicks. The other `*Break` checks stay in `Misc`, listed by exact name.
- `TimerA.drift` 120 -> 200 ms and `TimerLimit.ping-abuse-limit-threshold` 1000 -> 2500 ms: short stutters and 2-3 s mobile lag spikes no longer flag. The sustained Timer check still catches a speed cheat.
- `Simulation` and `Post` alert every 30 violations instead of 20 / 10 (still logged at 1).
- Every other check is unchanged.

To use the new values on a running server, copy the `Timers` and `PositionBreakB` groups into `punishments.yml` and the two numbers into `config.yml`, then `/sentinel reload`.
