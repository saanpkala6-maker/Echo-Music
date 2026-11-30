# SHOR MUSIC

SHOR MUSIC is a free, ad-free Android music app. It streams music from YouTube Music, shows synced lyrics, lets you import your Spotify playlists and download songs for offline listening.

It is a modified fork of Echo Music (see [Credits & Original Project](#credits--original-project)).

> Current version: **0.1.0** (pre-release). arm64 Android phones only.

## Features

- **Streaming and playback**: search and play songs, with background playback and a full-screen player.
- **Spotify import**: sign in to Spotify and bring your playlists and liked songs into the app.
- **Synced lyrics**: time-synced lyrics from [LRCLIB](https://lrclib.net).
- **Library**: keep your liked songs, playlists, albums and artists in one place.
- **Queue**: add songs to the queue, reorder them and play next.
- **Downloads**: save songs for offline playback with the built-in download manager.
- **Lighter build**: arm64-only release, with the ONNX models, MP3 export and Japanese dictionary from the original removed to keep the app small (about 35 MB).

## Screenshots

<table>
  <tr>
    <td align="center"><b>Home</b><br><img src="docs/screenshots/home.jpg" alt="Home" width="220"/></td>
    <td align="center"><b>Search</b><br><img src="docs/screenshots/search.jpg" alt="Search" width="220"/></td>
    <td align="center"><b>Player</b><br><img src="docs/screenshots/player.jpg" alt="Player" width="220"/></td>
  </tr>
</table>

## Installation

1. On your Android phone, open the [v0.1.0 release page](https://github.com/saanpkala6-maker/Echo-Music/releases/tag/v0.1.0).
2. Download **SHOR-MUSIC-arm64.apk** (direct link: [download](https://github.com/saanpkala6-maker/Echo-Music/releases/download/v0.1.0/SHOR-MUSIC-arm64.apk)).
3. Open the file and allow **Install unknown apps** for your browser or file manager when Android asks.
4. Tap **Install**.

If you installed an older SHOR MUSIC build, uninstall it first. Builds so far are signed with different keys, so Android will not update them in place (your login and app data in the old app are cleared).

## Credits & Original Project

Based on [Echo Music](https://github.com/EchoMusicApp/Echo-Music) by iad1tya, licensed under GPL-3.0. Original copyright belongs to the Echo Music authors. See [NOTICE-SHOR.md](NOTICE-SHOR.md) for the list of changes in this fork.

SHOR MUSIC is not affiliated with or endorsed by YouTube, Google, Spotify or the Echo Music project. Use it only for content you are allowed to listen to, and support the artists you enjoy.

## License

Released under the [GNU General Public License v3.0](LICENSE). The full source of this app is in this repository.
