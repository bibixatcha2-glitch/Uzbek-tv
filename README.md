# UzStream

**UzStream** is a sleek Android streaming & IPTV app built with **Kotlin, Jetpack Compose, Material 3, Room, and Media3 ExoPlayer**—inspired by Netflix, HBO, ITV, tvcom, and IPTV-Web-Player.

## Features
- **Popular Uzbekistan & Global Live TV**: Automatically loads public free-to-air channels from `iptv-org` (starting with Uzbekistan `uz.m3u`, World News, Movies, Sports, Entertainment, Documentary, Kids, and Music).
- **Featured Open Cinema**: Built-in adaptive HLS/MP4 Creative Commons movies (*Sintel*, *Tears of Steel*, *Big Buck Bunny*, *Elephants Dream*, and *Open Cinema 24/7*).
- **Real In-App Video Player (Media3 ExoPlayer)**: Supports `.m3u8` (HLS) and `.mp4` with custom controls, fullscreen landscape rotation, aspect ratio toggle, playback speed control, mute, backup stream recovery, and a live channel switcher queue.
- **Custom M3U & Direct URL Support**: Import any `.m3u` playlist URL or launch any direct `.m3u8`/`.mp4` stream link from the **My List** tab.
- **Local Watchlist & Resume Progress**: Bookmarked channels, movies, and resume timestamps persist locally via Room.

- **Popular Global Channels & Platforms**: Spotlight hub for *Setanta Sports 1 & 2*, *Russia 1*, *Russia 24*, *Perviy Kanal*, *Discovery Channel*, *CNN*, *BBC*, *Formula 1*, *WEC France*, *HBO Max*, and *Netflix*, with live M3U matching, official site launch, and 1-tap custom `.m3u8` URL linking.
- **Oscar Winners & Top Cinema (Uzbek)**: Curated Uzbek cinema hub linking directly to *ITV.uz*, *TVCOM.uz*, trailers, and custom `.m3u8/.mp4` playback alongside built-in open-license HD movies.
- **Profile, Virtual Wallet & Subscriptions**: Local registration/login, masked virtual card linking, virtual balance top-up, **Start ($1) / Pro ($5) / Premium ($10)** plans, and promo codes.

## Direct Download from GitHub
Every push to `main` (or `v*` tag) triggers `.github/workflows/android-apk.yml`, which builds `UzStream-v1.1.apk` and attaches it under:
- **Releases -> `UzStream v1.1` (and `latest-apk`)**
- **Actions -> Build UzStream APK -> Artifacts (`UzStream-v1.1-apk`)**
