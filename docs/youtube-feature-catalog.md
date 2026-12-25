# YouTube feature catalog — decoded from Morphe patches v2.7.0

Decoded from `patches-2.7.0.mpp` / `patches-list.json` (MorpheApp/morphe-patches v2.7.0), the bundle used for the local Revancify release. Classification is by upstream source folder (`patches/.../youtube/<group>/`). Each feature is an individual Morphe patch that can be enabled/disabled separately in Morphe Manager or via a local CLI options file (`revancify-youtube-options.json`, a local build artifact under `F:\apks` — not shipped in this repo or release asset). Default = upstream default.

Total YouTube features: **145** across 5 groups.

## ad (1)

| # | Feature (individual name) | Default | Description | Options |
|---|---|---|---|---|
| 1 | **Hide ads** | On | Adds options to hide general ads, Premium promotions and video ads. | — |

## interaction (30)

| # | Feature (individual name) | Default | Description | Options |
|---|---|---|---|---|
| 1 | **Ask flyout menu** | On | Adds a video menu entry that opens Ask for the video and summarizes the video. This patch works with YouTube 21.16.256 and newer. | — |
| 2 | **Autoplay control** | On | Adds a player button and a rule for the next video: playlists and queues go on, a Mix stops after a number of videos, a suggested video never plays. | — |
| 3 | **Casting** | On | Adds options to keep the Cast session connected when selecting a different video or closing the player, and to cast without ads. Casting without ads requires YouTube 21.23 or newer. | — |
| 4 | **Channel search** | On | Adds an option to search inside the channel that is currently open instead of searching all of YouTube. | — |
| 5 | **Comment search** | On | Adds a button to the comments to show only the loaded comments that contain the searched words. | — |
| 6 | **Copy text** | On | Adds options to copy the video title and comments, and to select text of video descriptions and posts, by tapping and holding them. | — |
| 7 | **Copy video link** | On | Adds options to display buttons in the video player to copy video links, and an item to the menu of the Shorts player. | — |
| 8 | **Disable continue watching prompt** | On | Adds an option to keep autoplay going instead of pausing with a "Continue watching" prompt after a period of inactivity, or to always show the autoplay countdown at the end of the video. | — |
| 9 | **Disable haptic feedback** | On | Adds an option to disable haptic feedback in the player for various actions. | — |
| 10 | **Downloads** | On | Adds support to download videos with an external downloader app using the in-app download button or a video player action button, adds an option to download videos in-app, and exports saved videos to the device. | — |
| 11 | **Feed video actions** | On | Adds a Watch later button to video thumbnails in feeds, and opens the video menu by tapping and holding anywhere on a video. | — |
| 12 | **Hold gesture** | On | Adds options to change the playback speed, to keep it and to run actions by dragging after tapping and holding the video player. | — |
| 13 | **Keyboard shortcuts** | On | Adds options to control the player from a hardware keyboard, using the same keys the website does. | — |
| 14 | **Loop count** | On | Adds a player settings menu item to choose how many times the app loops a video, before it plays the next video. In a playlist, the loop count is remembered for each video. | — |
| 15 | **Loop video** | On | Adds an option to loop videos and display loop video button in the video player. | — |
| 16 | **Mark as watched** | On | Adds an item to the menus of videos in the feeds that adds the video to your watch history without playing it. | — |
| 17 | **On-the-go player** | On | Adds an option to open a panel with large playback controls from the On-the-go item of the video player menu. While the panel is open, the lock screen media controls have seek buttons. | — |
| 18 | **Picture-in-picture button** | On | Adds an option to display a picture-in-picture button in the video player. | — |
| 19 | **Play all** | On | Adds an option to play all the videos from a channel and to display play all button in the video player. | — |
| 20 | **Playlist button** | On | Adds an option to display a button in the video player that opens the playlist panel. | — |
| 21 | **Playlist cleanup** | On | Adds an item to the menus of playlists and to the settings that removes many videos of a playlist at once. | — |
| 22 | **Playlist improvements** | On | Adds options to widen playlist drag handles, reorder videos by long press, hide removal confirmations, and restore the old button that opens the playlist below the player. | — |
| 23 | **Playlist search** | On | Adds a button to playlist pages to search the videos of that playlist, and a search field to the Save to playlist menu to find a playlist by its name. | — |
| 24 | **Reload video** | On | Adds an option to display reload video button in the video player. | — |
| 25 | **Remove viewer discretion dialog** | On | Adds an option to remove the dialog that appears when opening a video that has been age-restricted by accepting it automatically. This does not bypass the age restriction. | — |
| 26 | **Save to Watch later** | On | Adds an option to display save to Watch later button in the video player, and adds a setting to redirect Watch later saves to a playlist of your choice. | — |
| 27 | **Seekbar** | On | Adds options to show old seekbar thumbnails, disable precise seeking when swiping up on the seekbar, slide to seek instead of playing at 2x speed when pressing and holding, tapping the player seekbar to seek, hiding the video player seekbar, enabling seeking in live streams, customizing the seekbar thumb with an image or GIF, expanding the live stream DVR duration, and scrubbing through feed video thumbnails to open a video at the selected time. | — |
| 28 | **Sleep timer button** | On | Adds an option to display a button in the video player that opens the sleep timer. | — |
| 29 | **Swipe controls** | On | Adds options to enable and configure volume and brightness swipe controls. | — |
| 30 | **Video bookmarks** | On | Adds options to display buttons in the video player to bookmark times of videos and to show the saved bookmarks. | — |

## layout (66)

| # | Feature (individual name) | Default | Description | Options |
|---|---|---|---|---|
| 1 | **Add to queue** | On | Adds a video queue to the feed flyout menu, using either the Morphe queue or a native queue that uses YouTube's playlist interface. | — |
| 2 | **Ambient mode** | On | Adds Enhanced Ambient mode, Shorts ambient mode, ambient colors for the home page and channel pages, and options to force Ambient mode on, bypass its power saving restrictions, and disable it entirely or in fullscreen. | — |
| 3 | **Bypass image region restrictions** | On | Adds an option to use a different host for user avatar and channel images and can fix missing images that are blocked in some countries. | — |
| 4 | **Captions** | On | Adds options to disable captions from being automatically enabled, select a preferred and a secondary caption language, add more auto-translate languages, show captions in stable blocks and in picture-in-picture, and copy or search the transcript. Stable blocks and bilingual captions work with YouTube 21.15 and newer, on Android 10 and newer. | — |
| 5 | **Change form factor** | On | Adds options to change the UI appearance to a phone, tablet, or automotive device, and to use the automotive layout and auto-hide the navigation bar on a car display. | — |
| 6 | **Change header** | On | Adds an option to change the header logo in the top left corner of the app. | custom |
| 7 | **Change start page** | On | Adds an option to set which page the app opens in instead of the homepage. | — |
| 8 | **Custom branding** | On | Adds options to change the app icon and app name. For mounted (root) installations the branding is applied while patching, because it cannot be changed from the app settings. | customName, customIcon, appIcon |
| 9 | **Custom font** | On | Adds an option to show the app with the device system font or a custom TTF or OTF font file instead of YouTube Sans. | — |
| 10 | **Custom player overlay opacity** | On | Adds an option to change the opacity of the video player background when player controls are visible. | — |
| 11 | **DeArrow** | On | Adds options to replace video thumbnails and titles using the DeArrow API, or replace video thumbnails with image captures from the video. | — |
| 12 | **Disable Shorts resuming on startup** | On | Adds an option to disable Shorts from resuming on app startup when Shorts were last being watched. | — |
| 13 | **Disable auto feed refresh** | On | Adds options to stop the Home and Subscriptions feeds and the playlists from refreshing automatically after they become outdated, and to stop the Home feed from refreshing when the Home button is tapped. | — |
| 14 | **Disable fullscreen gestures** | On | Adds options to selectively disable gestures for entering and exiting fullscreen mode, and to disable pinch-to-zoom. | — |
| 15 | **Disable layout updates** | On | Adds an option to disable server side layout updates and use an older UI. | — |
| 16 | **Disable player popup panels** | On | Adds an option to disable panels (such as live chat) from opening automatically. | — |
| 17 | **Disable playlist autoplay** | On | Adds an option to stop a playlist from automatically advancing to the next video. | — |
| 18 | **Disable rolling number animations** | On | Adds an option to disable rolling number animations of video view count, user likes, and upload time. | — |
| 19 | **Disable sign in to TV popup** | On | Adds options to disable the popups asking to sign into or connect to a TV on the same local network. | — |
| 20 | **Exit fullscreen mode** | On | Adds options to automatically exit fullscreen mode when a video reaches the end. | — |
| 21 | **Feed card layout** | On | Adds an option to show or hide the card layout of feed videos, which YouTube sends as an A/B test. | — |
| 22 | **Feed view count** | On | Adds the view count to the bottom left of the thumbnails of feed videos. | — |
| 23 | **Force animations** | On | Adds an option to always turn on or off the app animations that YouTube can turn off, such as the player transitions, to animate the floating menus and the cursor of the search bar, and to move the seekbar progress continuously while the video plays. | — |
| 24 | **Force fullscreen landscape** | On | Adds an option to rotate the player to landscape when entering fullscreen mode on tablets and other large screen devices. | — |
| 25 | **Fullscreen playlist panel** | On | Adds an option to show the playlist panel over the fullscreen player on tablets, instead of exiting fullscreen. | — |
| 26 | **Fullscreen video scale** | On | Adds options to stretch or zoom videos to fill the screen in fullscreen mode, or to align videos to the top or bottom of the screen. | — |
| 27 | **Glass menus** | On | Adds an option to show the menus as frosted glass, with the content behind the menu blurred. This patch works on Android 12 and newer. | — |
| 28 | **Glass player control buttons** | On | Adds an option to draw the background of the player control buttons, of the video time, of the fullscreen quick actions and of the SponsorBlock skip buttons as frosted glass. | — |
| 29 | **Glass thumbnail badges** | On | Adds an option to draw the badges on the thumbnails of feed videos as frosted glass. | — |
| 30 | **Hide Shorts components** | On | Adds options to hide components related to Shorts. | hideShortsAppShortcut, hideShortsWidget |
| 31 | **Hide autoplay preview** | On | Adds an option to hide the autoplay preview at the end of videos. | — |
| 32 | **Hide end screen cards** | On | Adds an option to hide suggested video cards at the end of videos. | — |
| 33 | **Hide end screen suggested video** | On | Adds an option to hide the suggested video at the end of videos. | — |
| 34 | **Hide info cards** | On | Adds an option to hide info cards that creators add in the video player. | — |
| 35 | **Hide layout components** | On | Adds options to hide general layout components. | — |
| 36 | **Hide music playlists** | On | Adds an option to hide music playlists from the Save to playlist menu. Music playlists are selected in the settings or marked with the menu of a playlist page, or have one of a list of words in their name. | — |
| 37 | **Hide player flyout menu components** | On | Adds options to hide menu components that appear when pressing the gear icon in the video player. | — |
| 38 | **Hide player overlay buttons** | On | Adds options to hide the player Cast, Autoplay, Captions, Previous & Next buttons, and to hide or change the opacity of the player control buttons background. | — |
| 39 | **Hide related video overlay** | On | Adds an option to hide the related video overlay shown when swiping up in fullscreen. | — |
| 40 | **Hide related videos** | On | Adds options to hide related videos. | — |
| 41 | **Hide status bar** | On | Adds options to hide the system status bar, always or only in the tabletop mode of foldable devices. Swipe down from the top edge to show it for a moment. | — |
| 42 | **Hide timestamp** | On | Adds an option to hide the timestamp in the bottom left of the video player. | — |
| 43 | **Hide video action buttons** | On | Adds options to hide video action buttons in fullscreen and portrait modes. | — |
| 44 | **Miniplayer** | On | Adds options to change the in-app minimized player. Patching 21.28.208 and lower has more miniplayer types to choose from. | — |
| 45 | **Navigation bar** | On | Adds options to hide and change the bottom navigation bar (such as the Shorts button) and the upper navigation toolbar. | hideSearchAppShortcut, hideSubscriptionsAppShortcut |
| 46 | **Niconico comments** | On | Adds an option to show live chat and chat replay as comments that scroll across the video. | — |
| 47 | **Open Shorts in regular player** | On | Adds options to open Shorts in the regular video player. | — |
| 48 | **Open channel of live avatar** | On | Adds an option to prevent a channel's current live video from opening when tapping its avatar. | — |
| 49 | **Open system share sheet** | On | Adds an option to always open the system share sheet instead of the in-app share sheet. | — |
| 50 | **Open videos fullscreen** | On | Adds options to automatically open videos in fullscreen portrait or landscape mode. | — |
| 51 | **Override YouTube Music buttons** | On | Overrides YouTube Music buttons to open Morphe Music or any compatible third-party client. | — |
| 52 | **Playback in feeds** | On | Adds the 'Playback in feeds' setting of YouTube to the Morphe settings, where it is always available even if YouTube hides it, and an option to show the seek buttons of the videos that play in feeds. | — |
| 53 | **Player icon style** | On | Adds an option to change the style of the player button icons. | customIcons |
| 54 | **Restore home feed** | On | Adds an option to show an undo button after the Home feed is refreshed, which brings back the feed the refresh replaced. | — |
| 55 | **Restore original titles** | On | Adds an option to show the original video titles, video descriptions and channel descriptions instead of the auto-translated ones. | — |
| 56 | **Return YouTube Dislike** | On | Adds an option to show the dislike count of videos with Return YouTube Dislike, and the like count and like ratio on the thumbnails of feed videos. | — |
| 57 | **Return YouTube Username** | On | Adds an option to show channel names instead of handles in comments, below the video title and in Shorts. | — |
| 58 | **Reverse playlist autoplay** | On | Adds an option to autoplay playlists in reverse order, from the last video to the first. | — |
| 59 | **Shorts action buttons** | On | Adds Clear Screen and Download buttons and the view count to the Shorts player. The Clear Screen button works with YouTube 21.20 and newer. | — |
| 60 | **Shorts autoplay** | On | Adds options to automatically play the next Short, and a Shorts player menu item to turn it on or off. | — |
| 61 | **Shorts icon style** | On | Adds an option to change the style of the Shorts action button icons. | customIcons |
| 62 | **Snackbar** | On | Adds options to hide the snackbar or change its colors and shape. | — |
| 63 | **SponsorBlock** | On | Adds options to enable and configure SponsorBlock, which can skip undesired video segments such as sponsored content. | — |
| 64 | **Theme** | On | Adds options for theming, and settings to change the app foreground and background colors. | darkThemeColor, lightThemeColor |
| 65 | **Ungroup notifications** | On | Adds an option to show every video of the notifications that YouTube groups by channel as its own notification. | — |
| 66 | **Wide search bar** | On | Adds a wide search bar to the top of the home, subscription, notifications and You tabs. | — |

## misc (37)

| # | Feature (individual name) | Default | Description | Options |
|---|---|---|---|---|
| 1 | **AI channel filter** | On | Adds options to hide videos from channels flagged as AI-generated by the AiSList community list and to report AI channels from the video menu. | — |
| 2 | **Android Auto parked app mode** | On | Declares YouTube a parked video app, so Android Auto and DriveDeck list it on the car screen by themselves. Android Auto still needs Unknown sources in its developer settings for a patched app. | declareAsGame |
| 3 | **App refresh rate** | On | Adds an option to change the app refresh rate. | — |
| 4 | **Bypass link redirects** | On | Adds an option to bypass redirects and open the original link directly. | — |
| 5 | **Change picture-in-picture actions** | On | Adds options to change the buttons shown in picture-in-picture mode. | — |
| 6 | **Channel whitelist** | On | Adds options to allow whitelisting specific channels to show ads or override playback speeds. | — |
| 7 | **Check watch history domain name resolution** | On | Checks if the device DNS server is preventing user watch history from being saved. | — |
| 8 | **Daily video limit** | On | Adds an option to hide the Home and Subscriptions feeds once a number of videos is watched in a day. | — |
| 9 | **Disable QUIC protocol** | On | Adds an option to disable QUIC (Quick UDP Internet Connections) network protocol. | — |
| 10 | **Disable double tap actions** | On | Adds an option to disable player double tap gestures. | — |
| 11 | **Disable post history** | On | Adds an option to stop community posts you open or scroll past from being added to your YouTube history. | — |
| 12 | **Disable scrolling speed limit** | On | Adds an option to remove limits of how fast the home and subscription feed can be scrolled. | — |
| 13 | **Discord Rich Presence** | On | Adds an option to show the playing song or video on your Discord profile. | — |
| 14 | **Double tap to seek** | On | Adds additional double-tap to seek values to the YouTube settings menu. | — |
| 15 | **Download post images** | On | Adds a button and a menu item to download the images and GIFs of posts. | — |
| 16 | **Enable Shorts scrolling in incognito** | On | Adds an option to scroll through Shorts while in incognito mode. | — |
| 17 | **Enable debugging** | On | Adds options for debugging and exporting Morphe logs to the clipboard. | — |
| 18 | **Ghost mode** | On | Adds a ghost mode to watch videos without affecting YouTube watch history or recommendations. | — |
| 19 | **GmsCore support** | On | Allows the app to work without root by using a different package name when patched using a GmsCore instead of Google Play Services. | — |
| 20 | **Media notification controls** | On | Adds options to disable the seekbar and previous/next buttons in the media notification and headphone controls. | — |
| 21 | **Mute button** | On | Adds an option to show a player button that mutes the video audio. | — |
| 22 | **Network proxy** | Off | Adds settings to route supported network requests through an HTTP or HTTPS proxy. Including this patch may cause connectivity problems on certain devices | — |
| 23 | **Open links externally** | On | Adds an option to always open links in your browser instead of with the in-app browser. | — |
| 24 | **Open post images in fullscreen** | On | Adds an option to open the images of posts in fullscreen with one tap, instead of the posts feed. | — |
| 25 | **Open shared links** | Off | Adds YouTube to the share menu of other apps, to open YouTube links in shared text. | — |
| 26 | **PoToken provider** | On | Adds option to get PoToken using an external PoToken minter app. | — |
| 27 | **Remember live stream playback position** | On | Adds an option to remember the playback position of an ongoing live stream and resume from there when reopening that live stream. | — |
| 28 | **Remove background playback restrictions** | On | Removes restrictions on background playback, including playing kids videos in the background. | — |
| 29 | **Sanitize sharing links** | On | Removes the tracking query parameters from shared links. | — |
| 30 | **Series tracking** | On | Adds a series library to History with local progress and episode continuation. This patch works with YouTube 21.02 and newer. | — |
| 31 | **Settings assistant** | On | Adds AI search to the settings search: describe what you want to do, and on-device Gemini Nano or a downloaded AI model finds the settings. | — |
| 32 | **Settings menu filter** | On | Adds an option to hide items on the standard YouTube settings screen by their visible name. | — |
| 33 | **Spoof app version** | On | Adds an option to trick the app into thinking you are running an older version. | — |
| 34 | **Spoof device dimensions** | On | Adds an option to spoof the device dimensions which can unlock higher video qualities. | — |
| 35 | **Spoof video streams** | On | Adds options to spoof the client video streams to fix playback. | — |
| 36 | **Translate live chat** | On | Adds an option to translate live chat and live chat replay messages. | — |
| 37 | **Translate posts** | On | Adds a menu item to translate the text of posts. | — |

## video (11)

| # | Feature (individual name) | Default | Description | Options |
|---|---|---|---|---|
| 1 | **Disable DRC audio** | On | Adds options to disable DRC (Dynamic Range Compression) audio and loudness normalization. | — |
| 2 | **Disable video codecs** | On | Adds options to disable or force HDR, and to disable VP9 or AV1 codecs. | — |
| 3 | **Force original audio** | On | Adds an option to always use the original audio track. | — |
| 4 | **Playback buffer** | On | Adds an option to change the video playback buffer size. | — |
| 5 | **Playback speed** | On | Adds options to customize available playback speeds, set a default playback speed, and show a speed dialog button in the video player. | — |
| 6 | **Replay slower button** | On | Adds options to rewind and play part of the video at a slower speed, with a player button or by swiping left on the video. | — |
| 7 | **Skip silence** | On | Adds an option to automatically skip silent pauses in audio playback. | — |
| 8 | **Video delay** | On | Adds an option to delay the video, to keep it in sync with laggy Bluetooth audio. | — |
| 9 | **Video effects** | On | Adds an option to change the colors of videos or add visual effects, such as black and white. This patch works with YouTube 20.51 and newer. | — |
| 10 | **Video quality** | On | Adds options to set default video qualities and always use the advanced video quality menu. | — |
| 11 | **Voice over translation** | On | Adds additional voice over languages using text-to-speech synchronized to the video playback. | — |
