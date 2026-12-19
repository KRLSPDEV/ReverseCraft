# ReverseCraft

**Speak the Minecraft words backwards.**

ReverseCraft is a Fabric mod for Minecraft Java 1.21.11. This first playable foundation adds a multiplayer-friendly server command challenge with randomized Minecraft words, answer checking, score tracking, and accuracy.

## Requirements

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1 or newer
- Fabric API 0.141.7+1.21.11 or newer compatible 1.21.11 release
- Java 21

## Play

1. Install Fabric Loader and Fabric API.
2. Put the built `reversecraft-1.0.0.jar` in your `mods` folder.
3. Join a singleplayer world (LAN works too) or a multiplayer server with the mod installed.
4. Run `/reversecraft` to receive a word.
5. Run `/reversecraft answer <word backwards>` to submit it.

Example: for `Grass Block`, submit `kcolB ssarG`.

## Build

Run `gradle build` with Java 21. The mod jar is created in `build/libs/`.

## Roadmap

- [x] Fabric 1.21.11 project foundation
- [x] Random word rounds and answer checking
- [x] Per-player score and accuracy tracking
- [ ] In-game custom challenge screen
- [ ] Voice input (opt-in microphone permission and clear privacy controls)
- [ ] Difficulty tiers and 80% unlock progression
- [ ] Multiplayer round/lobby features

## License

MIT. See [LICENSE](LICENSE).
