# InfiniteFishingLine

A small Paper plugin for Minecraft 1.21.11. It lets a fishing rod hook stay
connected when you walk away, instead of breaking at the usual ~32 blocks. The
distance is configurable and defaults to 200 blocks.

## What it does

- Keeps the hook attached to the owner up to a set distance (default 200)
- Past that distance it retracts like normal
- Reeling in, recasting, and hooking mobs/players all work as usual
- Hook is cleaned up normally on death, quit, or dimension change

## Heads up about the visuals

The Minecraft client stops drawing the bobber and line past 64 blocks. That is
built into the client, so a server plugin cannot change it. The hook is still
physically connected up to the configured distance, you just stop seeing the
line at 64 blocks until you move back closer.

## Config

```yaml
enabled: true
max-line-distance-blocks: 200   # 0 = vanilla
tracking-range-blocks: 256
debug: false
```

## Commands

- `/ifl version`
- `/ifl distance` shows the current max distance
- `/ifl reload`
- `/ifl debug on|off`

## Building

Run:

```bash
./gradlew clean build
```

The jar lands in `build/libs/InfiniteFishingLine-1.0.0.jar`. You need JDK 21. The
build pulls the Paper 1.21.11 dev bundle through paperweight-userdev.

## License

MIT. See the LICENSE file.
