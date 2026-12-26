# Build and tests

Use JDK 21, Android SDK platform 36, build-tools 36.0.0, Python 3.12, ShellCheck, curl, OpenSSL and zip. Set ANDROID_HOME to your SDK folder.

Run `bash test.sh` for host checks, then `bash build.sh --unsigned` for review. For a local signed build run `bash build.sh`. The first local build creates a unique keystore and password file under ~/.android. Preserve those files privately for future builds. A new signing key cannot update a copy installed from the public release.

The OpenGL ES 2.0 renderer draws each frame locally. Koi steer around each other and surface to feed. Rain and swimming fish disturb the water above the stones. Each fish has its own markings, fin movement and pace. Open Preview and press Select to call the fish to the center. The app requests no Android permissions and makes no network requests. The separate installer downloads the release only when invoked.

The host coverage gates require 100% lines and branches for the settings resolver, fish simulation, wave field and Python installer. Device checks exercise the Android activities, provider, GL renderer and dream lifecycle separately.

The 1.4.0 build uses version code 5. Water checks cover direction, speed, depth, fish size, smooth source movement, circular propagation, settling and Ripples Off. Wakes use the existing 256 by 144 simulation texture and add no per-frame allocations or new texture uploads.
