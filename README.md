# Online PatPat

Online PatPat is a Minecraft Fabric mod addon for [PatPat](https://modrinth.com/mod/patpat). It adds networking support for servers via a WebSocket relay, allowing players to see each other's pats even if the server itself does not have the PatPat plugin installed (or if it's a proxy server like Velocity where proximity packets don't work natively).

## Features
- **Cross-server Synchronization:** Patting works across proxy networks seamlessly.
- **Auto-Detection:** Automatically extracts the current Server IP (root domain) to use as a shared Room ID, requiring zero configuration.
- **WebSocket Relay:** Lightweight Node.js relay server for handling all the syncing. Check out the [Relay Server Repository](https://github.com/flashturbo2021/online-patpat-relay) to host your own.

## Requirements
- **Fabric Loader** >= 0.19.3
- **Minecraft** 1.21.11
- **PatPat** >= 1.0.0

## Installation
1. Install [Fabric](https://fabricmc.net/).
2. Place the original [PatPat](https://modrinth.com/mod/patpat) mod in your `mods` folder.
3. Place `online-patpat-1.0.0.jar` in your `mods` folder.
4. Launch the game and configure the mod through ModMenu.

## Building
```bash
./gradlew build
```
The compiled jar will be located in `build/libs/`.
