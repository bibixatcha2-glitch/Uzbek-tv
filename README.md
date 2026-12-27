# UzStream

**UzStream** is a sleek Android streaming & IPTV app built with **Kotlin, Jetpack Compose, Material 3, Room, and Media3 ExoPlayer**—inspired by Netflix, HBO, ITV, tvcom, and IPTV-Web-Player.

## Features
- **Popular Uzbekistan & Global Live TV**: Automatically loads public free-to-air channels from `iptv-org` (starting with Uzbekistan `uz.m3u`, World News, Movies, Sports, Entertainment, Documentary, Kids, and Music).
- **Featured Open Cinema**: Built-in adaptive HLS/MP4 Creative Commons movies (*Sintel*, *Tears of Steel*, *Big Buck Bunny*, *Elephants Dream*, and *Open Cinema 24/7*).
- **Real In-App Video Player (Media3 ExoPlayer)**: Supports `.m3u8` (HLS) and `.mp4` with custom controls, fullscreen landscape rotation, aspect ratio toggle, playback speed control, mute, backup stream recovery, and a live channel switcher queue.
- **Custom M3U & Direct URL Support**: Import any `.m3u` playlist URL or launch any direct `.m3u8`/`.mp4` stream link from the **My List** tab.
- **Local Watchlist & Resume Progress**: Bookmarked channels, movies, and resume timestamps persist locally via Room.

## Direct Download from GitHub
Every push to `main` triggers the included GitHub Actions workflow (`.github/workflows/android-apk.yml`), which builds the APK and attaches it under:
- **Releases -> `UzStream Latest APK`** (direct APK download link without leaving GitHub)
- **Actions -> Build UzStream APK -> Artifacts (`UzStream-debug-apk`)**
