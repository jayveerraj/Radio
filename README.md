# Radio

A simple internet radio app for Android, made for elderly listeners in Gujarat.
It plays a short list of Gujarati and Hindi stations, with no clutter.

Based on [RadioWave](https://github.com/OneDroid/RadioWave) by OneDroid (GPL-3.0).

## Features

- Short list of Gujarati and Hindi stations, up to 20
- Big station cards, a big Play/Pause button and big volume buttons
- Favourites shown at the top
- Search within the station list
- Keeps playing in the background, with notification and lock screen controls
- Android Auto support: pick stations in the car, or use next/previous to switch station
- Light, dark or same-as-phone theme

## Stations

Stations come from the official Prasar Bharati / Akashvani streams:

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

### Changing stations

The list is in [`composeApp/src/commonMain/composeResources/files/stations.json`](composeApp/src/commonMain/composeResources/files/stations.json).

- When you edit this file on the `main` branch, installed apps pick up the change the next time they are opened. No reinstall is needed.
- The same file is also built into the APK, so the app works the first time even if GitHub is unreachable.
- Only stations whose `language` contains Hindi or Gujarati are shown, and at most 20.
- The CI build fails if any entry in the file is invalid.

Each station looks like this:

```json
{
  "id": "akashvani-rajkot",
  "name": "Akashvani Rajkot",
  "city": "Rajkot",
  "language": "Gujarati, Hindi",
  "streamUrl": "https://radio.wavespb.com/live/a70ba921067c93ce/a70ba921067c93ce.m3u8",
  "logoUrl": "https://dt89je83l7epy.cloudfront.net/images/airrajkot.jpg"
}
```

Stream addresses can be found on [akashvani.gov.in](https://akashvani.gov.in/radio/live.php).

## Download / build

The app is built by GitHub Actions ([`.github/workflows/android.yml`](.github/workflows/android.yml)) on every push to `main`, or manually from the **Actions** tab (**Android Build** → **Run workflow**).
Download the `Radio-debug` artifact from the workflow run, unzip it and install `composeApp-debug.apk` on the phone.

## Android Auto

Android Auto only shows apps installed from the Play Store unless unknown sources are allowed. For a sideloaded APK:

1. Open the Android Auto settings on the phone.
2. Tap **Version** about 10 times to enable developer mode.
3. In the three-dot menu, open **Developer settings** and turn on **Unknown sources**.
4. Reconnect to the car. **Radio** appears in the media apps.

## License

GPL-3.0, see [LICENSE](LICENSE).