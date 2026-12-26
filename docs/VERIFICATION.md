# Koi Pond checks

## 1.4.0 local checks

The local signed Android build passed package, version, DreamService and permission checks. Host tests covered 252 lines and 180 branches of settings, fish and water logic. The installer passed its full line and branch coverage gates. Formatting and local documentation links passed.

Water tests verify that wakes follow heading and body size, disappear for stationary or deep fish, remain consistent across display frame timing and settle after a splash. Ring radius ratios in pond coordinates ranged from 0.972 to 1.037 at four aspect ratios from portrait to 21:9. The previous renderer fails the wake direction regression. Ripples Off retains neutral water normals, and its shader calculations match 1.3.0.

On Google TV API 34, installed the signed 1.3.0 APK, upgraded to 1.4.0 and compared all 21 settings. They matched after the upgrade and again after feeding and browsing Moonlit silver and Maple rain. Physical TV frame timing remains unmeasured. The device measurements below belong to earlier versions.

## 1.1.0

- Fire TV API 30. Installed over 1.0.0, opened the live gallery, switched from Moonlit silver to Maple rain, waited for the controls to hide and pressed Back. All 21 values and the system idle settings matched the starting values.
- Google TV API 34 emulator. Upgraded with a custom sky, ten fish, random water and Randomize all enabled. Browsed all six looks, wrapped in both directions, restored the hidden controls, applied Gold in deep water, restarted the app and used Undo. All 21 values matched. Back from the gallery preserved them too.
- Host checks covered 163 lines and 96 branches of the measured Java logic and all measured Python installer lines and branches. The offline APK check found no requested permissions.
- [Current Fire TV screenshots](CONFIGURATION.md#live-looks). The automatic idle timing measurements below belong to the first release.

## 1.0.0 checks

| Device | Result |
| --- | --- |
| Physical Fire TV AFTDEC012E, API 30 | Preview rendered and exited. On the signed build, the normal five-minute idle timer started Koi Pond. Select sent through ADB dismissed it to Fire TV UI. The previous screensaver was restored and timers matched. |
| Google TV API 34 emulator | Select opened Preview. Back returned to settings. Automatic idle started the dream and Select ended it. |

The physical display capture is 1920x1080. The thumbnail comes from an AFTDEC012E capture using local time. The signed release was also checked on AFTALMO, API 28. The app limits the long edge of its render surface to 1600 pixels. Short SurfaceFlinger samples during development measured about 29.29 to 30.24 frames per second. These samples do not establish sustained performance, thermal behavior or 4K output.

The [thumbnail source](../art/screenshots/preview-source-firetv.png) is an unedited Fire TV capture before packaging. The [gallery](CONFIGURATION.md) shows the signed release. Android-free settings logic and installer tests passed their full line and branch coverage gates.

## Automatic idle on Fire TV

![Koi Pond after five minutes of idle time on Fire TV](../art/screenshots/idle-fire-tv.png)

Fire OS reported the Koi Pond dream service with `mCurrentDreamIsTest=false`. After Select, the dream was gone and Fire TV UI had focus. This check used a simulated remote key. Physical remote input, reboot persistence and other models remain unverified. Volunteers with other devices can report the model, OS and observed behavior on [GitHub](https://github.com/jeremykenedy/koi-pond/issues).

## Preview frame timing

On the signed release, 11 of 12 SurfaceFlinger samples on the AFTDEC012E averaged 30.12 to 30.24 fps. The other sample averaged 25.25 fps and had a 183 ms gap between frames. Each sample covers about four to five seconds, taken roughly 12 seconds apart. These measurements include a visible hitch and do not establish a sustained frame rate.

For the [six example configurations](CONFIGURATION.md#six-pond-settings-to-try), the API 34 emulator returned the expected value for every setting. Preview opened for each combination. Two captures per configuration showed motion. The original values matched after the test.

## Local weather

On a Google TV API 34 emulator, a signed upgrade from 1.1.0 left local weather off. The shell could still read all 21 scene settings but received a SecurityException querying the private weather endpoint. After opt-in, Fire TV UI 1.175.0 shared a Portland drizzle reading. Two Preview captures showed moving koi and rain rings. Stop sharing confirmed the change. The 21 scene settings matched their original values.

## Remote feeding

An initial 1.3.0 preview test showed fish crowding the edge during repeated feeding. The revised simulation checks approaching bodies and slows fish before they collide. Repeating the same D-pad sequence on Google TV API 34 showed different approach paths and depths. Koi can still swim above or below one another. Returning from Preview kept the 21 saved settings intact.
