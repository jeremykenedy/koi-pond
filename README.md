<p align="center">
  <a href="https://github.com/jeremykenedy/koi-pond#gh-light-mode-only"><picture><source media="(max-width: 600px) and (prefers-reduced-motion: reduce)" srcset="art/banner-mobile-still-light.0066f5e07403.svg"><source media="(prefers-reduced-motion: reduce)" srcset="art/banner-still-light.0e1d94d7f27f.svg"><source media="(max-width: 600px)" srcset="art/banner-mobile-light.d411dda70304.svg"><img src="art/banner-light.661d5dc815e0.svg#gh-light-mode-only" alt="Koi Pond" width="800"></picture></a>
  <a href="https://github.com/jeremykenedy/koi-pond#gh-dark-mode-only"><picture><source media="(max-width: 600px) and (prefers-reduced-motion: reduce)" srcset="art/banner-mobile-still-dark.d06b181286ef.svg"><source media="(prefers-reduced-motion: reduce)" srcset="art/banner-still-dark.5299d92271fb.svg"><source media="(max-width: 600px)" srcset="art/banner-mobile-dark.78d8c324bb96.svg"><img src="art/banner-dark.29a08fcae525.svg#gh-dark-mode-only" alt="Koi Pond" width="800"></picture></a>
</p>

<p align="center">A living koi pond for your TV.</p>

<p align="center"><strong><a href="https://github.com/jeremykenedy/fire-tv-toolkit#desktop-app">Install with Fire TV Toolkit</a></strong><br>Download Toolkit for macOS, Windows or Linux, connect your TV and open <a href="https://github.com/jeremykenedy/fire-tv-toolkit/blob/main/docs/DESKTOP.md#install-all-screensavers">Screensavers</a>.</p>

<p align="center">
  <a href="https://github.com/jeremykenedy/koi-pond/actions/workflows/ci.yml"><img src="https://github.com/jeremykenedy/koi-pond/actions/workflows/ci.yml/badge.svg" alt="Build and coverage"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache_2.0-blue.svg" alt="Apache 2.0"></a>
</p>
<p align="center">
  <a href="https://github.com/jeremykenedy"><img src="https://img.shields.io/github/followers/jeremykenedy?label=Follow" alt="Follow on GitHub"></a>
  <a href="https://github.com/jeremykenedy/koi-pond/stargazers"><img src="https://img.shields.io/github/stars/jeremykenedy/koi-pond?label=Star" alt="Star on GitHub"></a>
  <a href="https://github.com/sponsors/jeremykenedy"><img src="https://img.shields.io/badge/Sponsor-GitHub-pink.svg" alt="Sponsor on GitHub"></a>
</p>

[Download Koi Pond 1.4.0](https://github.com/jeremykenedy/koi-pond/releases/tag/v1.4.0) and choose **Preview animation**. Move the feeding spot with the D-pad and press Select to call the fish. If you enjoy it, please star this repository on GitHub.

[![Swimming koi in Koi Pond 1.4.0 on Google TV](art/screenshots/wakes-sun-api34-1920.png)](docs/CONFIGURATION.md#surface-wakes)

## Table of contents

- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Fire TV Toolkit](#fire-tv-toolkit)
- [Documentation](#documentation)
- [License](#license)

## Features

| Feature | What you can do | Guide |
| --- | --- | --- |
| Surface wakes | Watch shallow koi leave wakes that follow their movement. | [Ripples](docs/CONFIGURATION.md#surface-wakes) |
| Feed the koi | Choose where the fish gather with your remote in Preview. | [Feeding controls](docs/CONFIGURATION.md#feed-the-koi) |
| Local weather | Match daylight and ripples to a forecast you choose in Fire TV UI. | [Connect a forecast](docs/CONFIGURATION.md#local-weather) |
| Live looks | Browse six animated ponds, save one and undo the change. | [Try a look](docs/CONFIGURATION.md#live-looks) |
| Koi count | Choose 1, 3, 5, 7, 10 or 14. | [Scene controls](docs/CONFIGURATION.md) |
| Pond | Change the light, water clarity, rain, mist, ripples, lotus flowers and petals. | [Water and garden](docs/CONFIGURATION.md) |
| Fish | Choose the fish variety, a giant koi, minnow schools, size and feeding frequency. | [Controls](docs/CONFIGURATION.md) |
| Motion and lighting | Change the pace and brightness or randomize the next session. | [Settings](docs/CONFIGURATION.md) |

## Requirements

Android 6.0 (API 23) or newer with OpenGL ES 2.0. The installer needs Python 3 and ADB with an authorized TV connection. See the [device checks](docs/VERIFICATION.md) for measured results.

## Installation

Download [the APK and checksum](https://github.com/jeremykenedy/koi-pond/releases/tag/v1.4.0). From a checkout of this repository, the guided installer can also download and check the latest release.

```sh
python3 install.py --serial YOUR_TV_IP:5555
```

Open **Koi Pond** and choose **Preview animation**. Press Back to return. Use your TV's screensaver picker to make Koi Pond active. Installing it leaves the current screensaver and sleep timer in place.

Repeat the installer command to update without deleting preferences. Select another screensaver before uninstalling with `python3 install.py --serial YOUR_TV_IP:5555 --uninstall`. The installer does not change screensaver selection or TV timers. Uninstalling removes this app's preferences.

## Fire TV Toolkit

[Fire TV Toolkit](https://github.com/jeremykenedy/fire-tv-toolkit) provides guided ADB setup, screensaver installation, launcher choices, TV timers and supported settings protection.

```sh
git clone https://github.com/jeremykenedy/fire-tv-toolkit.git
cd fire-tv-toolkit
node setup.js
```

Use a Toolkit version that lists `koi-pond`. The install command also updates an existing copy. Select a different screensaver before removal.

```sh
firetv-screensavers --install=koi-pond --yes
firetv-set-screensaver --set=koi-pond --yes
# Update the installed APK in place
firetv-screensavers --install=koi-pond --yes
# Select another screensaver before removing Koi Pond
firetv-screensavers --uninstall=koi-pond --yes --force
```

Fire TV UI discovers an installed protected DreamService and opens its app-owned settings. If your download catalog omits Koi Pond, use the standalone installer above.

## Documentation

- [Controls and screenshots](docs/CONFIGURATION.md)
- [Device checks](docs/VERIFICATION.md)
- [Build and tests](docs/BUILDING.md)
- [Integration guide](docs/INTEGRATION.md)
- [Release notes](docs/v1.4.0.md), [remote feeding](docs/v1.3.0.md), [local weather](docs/v1.2.0.md), [live looks](docs/v1.1.0.md) and [first release](docs/v1.0.0.md)

## License

Koi Pond is licensed under the [Apache License 2.0](LICENSE). See [NOTICE](NOTICE).
