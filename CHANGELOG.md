# Changelog

## 2.1.0

- Dark theme is now enabled by default. "Auto" and "Off" are still available in Settings → Appearance.
- New **monochrome** color palette, used by default. Other palettes are still available.
- New **Streaming sources** setting: add your own [Anivexa API](https://github.com/walterwhite-69/Anivexa-API)
  server and watch anime from the AniList catalog without installing extensions.
  - Anime are identified by their AniList id; responses for another anime, episode or audio type are rejected.
  - Sub and dub lists, subtitle selection, and the headers required by the sources are supported.
  - Web-only sources open in the built-in browser. Encrypted playlists are not decrypted.
  - No server is preconfigured. See [docs/STREAMING.md](docs/STREAMING.md).
- The video player now sends request headers and renders external subtitles.
