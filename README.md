# Radio

A simple internet radio app for Android, made for elderly listeners in Gujarat.
It plays a short list of Gujarati and Hindi stations, with no clutter.

Based on [RadioWave](https://github.com/OneDroid/RadioWave) by OneDroid (GPL-3.0).

## Features

- Gujarati and Hindi stations in a grid, up to 50
- Normal font sizes (follows the phone's font size setting), big Play/Pause and volume buttons
- Favourites shown at the top
- Search within the station list
- Keeps playing in the background, with notification and lock screen controls
- Shows the song name under the station name when the station sends one
- Android Auto support: pick stations in the car, or use next/previous to switch station
- Settings → Scan stations: downloads the latest station list and shows which stations are on air right now
- Settings → Update station list automatically (on by default; checks at most once a day)
- Light, dark or same-as-phone theme

## Privacy

No ads, no analytics, no tracking and no logging. The app only connects to:

- the station you play (and every station, only when you tap Scan stations);
- GitHub (`raw.githubusercontent.com`), at most once a day, to get the latest station list. Turn off **Update station list automatically** to stop this.

Other details:

- Logos are built into the app; no image is ever downloaded.
- Only encrypted (https) connections are allowed.
- Servers see a generic `Radio/1.0` user agent instead of your phone model.
- Android backup and device-to-device transfer are turned off.
- Other apps can't see or control what's playing. Only the system, Android Auto and apps you've given notification access (for example a smartwatch app) can.
- Permissions: internet, network state, wake lock (keeps the stream going with the screen off), and the media playback foreground service.

## Stations

FM stations from the official Prasar Bharati / Akashvani streams:

| Station | City | Language |
|---|---|---|
| Akashvani Gujarati | Ahmedabad | Gujarati, Hindi |
| Vividh Bharati Ahmedabad | Ahmedabad | Gujarati, Hindi |
| Akashvani Rajkot | Rajkot | Gujarati, Hindi |
| Vividh Bharati Rajkot | Rajkot | Gujarati, Hindi |
| Akashvani Vadodara | Vadodara | Gujarati, Hindi |
| Akashvani Surat | Surat | Gujarati, Hindi |
| Akashvani Bhuj | Bhuj | Gujarati, Hindi |
| Akashvani Godhra | Godhra | Gujarati, Hindi |
| Vividh Bharati (National) | National | Hindi |
| AIR FM Gold | National | Hindi |
| AIR News 24x7 | National | Hindi, English |

Online stations (internet only, mostly hosted on Zeno.fm by their owners; these change more often than Akashvani):

| Station | City | Language |
|---|---|---|
| Hits Of Lata Mangeshkar | Online | Hindi |
| Hits Of Mohammed Rafi | Online | Hindi |
| Hits Of Kishore Kumar | Online | Hindi |
| Hits Of Bollywood | Online | Hindi |
| Bollywood Gaane Purane | Online | Hindi |
| Goldy Gujarati | Dholera | Gujarati |
| Goldy Evergreen | Dholera | Hindi, Gujarati |
| Goldy Garba | Dholera | Gujarati |
| Goldy Mukesh | Dholera | Hindi |
| Goldy Classic | Dholera | Hindi, Gujarati |
| Goldy Aaradhna | Dholera | Gujarati, Hindi |
| Goldy Sarvaani | Dholera | Gujarati |
| Goldy Fresh | Dholera | Gujarati |
| Radio Sabarmati | Ahmedabad | Hindi, Gujarati |
| Kirtan Aradhna | Online | Gujarati |
| Sabras Radio | Leicester, UK | Hindi, Gujarati, English |

Private FM brands (Radio Mirchi, Radio City, Red FM, Big FM, My FM, Radio One) are not included: they only stream inside their own apps and have no working public stream.

### Changing stations

The list is in [`composeApp/src/commonMain/composeResources/files/stations.json`](composeApp/src/commonMain/composeResources/files/stations.json).

- When you edit this file on the `main` branch, installed apps pick up the change within a day, or right away with Settings → Scan stations. No reinstall is needed. (GitHub may take up to 5 minutes to serve the new file.)
- The same file is also built into the APK, so the app works the first time even if GitHub is unreachable.
- Only stations whose `language` contains Hindi or Gujarati and whose `streamUrl` starts with `https://` are shown, at most 50.
- `logo` is optional: the file name of a `.webp` image in [`files/logos/`](composeApp/src/commonMain/composeResources/files/logos). Logos are built into the app, so a logo for a new station only appears after the next app build; until then a radio icon is shown.
- The CI build fails if any entry in the file is invalid or its logo file is missing.

Each station looks like this:

```json
{
  "id": "akashvani-rajkot",
  "name": "Akashvani Rajkot",
  "city": "Rajkot",
  "language": "Gujarati, Hindi",
  "streamUrl": "https://radio.wavespb.com/live/a70ba921067c93ce/a70ba921067c93ce.m3u8",
  "logo": "akashvani-rajkot.webp"
}
```

Stream addresses can be found on [akashvani.gov.in](https://akashvani.gov.in/radio/live.php).

## Download / build

The app is built by GitHub Actions ([`.github/workflows/android.yml`](.github/workflows/android.yml)) on every push to `main`, or manually from the **Actions** tab (**Android Build** → **Run workflow**).
Only a release build is made: minified, without logging, and not debuggable. It is signed with the Radio release key, which is stored only as GitHub Actions secrets (`RADIO_KEYSTORE_BASE64`, `RADIO_KEYSTORE_PASSWORD`, `RADIO_KEY_ALIAS`), so every new build installs as an update and keeps your favourites.
Download the `Radio-release` artifact from the workflow run, unzip it and install `composeApp-release.apk` on the phone.

The first release build can't update an earlier debug build (they are signed with different keys): uninstall the old app once, then install the release APK.

## Android Auto

Android Auto only shows apps installed from the Play Store unless unknown sources are allowed. For a sideloaded APK:

1. Open the Android Auto settings on the phone.
2. Tap **Version** about 10 times to enable developer mode.
3. In the three-dot menu, open **Developer settings** and turn on **Unknown sources**.
4. Reconnect to the car. **Radio** appears in the media apps.

## License

GPL-3.0, see [LICENSE](LICENSE).