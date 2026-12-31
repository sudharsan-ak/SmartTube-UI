# SmartTube UI

An unofficial restyle of [SmartTube](https://github.com/yuliskov/SmartTube), the YouTube client for Android TV by [yuliskov](https://github.com/yuliskov). It keeps SmartTube's playback and account features and gives the screens a darker, glass look.

This project is not made or endorsed by yuliskov.

**[Download the latest release](https://github.com/sudharsan-ak/SmartTube-UI/releases/latest)**

## What's different

| Area | Change |
|---|---|
| Home | Icon sidebar that expands when you move to it, glass video cards |
| Player | Smaller buttons with thinner icons, extra options grouped in a menu, clearer time and quality info |
| Subscribe | A bell that shows your notification setting: all, personalized or none |
| Comments | Floating panel with one card per comment, likes and replies on their own row |
| Search | Recommended videos before you type, results while you type |
| Live chat | Hides while the player controls are open |
| Settings and menus | Compact glass tiles and side menus |

## Supported devices

Works on Android TV and Google TV sets and boxes, including Chromecast with Google TV and NVIDIA Shield, and on Fire TV devices released before October 2025.

Does not work on Samsung (Tizen), LG (webOS), Roku or Apple TV. For those TVs, plug in a Google TV stick.

## Install

1. Open the [latest release](https://github.com/sudharsan-ak/SmartTube-UI/releases/latest) and download an APK:

   | File ends with | Use it for |
   |---|---|
   | `universal.apk` | Any supported device. Pick this if you are not sure |
   | `arm64-v8a.apk` | 64-bit ARM devices |
   | `armeabi-v7a.apk` | 32-bit ARM devices, which includes many TVs |
   | `x86.apk` | x86 devices and emulators |

2. Copy it to your TV (USB stick, a file transfer app or ADB) and open it. Allow installing from that source if the TV asks.

SmartTube UI installs next to the official SmartTube app and does not replace it. It is a separate app, so you sign in again.

## Updates

- The app checks this repository for new versions. You can also use **About > Check for updates**.
- New versions are built from SmartTube's stable releases.
- A new build is first published as a test build. It becomes the official release after it has been tried on a TV. **About > Check for test build** offers it earlier.

## Good to know

- Words you type in search can appear in your search history before you press search, because results load while you type. Long press a word to remove it.

## Problems

Please do not report problems with this restyle to the SmartTube project unless they also happen in the official app.

## Credits and license

All of the app underneath the restyle is the work of yuliskov and the [SmartTube contributors](https://github.com/yuliskov/SmartTube/graphs/contributors). If you like the app, consider [supporting the original project](https://github.com/yuliskov/SmartTube#donation).

Distributed under the same [MIT license](https://github.com/sudharsan-ak/SmartTube-UI/blob/ui-revamp/LICENSE).
