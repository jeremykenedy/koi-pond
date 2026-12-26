# Host integration contract

| Field | Value |
| --- | --- |
| Saver ID | `koi-pond` |
| Repository | `jeremykenedy/koi-pond` |
| Package | `com.jeremykenedy.koipond` |
| Dream | `com.jeremykenedy.koipond/.PondDreamService` |
| Settings | `com.jeremykenedy.koipond/.SettingsActivity` |
| APK | `koi-pond.apk` |
| Checksum | `koi-pond.apk.sha256` |
| Preview | `res/drawable-nodpi/screensaver_preview.jpg` |
| Schema | `content://com.jeremykenedy.koipond.settings/schema` |
| Values | `content://com.jeremykenedy.koipond.settings/settings` |

Use [the 1.4.0 release](https://github.com/jeremykenedy/koi-pond/releases/tag/v1.4.0) and verify the APK against its checksum. The signing certificate SHA256 is `1a3aac180408d7f373e19d9c0a4852e1b4534cea389c5180c2c1bb69527efa99`.

The live look browser and undo are local to the TV settings screen. The provider still exposes 20 individual settings and Randomize all. Query the provider for accepted values, then write one key at a time. Settings apply when the next preview or dream begins.

```sh
adb -s YOUR_TV_IP:5555 shell content query --uri content://com.jeremykenedy.koipond.settings/schema
adb -s YOUR_TV_IP:5555 shell content update --uri content://com.jeremykenedy.koipond.settings/settings --bind key:s:sky --bind value:s:sun
```

The settings endpoint exposes only visual preferences. Fire TV UI discovers the installed DreamService independently of its download catalog. For a new catalog pin, check the exact release size and digest, regenerate the preview from the reviewed scene, and verify selection, preview and Back on TV. The Toolkit registry uses the same ID, component and APK name.

The preview activity is `com.jeremykenedy.koipond/.PreviewActivity`. API 23 is the minimum. The Apache-2.0 release APK has 1201503 bytes. Its SHA-256 digest is `5a9ed5441991a92074ef0f75c43fc784b82e0470b075ef6a56fe3535029d39ad`.

## Local weather

The separate `/weather` endpoint checks the caller package and launcher signing certificate. It accepts a current weather code, daylight flag and observation time only after the TV owner enables [local weather](CONFIGURATION.md#local-weather). It rejects older readings. Turning the option off clears the reading. The regular settings schema and Toolkit controls are unchanged.
