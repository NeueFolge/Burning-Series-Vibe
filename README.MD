# Burning Series Vibe

[![License](https://img.shields.io/github/license/NeueFolge/Burning-Series-Vibe.svg?style=for-the-badge)](https://github.com/NeueFolge/Burning-Series-Vibe/blob/main/LICENSE)
[![Release](https://img.shields.io/github/v/release/NeueFolge/Burning-Series-Vibe?style=for-the-badge)](https://github.com/NeueFolge/Burning-Series-Vibe/releases/latest)

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/kotlin-%230095D5.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![SQLite](https://img.shields.io/badge/sqlite-%2307405e.svg?style=for-the-badge&logo=sqlite&logoColor=white)

Watch series and videos on [Burning Series](https://bs.to/) with this app.
You can see the latest series and episodes, get an overview of all available series, save your favorites and start watching directly inside the app.
**You can't log in to your [Burning Series](https://bs.to/) account because the site has no official API.** Read the [Important Notice](#important-notice) for more info.

- [Important Notice](#important-notice)
- [Installation and updates](#installation-and-updates)
- [Origin and license](#origin-and-license)
- [Contributing](#contributing)

## Important Notice

This app is **NOT OFFICIAL** and **not related to any owner, developer or staff of [Burning Series](https://bs.to/)**.

It doesn't rely on any official API, that means it could break any time.
It's not guaranteed that this project will be maintained. If the app stops working, don't report that on [Burning Series](https://bs.to/),
instead open an [issue](https://github.com/NeueFolge/Burning-Series-Vibe/issues/new/choose) here or fix it yourself and create a pull request.

**This project is for personal and educational purposes only.**

## Installation and updates

Android 6.0 (API 23) or newer is required. Android TV should work as well.

1. Open the [Releases](https://github.com/NeueFolge/Burning-Series-Vibe/releases) page and download the `.apk` file of the latest release.
2. Copy it to your phone (or download it there directly) and open it to install. If that doesn't work, use [ADB](https://developer.android.com/studio/command-line/adb) to sideload it.

After that the app tells you about new releases and can download and install them for you.

The `.aab` file in a release can be installed with [bundletool](https://developer.android.com/studio/command-line/bundletool).

### Desktop

Desktop packages (Windows, macOS, Linux) can be built with the manual GitHub workflows in this repository.

## Origin and license

This project is a modified fork of [Burning-Series](https://github.com/DatL4g/Burning-Series) by Jeff Retz (DatLag),
licensed under the [GNU General Public License v3.0](LICENSE).

- © 2020 Jeff Retz (DatLag) for the original work.
- © 2026 NeueFolge for the modifications.

All changes since the fork are documented in the git history of this repository (first modification: July 2026).
Notable changes: self-updater based on this repository's GitHub releases, removal of the sponsor gate and GitHub login,
removal of the interfaces and links to other apps, new app id and name.

## Contributing

When you face any bugs or problems please open an [issue](https://github.com/NeueFolge/Burning-Series-Vibe/issues/new/choose).
To add functionality fork the project and create a pull request.
