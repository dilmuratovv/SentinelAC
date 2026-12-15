SentinelAC 2.10.0: repeated staff alerts are folded into one line; code clean-up.

- **One line per burst.** When the same check keeps flagging the same player, the first alert goes to staff at once, the rest within 3 seconds are counted (they are still logged and sent to Discord/proxy as before), and the next alert shows `(+N)`. A lag burst or a cheat no longer scrolls the chat.
- SentinelAC's own check code (11 checks) moved from `tools/engine-additions` and `tools/engine-overrides` to `plugin/src/engine/`, so it is ordinary source and no longer sits in the test-tools folder. Nothing in the jar changes.
- Configs, commands, permissions and stored data are unchanged.
