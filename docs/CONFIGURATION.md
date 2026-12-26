# Koi Pond on TV

Koi steer around each other and surface to feed. Rain and swimming fish disturb the water above the stones. Each fish has its own markings, fin movement and pace. In Preview you can choose where to feed them.

Use the D-pad to select a setting and press Select to open its choices. Preview starts a new session. Press Back to return to your settings. Each option also accepts Random. Randomize all picks fresh values at the start of each session without replacing your saved choices.

| Control | Choices | Default |
| --- | --- | --- |
| Sky | local time, sun, sunset, night | local time |
| Koi | 1, 3, 5, 7, 10, 14 | 7 |
| Motion | slow, gentle, flowing | gentle |
| Lighting | dim, balanced, bright | balanced |
| Water lilies | off, on | on |
| Surface | breeze, mist, rain, shower, overcast | breeze |
| Koi variety | mixed, kohaku, showa, gold, platinum, tancho | mixed |
| Giant koi | off, gold, platinum, showa | gold |
| Fish size | small, natural, large | natural |
| Minnows | off, school, shoals | school |
| Water color | jade, lagoon, indigo, amber | jade |
| Riverbed visibility | deep, clear, shallow | clear |
| Refracted sunlight | off, natural, brilliant | natural |
| Ripples | off, gentle, strong | gentle |
| Lotus flowers | off, pink, white, mixed | pink |
| Feeding | off, occasional, often | occasional |
| Water motion | still, calm, windy | calm |
| Minnow color | silver, gold, charcoal | silver |
| Plant density | sparse, garden, lush | garden |
| Blossom petals | off, light, heavy | light |

Local time uses the TV clock. It does not request your location or a forecast. Select a sky or weather effect for a fixed look. Giant koi changes the first fish and counts toward the total. Select Off for a school entirely in the chosen variety. The flower and plant density controls need Water lilies turned on. Ripples apply to rain, feeding and surfacing. Water motion sets the background current. Settings apply at the next preview or idle session.

## Surface wakes

<table>
<tr>
<td><img src="../art/screenshots/wakes-sun-api34-1920.png" alt="Gold and red koi at different depths"><br>Daylight</td>
<td><img src="../art/screenshots/wakes-maple-api34-1920.png" alt="A pale koi turning beneath rain rings"><br>Maple rain</td>
<td><img src="../art/screenshots/wakes-moon-api34-1920.png" alt="Silver koi swimming in moonlight"><br>Moonlit silver</td>
</tr>
</table>

Koi Pond 1.4.0 on Google TV API 34. Browse live looks and press Back to keep your current choices.

Choose **Ripples > Gentle** or **Strong** and open **Preview animation**. A shallow koi makes a crest near its head and a trough behind its tail. Wakes turn with the fish, soften as it swims deeper and settle when it moves away. Larger fish can disturb the surface from greater depths. Feed the koi to bring them closer.

Gentle and Strong use the new water simulation in 1.4.0. **Off** preserves the previous water appearance. Installing an update leaves your saved Ripples choice and every other setting in place. Water motion continues to control the background current separately.

Rain and feeding use smooth impulses in the same water surface. The simulation corrects for the shape of the display so rings keep their proportions.

## Feed the koi

Choose **Preview animation**. Press Select to call the koi to the center, or press the D-pad to move the feeding spot first. A small ripple marks each move when Ripples is on. Press Select to feed at that spot. Press Back to return to settings.

The feeding spot stays inside the pond. Each new preview starts at the center. The idle screensaver keeps its own feeding schedule. In **Browse six live looks**, Left and Right still change scenes.

![Koi approaching a feeding spot on the right of the pond](../art/screenshots/feeding-api34.png)

## Local weather

1. Open Koi Pond 1.2.0 or later on the TV. Turn on **Use local weather from Fire TV UI**.
2. In Fire TV UI 1.175.0 or later, open an **Hourly Forecast** widget and choose a city. Select **Koi Pond weather > Use this forecast**.
3. Start **Preview animation** or let the screensaver start. Drizzle creates light rings, storms create heavier showers, fog adds mist and a cloudy sky softens the surface. Day and night follow the selected forecast. Snow uses the overcast scene.

| Enable weather on the TV | Preview during drizzle |
| --- | --- |
| ![Koi Pond weather setting enabled on Google TV](../art/screenshots/weather-settings-api34.png) | ![Raindrops disturbing the surface among the koi](../art/screenshots/weather-drizzle-api34.png) |

The feature starts off. Only one forecast supplies conditions. Koi Pond receives the weather code, daylight flag and reading time on this TV. The launcher handles the forecast request. Koi Pond has no network permission.

Choose **Koi Pond weather > Stop sharing** in the launcher, or turn the option off in Koi Pond. Start a new preview to see your saved Sky and Surface again. The same fallback applies when readings are missing or more than three hours old. The six live looks always use their own settings.

## Live looks

1. In Koi Pond choose **Browse six live looks**. Press Left or Right to change scenes. Both ends wrap around.
2. Wait six seconds for the controls to hide. Select brings them back. While visible, Select opens a confirmation. Back during browsing or Cancel at confirmation leaves your settings intact.
3. Choose **Use look** to replace all 20 scene controls and turn off Randomize all. The [six combinations](#six-pond-settings-to-try) start from the defaults. Fine-tune any control after applying.
4. **Undo last look > Restore** returns to your previous settings, including random choices. It replaces later edits. Applying another look replaces the single saved undo point.

The gallery runs the same OpenGL water, fish and plants as the idle screensaver. Use **Preview animation** to see your own settings and press Select to feed the koi. Idle mode never displays the gallery controls.

<table><tr>
<td><img src="../art/screenshots/live-browse-firetv-1.1.png" alt="Browse six live looks on Fire TV"><br>Choose Browse</td>
<td><img src="../art/screenshots/live-moon-firetv-1.1.png" alt="Moonlit silver on Fire TV"><br>Moonlit silver</td>
<td><img src="../art/screenshots/live-maple-firetv-1.1.png" alt="Maple rain on Fire TV"><br>Maple rain</td>
</tr></table>

## Fire TV preview

![A living koi pond for your TV on Fire TV](../art/screenshots/live-pond-firetv-1.1.png)

## Sun, sunset, night and mist on Google TV

<table><tr>
<td><img src="../art/screenshots/sun-google-tv.png" alt="Koi Pond in sun"><br>Sun</td><td><img src="../art/screenshots/sunset-google-tv.png" alt="Koi Pond in sunset"><br>Sunset</td></tr><tr><td><img src="../art/screenshots/night-google-tv.png" alt="Koi Pond in night"><br>Night</td><td><img src="../art/screenshots/mist-google-tv.png" alt="Koi Pond in mist"><br>Mist</td>
</tr></table>

## Six pond settings to try

Choose one in [Live looks](#live-looks) or start from the defaults and set the controls below by hand with Randomize all off. These examples come from the Google TV API 34 emulator. The fish move to different positions each time.

### Moonlit silver

![Koi Pond with moonlit silver settings](../art/screenshots/pond-moon.jpg)

- Fish | Koi **3**, Motion **slow**, Koi variety **platinum**, Giant koi **off**, Fish size **large**, Minnows **off**, Feeding **off**
- Water and light | Sky **night**, Water color **indigo**, Water motion **still**
- Plants | Lotus flowers **white**, Plant density **sparse**, Blossom petals **off**

### Maple rain

![Koi Pond with maple rain settings](../art/screenshots/pond-maple.jpg)

- Fish | Koi **5**, Koi variety **showa**, Giant koi **platinum**, Minnow color **gold**
- Water and light | Sky **sunset**, Surface **rain**, Water color **amber**, Ripples **strong**
- Plants | Lotus flowers **white**, Blossom petals **heavy**

### Spring garden

![Koi Pond with spring garden settings](../art/screenshots/pond-spring.jpg)

- Fish | Koi **5**, Koi variety **kohaku**, Giant koi **off**
- Water and light | Sky **sun**, Surface **mist**, Riverbed visibility **shallow**
- Plants | Lotus flowers **mixed**, Plant density **lush**, Blossom petals **heavy**

### Lagoon schools

![Koi Pond with lagoon schools settings](../art/screenshots/pond-shoal.jpg)

- Fish | Koi **14**, Motion **flowing**, Giant koi **off**, Fish size **small**, Minnows **shoals**, Minnow color **charcoal**, Feeding **often**
- Water and light | Sky **sun**, Lighting **dim**, Water color **lagoon**, Riverbed visibility **deep**
- Plants | Water lilies **off**, Blossom petals **off**

### Summer shower

![Koi Pond with summer shower settings](../art/screenshots/pond-storm.jpg)

- Fish | Koi variety **tancho**, Giant koi **showa**
- Water and light | Sky **sun**, Lighting **dim**, Surface **shower**, Water color **indigo**, Refracted sunlight **off**, Water motion **windy**
- Plants | Lotus flowers **off**, Plant density **sparse**

### Gold in deep water

![Koi Pond with gold in deep water settings](../art/screenshots/pond-solo.jpg)

- Fish | Koi **1**, Motion **slow**, Minnows **off**, Feeding **off**
- Water and light | Sky **sun**, Surface **overcast**, Riverbed visibility **deep**, Refracted sunlight **off**, Water motion **still**
- Plants | Lotus flowers **white**, Plant density **sparse**

## Google TV

<table><tr>
<td><img src="../art/screenshots/settings-google-tv.png" alt="Koi Pond settings"><br>Settings</td>
<td><img src="../art/screenshots/dream-google-tv.png" alt="Koi Pond during idle"><br>Automatic idle</td>
<td><img src="../art/screenshots/credits-google-tv.png" alt="Licenses for Koi Pond"><br>Credits and licenses</td>
</tr></table>
