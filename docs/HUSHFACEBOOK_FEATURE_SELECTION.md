# HushFacebook feature selection

This is a separate selection list; it does not replace the authoritative 70-item custom checklist. No HushFacebook patches are selected, applied, or verified for HubBook by creating this list. IDs H001–H132 are selection labels assigned for this document, not upstream patch IDs.

Source: [HushFacebook v0.27.0 patch metadata at commit `add90ec59b749225142933f3d582f0f845952d7a`](https://github.com/SysAdminDoc/HushFacebook/blob/add90ec59b749225142933f3d582f0f845952d7a/patches-list.json); project: [SysAdminDoc/HushFacebook](https://github.com/SysAdminDoc/HushFacebook) (GPL-3.0). Descriptions below are upstream descriptions, and upstream may change them.

Upstream names version `589.0.0.103.55`, but lists architecture version codes **707827137** and **707827136**, not the input APKM’s **707827135**. Compatibility with this HubBook build, cloning, push and every individual feature is unverified. `Default` below describes upstream patch selection, not whether an in-app switch is on. Many patches include multiple separately configurable settings; see the description.

The user’s constraints remain: contacts/calendar permissions stay; FCM/MQTT delivery and security-alert pushes must be preserved. Do not apply conflicting clone, settings, UI, or notification patches without compatibility checks. The glass redesign is still a concept.

## Ads (11)

### [ ] H006 — Block Instant Games ads

Games you play inside Facebook show no ads, so you can keep playing without breaks. A rewarded ad gives no reward unless you also turn on the switch that counts it as watched. On by default. Turn it off in Hushfacebook settings > Menu.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H008 — Block background ad prefetch

Stops the jobs Facebook runs in the background to download ads, and the model it ranks them with, before you ever see them. Works as soon as you patch it in, with no switch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H010 — Block promotional notifications

Blocks the kinds of notification you pick, such as trending videos, memories and birthdays, so you get fewer pings you don't care about. Messages, friend requests, comments and login alerts always come through. Starts off. Turn on the kinds you want in Hushfacebook settings > Notifications. That section also has a row that marks every notification read at once.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H020 — Disable Audience Network

Stops Facebook serving its ads inside other apps on your phone. Those apps show their own ads or none, and their rewarded ads may fail. Works as soon as you patch it in, with no switch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H043 — Hide affiliate product links

Removes the shopping cards that affiliate links add to reels, feed posts and comments, plus Shop now cards on reels and the shop banner on a profile you open from one, so you see fewer sales pitches while you scroll. On by default. Turn it off in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H052 — Hide sponsored Marketplace listings

Removes ads and boosted listings from Marketplace's feed and search results, so you see more of what people are selling. Listings people post stay. It also reads rules typed into Marketplace search: "word" keeps titles with the word, -word hides titles with it and in:place keeps listings in that place, and an Adv. Filters button writes them for you. The search rules, the button and the switches that hide the whole feed, listings that only ship or eBay listings are off until you turn them on in Hushfacebook settings > Marketplace.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H053 — Hide sponsored posts

Removes sponsored and promoted posts from the news feed, with no gap left behind, so you see fewer ads. It also keeps the floating ad button off an ad's comments. On by default. Turn it off in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H054 — Hide sponsored profile posts

Removes the ads between posts on someone's profile or a Page, so you only see what they posted. On by default. Turn it off in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H055 — Hide sponsored reels

Removes ads from Reels and Watch, including product banners over reels and ads in the middle of videos, so you can watch without interruptions. On by default. Turn it off in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H056 — Hide sponsored search results

Removes the ads from Facebook's search results, so you see the people, Pages and posts you searched for. On by default. Turn it off in Hushfacebook settings > Search.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H057 — Hide sponsored stories

Removes ad cards from the story viewer, so swiping through stories shows only what people posted. On by default. Turn it off in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

## Feed (15)

### [ ] H035 — Hide AI-detected posts

Removes posts and reels Facebook marked as made with AI, posts creators labeled as AI, posts with Meta's AI characters and Meta AI cards in the feed. Only the Meta AI cards switch starts on. Change them in Hushfacebook settings > News feed and Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H039 — Hide Meta AI questions under posts

Removes the row of Meta AI questions Facebook adds under some posts, for a cleaner feed. The post and its buttons stay. On by default. Turn it off in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H045 — Hide post prompts

Removes the strip Facebook adds to some posts, like "Are you interested in this post?", "Show less" or follow suggestions, so posts look less cluttered. No gap is left. On by default. Turn it off in Hushfacebook settings > News feed. Ten more switches there, Hide the Follow link on posts, Hide the Subscribe link on posts, Hide the Join button on posts, Hide the X on posts, Hide counts on posts, Hide the reaction preview on posts, Show reactions on the Like button, Hide friends' reactions on photos and videos, Hide who reacted under posts and Show Comment on posts with comments off, start off.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H046 — Hide posts by words

Hides feed posts with words you list, or from people, Pages, groups or sites you list, so you skip topics you're tired of. Photo, video, link and colored background posts, every post a Page wrote, or posts in languages you don't read can go too. Your words and link posts also work on profiles, Pages and in groups, and in search results once you turn that on. On the Reels tab they go by each reel's caption, and so do other languages. Starts off. Turn it on in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H048 — Hide profile pictures

Switches that take the profile picture off the top of posts, off comments and off reels, so the name starts where the picture was, a size for each of those pictures, and switches that draw the ones on posts, comments and the friends list, or the ones on reels, as rounded squares. Everything starts off. Find them in Hushfacebook settings > News feed, Comments and writing, and Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H051 — Hide seen posts

Keeps posts you've already scrolled past out of the feed when it loads again, for 1, 3, 7, 30 or 90 days, so you see something new. The list stays on your phone. Starts off. Turn it on in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H059 — Hide suggested and promoted posts

Removes what Facebook adds to the feed besides ads, like "Suggested for you" posts, "People you may know" and suggested groups, so you see more from people you follow. Most of its switches are on by default. Change them in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H063 — Hide the Feeds header

Takes the title row and the All, Favorites, Friends, Groups and Pages filters off the top of the Feeds tab, so it opens straight on posts. Starts off. Turn it on in Hushfacebook settings > News feed, then restart Facebook.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H076 — Keep post dates

Keeps the date under the poster's name, so you can always tell how old a post is. Facebook's newer header can swap it for rotating details, and on some phones the line goes blank. On by default. Turn it off in Hushfacebook settings > News feed. The same page can leave the song out of that line and make the time bold.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H090 — Photo carousel

Shows a post's photos and videos in a row you swipe through, one at a time with a 4/10 count and dots, instead of a grid. Starts off. Turn it on in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H094 — Post action buttons

Adds Facebook's own Save button next to Like, Comment and Share under posts, and a Download button on posts with a video or photos that saves them the way the post's menu does. It can also take Like, Comment, Share, Send, Save or the Stars and gifts button out of that row, hide the Messenger Send message bar some posts get, and keep a tap on the row's empty part from opening the comments. Each has its own switch, and they all start off. Find them in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H106 — See who shared

Adds See who shared to a post's menu, which opens Facebook's list of the people who shared it. Starts off. Turn it on in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H111 — Show full post text

Shows all of a post's text in the feed, and a reel's caption, so you don't have to tap See more. A tap on the text folds it back. Starts off. Turn posts on in Hushfacebook settings > News feed, and reel captions under Reels and Watch, where an open or folded caption can also sit on a dark box like subtitles. The names on reels and stories can get the same box, and so can a name drawn over a video in the feed. A long name at the top of a post, or at the bottom of a reel, can wrap onto a second line instead of getting cut off. Posts can also show their text in the regular font and size, without bold or bigger headings.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H122 — Translate posts

Translates posts in another language through Google Translate, from a Translate line under the post or by themselves. Starts off. Turn it on in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H124 — Turn off auto-translation

Shows posts, comments and reel captions in the language they were written in, instead of Facebook's automatic translation, so you read people's own words. See translation still works, and a second switch takes that link off posts and comments. Both start off. Turn them on in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

## Reels (8)

### [ ] H014 — Clean up Reels

Hides clutter on reels, such as the Follow button, comment previews, Remix and Use template buttons and Threads cards or Meta promos between reels, so more of the video shows, and can play each reel once instead of over and over, keep its original audio instead of a Meta AI dub, drop the search suggestions under the caption, over the comments and at the top of a profile's reels, or hide the like, comment and share counts, the Like, Comment, Repost, Share, Save or speaker button, the line naming the reel's sound, the "AI content" or "Show your support" label or the hashtags in its caption. It can also keep the Reels tab to accounts you follow, leave out reels with fewer likes than a number you pick, open a video you tap in the feed on its own, with no reels after it, do the same for a reel you open from a link or a chat, keep the Add friend pop-up off a reel someone who isn't your friend sent you, play a feed video again right there when you tap Watch again instead of opening Reels, play a video you tap in Saved in the video player instead of Reels, go on to the next reel in Saved instead of a suggested one, keep reels playing without stopping to ask "Are you still watching?", fill a tall screen with a reel or a full-screen video instead of leaving black bars around it, with a pinch to see one reel whole, take the UP NEXT bar off the bottom of a video you open from the feed, hide the Fullscreen button under a wide video or the full-screen and picture-in-picture buttons on videos in the feed and search results, take the gray circles or the rewind and forward buttons off the buttons over a paused video, or put the speaker right above the play button, stop the "This is taking a while" message when a video is slow to load, and play whole reels in the feed's Reels row instead of the same second over and over, or show reels in the feed at their own shape instead of cut down to a wider frame, or keep the Comment button on reels with comments turned off so you can read them, put Like, Comment, Share and Save back beside long videos, and hide the one-tap Subscribe button some authors get instead of Follow, or Search and the button beside it at the top of a video you open and of the Reels tab, and show when a reel or video was posted, or take "New for you" off the line under a reel's author, or give text on the Reels tab a size of its own. Its Burn-in guard can fade a reel's buttons, caption and bars when you leave them alone, so they don't burn into the screen. With Turn off HDR brightness patched too, it can show Reels in gray, video and all. Starts off. Turn on the parts you want in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H024 — Double tap to skip

A double tap on the left or right edge of a reel or video skips back or forward 10 seconds, or 5 on one under 30 seconds. Starts off. Turn it on in Hushfacebook settings > Reels and Watch. Hide the skip seconds there, also off, keeps the +5s or -10s off the screen while the skip still works.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H041 — Hide Reels in the feed

Removes the rows of reels between posts and the reels Facebook adds where your feed ends, so the feed sticks to posts. A reel a friend posts stays. Starts off. Turn it on in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H050 — Hide reel interest prompts

Removes the "Are you interested in this reel?" prompt and the survey between reels asking how well a video matches your interests, so reels play without the interruption. On by default. Turn it off in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H083 — Newest reels first

Plays the newest posted of the reels Facebook has loaded for you first in the Reels tab, instead of Facebook's own pick. It can't fetch newer reels. A second switch lists a profile's Reels tab with its most viewed reels first, and a third gives it Facebook's own Latest, Most popular and Oldest buttons. Starts off. Turn it on in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H086 — Open comments with a gesture

Open a reel's comments with a double tap or a long press, on the sheet the Comment button opens, instead of liking or holding, and a feed post's with a long press on its photo or name line. Starts off. Turn it on in Hushfacebook settings > Reels and Watch. It also lets a long press on a post's text open that text to select part of it, a switch in Hushfacebook settings > News feed. Two more switches there make holding a post's photo, or its video, open its reactions or give one reaction you pick.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hold a reel for 2x`, `Hushfacebook settings`, `Turn off double tap to like`.

### [ ] H120 — Tap shows the controls

A tap on a playing reel shows its controls and lets it keep playing, so you can skip or mute without stopping it. The button in the middle still pauses. Starts off. Turn it on in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H125 — Turn off double tap to like

Stops a double tap on a reel, a video or a photo in the feed from liking it, so you don't like things by accident. A single tap still plays, pauses or opens the photo, and the Like button still works. Starts off. Turn it on in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

## Stories (10)

### [ ] H015 — Clean up the story viewer

Switches that take the song and effect credits and the Subscribe and Follow buttons off a story, the suggested replies or the whole reply bar off the bottom, the Up next cards off the next people's stories and the end of someone's stories, the cards between stories that ask you to make your own, and the question asking if you're interested in a Page's stories out of the viewer. Two more add a thin progress bar along the bottom like the one on Reels and swap the cube turn between people's stories for a plain slide. Another puts how long ago a story was posted next to the name on stories that leave it out, like a Page's. All start off. Turn them on in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H042 — Hide Stories tray

Hides the row of stories at the top of the feed, the stories between posts, or the "What's on your mind?" row at the top of Home, so you reach posts sooner. Starts off. Turn on the parts you want in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H058 — Hide story rings

Switches that take the story and LIVE rings off profile pictures at the top of posts, next to comments and on profiles, one for each. All start off. Turn them on in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H060 — Hide suggested stories

Removes stories Facebook suggests from people and Pages you don't follow, and the "Find friends from contacts" card, so the Stories tray sticks to people you know. On by default. Turn it off in Hushfacebook settings > Stories, where more switches, all off at first, also hide the Create story tile, the Pages you follow, the people you know and the stories you've already watched, keep only the ones you've watched, or move the ones you've watched to the end. With Round stories tray patched in too, the ones you've watched can show grayed out on Home.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H080 — Longer music on photo stories

A song you add to a photo for your Story plays for up to 30 seconds instead of 15. Starts off. Turn it on in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H093 — Pinch to zoom

Pinch a story, a video in your feed, or a photo on someone's profile or in Photo carousel to zoom in, like you can on other photos in the feed. It goes back when you let go, unless you turn on Stay zoomed under it, which keeps the zoom until you tap or press Back. Keep videos playing while zoomed, another switch under it, lets a video play on while you zoom, stories included, and with Stay zoomed you press and hold to pause it. Starts off. Turn it on in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H099 — Round stories tray

Draws the stories row on Home as round pictures at a size you pick, like Instagram. Starts off. Turn it on in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H115 — Stop Story auto-advance

Keeps each story on screen until you tap or swipe, so you can take your time with it. A second switch replays a finished story from the start. Starts off. Turn it on in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H117 — Story viewer taps

A tap in the middle of a story shows a play and pause button, like Reels, and a second switch makes stories change only on a double tap, so a single tap pauses or plays instead. Both start off. Turn them on in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H128 — Upload Stories in HD

Videos you post to your Story ask Facebook for its high upload quality instead of standard, so they can come out sharper. Starts off. Turn it on in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

## Playback (13)

### [ ] H019 — Default playback quality

Plays videos, reels and video stories at the quality you choose, such as Data saver or up to 720p, instead of what Facebook picks. Lower saves data, higher looks sharper. Starts off. Turn it on and pick a quality in Hushfacebook settings > Video and audio.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H032 — Frame step

With a reel or video paused, a tap on its right side steps one frame forward and a tap on its left side one frame back, so you can stop on the exact moment you want. Starts off. Turn it on in Hushfacebook settings > Video and audio.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H068 — Hold a reel for 2x

Hold a reel to play it at double speed, and let go to go back to normal. Handy for skimming. The reel's more button still opens Facebook's long-press menu. A second switch does the same for videos playing in the feed and in Watch, and a third keeps the plain 2x pill without Facebook's "Pull down to lock 2x speed" hint. All start off. Turn them on in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H074 — Keep feed videos muted

Feed videos start with the sound off every time you open Facebook, and only a tap on a video's speaker or the volume up key turns it on. It can also keep a long watch of a video you open from turning the feed's sound on. Starts off. Turn it on in Hushfacebook settings > Video and audio.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H075 — Keep playing in the background

A video you started with a tap, or a reel you swiped to in Reels, keeps its sound when you leave Facebook, with Facebook's own notification to pause it. A reel can go on to the next one instead of playing again. A headphones button in the picture-in-picture window does the same for the video in it. All start off. Turn them on in Hushfacebook settings > Video and audio.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H077 — Keep the progress bar

Keeps every reel's progress bar full size and moving smoothly, with the time above it, so you can drag it without tapping first. Also keeps a full-screen video's controls on screen until you tap, and another switch lets a tap anywhere on the bar jump there. Starts off. Turn it on in Hushfacebook settings > Video and audio.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H078 — Keep the reel speed

A speed you pick in a reel's menu stays for the next reels, even after Facebook restarts, so you don't set it every time. Pick normal speed to go back. On by default. A second switch for feed and Watch videos starts off. Live videos that have ended get Playback speed in their gear menu too, also on by default. Another switch, off to start, puts Playback speed from 0.5x to 3x in a feed or Watch video's three-dot menu. All of it is in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H092 — Picture-in-picture

Keeps reels and videos from the Reels and Video tabs, or full screen, playing in a small window when you leave Facebook, so you can watch while using another app. Needs Android 12 or later. Starts off. Turn it on in Hushfacebook settings > Video and audio.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H098 — Resume long videos

A video longer than two minutes picks up where you left off the next time it plays, in the feed or full screen, so you don't lose your place. Reels, live videos and ads start as usual. Remember what you watch, a second switch, keeps a list on your phone of the reels, videos and stories you watched, under Recently watched. Both start off. Turn them on in Hushfacebook settings > Video and audio. It also lets Take breaks count reels for its Also break after reels switch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H113 — Skip silent parts

Plays videos, reels and stories past the silent stretches in their sound, so talks and how-tos get to the point sooner. Starts off. Turn it on in Hushfacebook settings > Video and audio. With Resume long videos patched too, a video's menu can keep the silent parts in that one video.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H121 — Tap to play

Videos, reels, stories and music wait for your tap instead of starting by themselves, so nothing plays until you want it to. A separate switch adds a play/pause button to feed videos. The switches start off in Hushfacebook settings > Video and audio.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H123 — Turn off HDR brightness

Stops HDR videos and photos from turning your screen up to full brightness, which can be harsh in the dark. They keep their resolution. A second switch fixes pale, washed-out reels on phones that show them that way. Its switches start off. Turn them on in Hushfacebook settings > Video and audio.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H131 — Video buffer

Picks how much of a video loads before it starts and while it plays. Low starts videos sooner and uses less data. Medium and Maximum wait a little longer to start and keep more loaded ahead, which can help on a slow connection. Starts at Facebook's choice. Pick a size in Hushfacebook settings > Video and audio. Whatever the size, a paused video that's still loading when you leave Facebook stops waking your phone a hundred times a second.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

## Downloads (5)

### [ ] H025 — Download any photo

Shows Save photo on every photo you open, even where the poster turned saving off, and saves the largest size so you get the best copy. A long press on a comment with a photo or GIF in it offers Save photo or Save GIF. On by default. Turn it off in Hushfacebook settings > Downloads.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H026 — Download any reel

Adds a Download button beside every reel and a Download row to its More menu, so you can keep reels on your phone. Videos save at the quality you set, best by default. The More menu also gets Copy caption, which copies the reel's whole caption. On by default. Turn either off in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H027 — Download any story

Adds Save to the menu of any story, including stories with music, so you can keep the ones you like. Videos save at the quality you set, best by default. On by default. Turn it off in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H028 — Download any video

Adds Download to phone to the menu of videos in the feed, in Watch and in the photo and video viewer, so you can save them to watch later. A post with several videos gets Save all videos. A video comment gets Save video when you long-press it. Videos save at the quality you set, best by default. Starts off. Turn it on in Hushfacebook settings > Downloads.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H101 — Save files to Downloads

Puts a PDF, document or other file you download from a post in your phone's Downloads folder, where a file manager can open it. Facebook kept those in a folder no file manager could reach. On by default. Turn it off in Hushfacebook settings > Downloads.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

## Chats (6)

### [ ] H012 — Chat background

Gives chats that open inside Facebook a background color of your own, one for every chat or one for a single chat, or a fade between two. Only your phone shows it. Nobody in the chat is told, and the chat's theme stays as it is for everyone else. Nothing changes until you pick a color in Hushfacebook settings > Chats and Messenger.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H013 — Clean up Facebook's chat list

Tidies Chats inside Facebook. One switch empties the row of notes and who's active above your chats, and another removes promotional banners like the one asking you to turn on notifications. A third takes the Meta AI button off the search row and the search screen. Your chats stay. Starts off. Turn on the parts you want in Hushfacebook settings > Chats and Messenger.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H064 — Hide the Get Messenger card

Hides the "Get the Messenger app" card at the top of Chats when Messenger is already installed. A patched Facebook may not see that Messenger is there, so it keeps showing the card. On by default. Turn it off in Hushfacebook settings > Chats and Messenger.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H084 — Open Messenger from the top bar

Makes the Messenger icon at the top of Facebook open the Messenger app instead of Facebook's own Chats, if you'd rather chat in Messenger. Without Messenger installed, Chats opens as before. Starts off. Turn it on in Hushfacebook settings > Chats and Messenger. Also carries Leave calls and chats to Messenger, a separate switch that starts off and leaves calls and chat notifications to Messenger while it's installed and enabled. Restart Facebook after changing the switch or whether Messenger is installed or enabled, so call routing updates. Open chats in Messenger, another switch that starts off, opens chats in Messenger instead of inside Facebook, the Message button on a profile included. A copy of Messenger under another name, like HushMessenger installed beside Meta's apps, works for it too. Calls you start in Facebook's chats open Facebook's own call screen, even where Facebook would send you to the Play Store page for Messenger.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H107 — Send chat photos and videos at original quality

Photos and videos you send from chats that open inside Facebook go out as the originals instead of smaller copies, so they arrive sharp. Very large files are still shrunk. Starts off. Turn it on in Hushfacebook settings > Chats and Messenger.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H109 — Share to Facebook chats

Puts Facebook chats in Android's share menu, for when your chats are inside Facebook instead of the Messenger app. Share a photo, video or link there and it's saved to your gallery or copied, then Facebook opens on your chats so you can pick one and send it. Starts off. Turn it on in Hushfacebook settings > Chats and Messenger.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

## Comments (6)

### [ ] H017 — Comment sheet options

Small fixes for comments. Stop a long press on Like from opening reactions, or only a hold whose finger stopped the scrolling feed, hide the GIF and sticker buttons, have the sticker button open plain emoji, keep stickers out of the comment box, show every reply without tapping View replies, load a whole reply thread as you scroll, load the comments Facebook hides behind View hidden comments, close an open reply thread with a Hide replies button, open more replies with a tap anywhere on their row, hide the comments under feed posts, hide the thumbs-down on comments or turn it into a Block button, put Block on reaction lists, hide Like on comments, hide Reply on comments, make comments read only with Like, Reply and the comment box gone in one switch, hide badges like Top fan on comments, hide Related groups under group posts, hide comments with shop links or your words, show only the comments a search matches, hide who is typing and the new comments pop-up, keep every reaction beside a comment's count, hide the emoji row over the comment box, keep the keyboard closed when comments open, stop a tap on a post's text from opening its comments, hide the reactions, Reply, Copy, Report, Hide comment, Share and View edit history a held comment offers, hide the line over the comment box, hide the comment box under full-screen videos, and hide the comment box and reactions along the bottom of live videos. Starts off. Turn on the parts you want in Hushfacebook settings > Comments and writing.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H018 — Default comment order

Opens comments in the order you choose, Most relevant, Newest, All comments or Oldest, instead of the one Facebook picks. Handy if you always want the newest first. Starts off. Turn it on and pick an order in Hushfacebook settings > Comments and writing.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H029 — Fold long text

Lets you pick how many lines a long post or comment shows before See more, from 1 to 20, so you can fold sooner or read more before tapping. Starts at Facebook's choice. Pick the lines for posts in Hushfacebook settings > News feed, and for comments under Comments and writing. Reel captions get a count of their own under Reels and Watch. While Show full post text is on, posts still show whole.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H037 — Hide Meta AI comment summaries

Removes Meta AI's summary of the comments from the top of the comment sheet and from under posts, so you read what people actually wrote. The comment shown under a post comes without the reply Facebook picks for it, as it does beside a summary. Starts off. Turn it on in Hushfacebook settings > Comments and writing.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H085 — Open comments at full height

Opens the comment sheet at full or half height instead of part way up. Full height fills the screen on posts, videos, reels and stories. Half height covers half the screen, and the reel or video keeps playing above it. On reels and videos, Comment opens that sheet instead of the split view. Other switches pause a reel while its comments are open, let a tap on the reel above a half-open sheet play or pause it, and put a magnifier at the top of the comments that searches them for your words. All start off. Turn them on in Hushfacebook settings > Comments and writing.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H119 — Tag suggestions only after @

Stops Facebook offering people to tag while you type ordinary words in posts and comments, so names don't pop up in your way. Typing @ still brings up the list. Starts off. Turn it on in Hushfacebook settings > Comments and writing.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

## Privacy (13)

### [ ] H003 — Allow screenshots

Lets you take screenshots and screen recordings on the pages where Facebook blocks them, so you can keep a copy of what's on screen. Starts off. Turn it on in Hushfacebook settings > Privacy.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H004 — Ask before a like

Switches that make a tap on Like under a post, beside a reel or under a comment, on Follow in a post or beside a reel, on Add friend, Follow or Like at the top of a profile or Page, or on a reaction at the bottom of a story, ask first, and only Continue goes ahead, so a stray tap doesn't like, follow, add or react. The story waits while the question is up. All seven start off. Turn them on in Hushfacebook settings > News feed, Reels and Watch, Stories, and Comments and writing.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H007 — Block ad telemetry

Stops Facebook watching for screenshots of ads and reporting which apps you install after seeing ads, and stops several of the ways it sends your phone's advertising ID, so less of what you do feeds its ad tracking. Works as soon as you patch it in, with no switch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H011 — Block screenshot detection

Stops Facebook noticing when you take a screenshot or record the screen, in the feed, Reels, chats and everywhere else, so it can't react to it. Starts off. Turn it on in Hushfacebook settings > Privacy.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H022 — Don't save search history

Stops Facebook from adding what you search for, and the pages and profiles you open from a search, to your search history, so there's nothing to clear by hand. Searches already there stay until you delete them. Starts off. Turn it on in Hushfacebook settings > Search.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H023 — Don't send reel watch history

Stops sending Facebook the reels and videos you've watched, where you stopped in a video and how long you watched it, so they stay out of Videos you've watched in your activity log and Facebook learns less about what you watch. Videos you've already seen may come back. Starts off. Turn it on in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H033 — Friends no longer on your list

Keeps a copy of your friends list on your phone each time you scroll Profile > Friends > All friends to its end, and tells you who's no longer on it since the time before. Someone who unfriended you, someone you unfriended and a closed account all show the same way. Starts off. Turn it on in Hushfacebook settings > News feed, where the list of who dropped off is.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H049 — Hide read receipts

People you chat with in chats that open inside Facebook don't see that you've read their messages, so you can read now and reply later. Replying may still show you've read it. Starts off. Turn it on in Hushfacebook settings > Privacy.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H067 — Hide typing indicator

Others don't see that you're typing, in chats that open inside Facebook and in comment boxes, so you can write without anyone watching. Your messages send as usual. Starts off. Turn on the parts you want in Hushfacebook settings > Privacy.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H069 — Hold back analytics uploads

Stops Facebook sending its usage reports in the background and skips the learning jobs it runs on your phone, so less about how you use the app leaves it. A second switch holds back the camera roll processing that uploads your photos and details about them for sharing suggestions. A third stops Facebook keeping the motion sensor busy the whole time it's open, so phone gestures like a flashlight shake keep working. All three start off. Turn them on in Hushfacebook settings > Privacy, then restart Facebook.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H100 — Sanitize sharing links

Takes Facebook's tracking tags off links you share or copy, so you share a clean link. A facebook.com/share/ link is made for one share, so Facebook can still trace that kind back to you, and a switch that starts off shares the post's own link in its place. On by default. Both are in Hushfacebook settings > Links and sharing.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H112 — Skip location prompts

Stops Facebook from showing its page asking you to allow Location Services, the one with Skip and Continue that comes up after you sign in. On by default. Turn it off in Hushfacebook settings > Privacy.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H132 — View stories anonymously

Keeps you off the viewer list of stories you watch, because Facebook isn't told which ones you've seen. Replying or reacting still shows you. Stories you watch to the end show as watched on this phone only, until that person posts a new one. Starts off. Turn it on in Hushfacebook settings > Stories.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

## Navigation (11)

### [ ] H009 — Block background-return feed refresh

Keeps your place in the feed when you come back to Facebook within ten minutes, or any time with No time limit on, so you don't lose what you were reading. Pages and other people's profiles stay where you left them too. A second switch, Back leaves Home where it is, stops Back on a scrolled Home from jumping to the top and reloading, and Back on Home leaves Facebook sends Facebook to the background instead. All start off. Turn them on in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H030 — Following feed on Home

Makes Home show the newest posts from the friends, groups and Pages you follow instead of Facebook's ranked feed, so you see what they posted rather than what Facebook picks. Home shows, right below it, asks Facebook for one of the Feeds tab's filters (Friends, Favorites, Groups or Pages) instead. When that filter has nothing new, Facebook can fill Home with suggested posts and reels, so pair it with Hide "Suggested for you" posts and Hide Reels in the feed. Starts off. Turn it on in Hushfacebook settings > Opening Facebook.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H061 — Hide tab badges

Takes the dot and count off the tabs you pick, and Facebook's count off its app icon, so the app nags you less. Notifications still arrive and still show in the Notifications tab. Starts off. Turn on the ones you want in Hushfacebook settings > Tabs and navigation.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H062 — Hide tabs

Takes the tabs you pick off the tab bar, such as Friends, Marketplace, Groups, Gaming or Events, so the bar only has what you use, and puts the ones left in the order you want. Each page stays in the Menu. Starts off. Pick the tabs and their order in Hushfacebook settings > Tabs and navigation, then restart Facebook.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H065 — Hide the Reels tab

Takes the Reels tab, called Video on some accounts, off the tab bar, so Reels isn't one tap away. Reels in your feed and reel links still open. Starts off. Turn it on in Hushfacebook settings > Reels and Watch, then restart Facebook.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H066 — Hide the Reels tab dot

Takes the new-item dot and count off the Reels tab, called Video on some accounts, so it stops calling for your attention. Other tabs keep theirs. On by default. Turn it off in Hushfacebook settings > Reels and Watch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H081 — Marketplace only

Turns Facebook into a Marketplace app for buying and selling without the feed. The tab bar keeps only Marketplace, Notifications and your profile or Menu, and Facebook opens on Marketplace. The Events only switch does the same for Events once you pin Events in Facebook's Customize the bar. Both start off. Turn one on in Hushfacebook settings > Opening Facebook, then restart Facebook.

- Upstream default patch selection: selected.
- Upstream dependencies: `Block promotional notifications`, `Hushfacebook in the Menu`, `Hushfacebook settings`, `Open on a chosen tab`, `Patch`.

### [ ] H089 — Open on a chosen tab

Opens Facebook on the tab you pick when you start it from its icon, so you can skip the feed. It's Marketplace unless you change it. Starts off. Turn it on in Hushfacebook settings > Opening Facebook.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H102 — Saved button in search

Adds a Saved button at the end of the search bar, so your saved posts and videos are one tap away. Starts off. Turn it on in Hushfacebook settings > Search.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H104 — Search inside profiles

Makes the search button at the top of a profile or Page search only that profile or Page, so you can find its older posts without scrolling. Starts off. Turn it on in Hushfacebook settings > Search.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H118 — Tab bar at the bottom

Moves Facebook's tab bar to the bottom of the screen on accounts that have it at the top, where it's easier to reach. `Tab bar position` can also put it at the top, as older Facebook had it, or leave it where Facebook puts it. `Tab bar while scrolling` lets it slide away as you scroll or keeps it on screen, and another switch keeps the top bar on screen. One gives tablets and unfolded phones the phone layout so the bar can move there too, and another keeps the feed in a column down the middle on those big screens. One makes the top bar and the tab bar see-through. `Top bar color` paints the top bar on Home and the strip behind the status bar a color you type, and `Top bar second color` turns that into a fade from left to right. Blank keeps Facebook's own, and it works with the see-through bars on or off. `Home feed picture` puts a picture of yours behind the Home feed, cut to fit and still while the posts scroll over it. `Feed behind the status bar` lets Home's posts scroll on up behind the clock and battery. Another hides the phone's status bar on the main screen until you swipe down from the top, and another keeps the Reels tab's bars light in light mode, like the other tabs. One hides the tab bar on the Reels tab alone, so the reel gets the whole screen. Another makes a long press on the profile tab open your Activity log, and one makes a long press on Home open Hushfacebook settings. With `Hide posts by words` in your build, another has that long press list the choices of Hide posts older than, so you can change it right from the feed. Three more take the Messenger button, its unread count or the Facebook logo out of the top bar. Starts off. Pick it in Hushfacebook settings > Tabs and navigation, then restart Facebook. The see-through, top bar color, feed picture, status bar, centered feed and Reels tab rows sit under Appearance.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

## Interface (15)

### [ ] H036 — Hide Menu promotions

Hides the Upgrades and Also from Meta sections and the Muse card in Facebook's Menu, so the Menu has fewer ads for Meta's products. Settings, Help and your shortcuts stay. On by default. Turn it off in Hushfacebook settings > Menu. Switches there, off by default, also hide the Meta AI shortcut, the Your shortcuts row, the Create Facebook Page row or the whole Help and support section and keep Settings and privacy open, and a list there hides the Menu tiles and Help, Settings and Subscriptions rows you pick, such as Gaming or Orders and payments.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H038 — Hide Meta AI in search

Removes the Meta AI answer and Ask Meta AI prompts from search results, and stops suggestions from sending your search to Meta AI. You get plain results for people, groups, Pages and posts. On by default. Turn it off in Hushfacebook settings > Search.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H040 — Hide Meta upsells

Hides Meta's pushes for its other products, such as Edits, Threads cross-posting, Meta Verified, avatar stickers, Meta AI's Imagine and the Forum app, so you see fewer sales pitches. Starts off. Turn on the parts you want in Hushfacebook settings > Meta's other products.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H044 — Hide carrier data banners

On carriers with Facebook Flex, hides the Data mode bar with its buy mobile data button, or the purple Free mode bar, so the feed gets that space back. Both switches start off. Turn them on in Hushfacebook settings > Appearance.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H047 — Hide profile notes

Hides the note bubble on profile pictures, the Drop a thought prompt on your own profile included, and with switches of their own the Send a gift button on other people's profiles, the Message, Add friend and Follow buttons at the top of profiles and Pages, and the Show your profile is verified and Turn on professional mode rows in your own profile's three-dot menu. All start off. Turn them on in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H079 — Local profile counts

Shows friends, followers and following counts you type yourself on your own profile, on this phone only. Other profiles and Facebook's real numbers aren't touched. Starts off. Turn it on in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H087 — Open in Facebook from the share menu

Adds Open in Facebook to Android's share menu. Share a Facebook link or page to it from Messenger's browser or any other app, and it opens here instead of in that app. Works as soon as you patch it in, with no switch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H088 — Open links in external browser

Opens web links in your own browser instead of Facebook's built-in one, without Facebook tracking the click. Facebook pages still open in the app. On by default. Turn it off in Hushfacebook settings > Links and sharing. A second switch, on by default under Privacy, stops Facebook's browser keeping a history of the links you open in it. A Page's Events link opens on that Page's Events tab instead of Home, whichever way the switches are set.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H095 — Post menu items

Lets you hide rows you never use from the three-dot menu of posts and reels, such as Interested, Not interested or Cast, so you can't tap them by accident. Nothing is hidden until you pick. Two switches can also show a post's whole menu on the first tap and turn the menu to frosted glass. They're all in Hushfacebook settings > News feed.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H103 — Search date range

Adds a from and to date picker to the Date posted filter in post search, in place of the list of years, so you can narrow results to a few days or a stretch of months. Starts off. Turn it on in Hushfacebook settings > Search.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H105 — Search posts tab

Puts the Posts chip back in the row over search results, after Reels, so you can see only posts for what you searched. A Videos chip can go in next to it too, and the Meta AI chip can come out. Turn each on or off in Hushfacebook settings > Search.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H108 — Share sheet items

Lets you hide items you never use from Facebook's share sheet, such as WhatsApp, Meta AI or Copy link, so the ones you want are easier to reach. Nothing is hidden until you pick. Choose them in Hushfacebook settings > Links and sharing, where two switches that start off also take away the buttons that send to the people you picked as a new group chat and the row of people Facebook suggests sending to.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H110 — Show View profile on Marketplace sellers

Adds View profile to every seller's Marketplace page. It opens their regular Facebook profile, so you can check who you're buying from. Facebook shows that button to only some accounts. On by default. Turn it off in Hushfacebook settings > Marketplace.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H126 — Turn off haptics

Stops the short vibrations Facebook plays when you tap and swipe in it, if you find them distracting. Your keyboard and your phone's own vibrations stay. Starts off. Turn it on in Hushfacebook settings > Appearance.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H127 — Turn off screen transitions

Shows Facebook's tabs, Menu, photos and new screens at once, without the slide or zoom between them, so the app feels quicker. Swipes and animations inside a page stay. Starts off. Turn it on in Hushfacebook settings > Appearance.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

## Theme (9)

### [ ] H001 — AMOLED black theme

Makes Facebook's dark mode black, or a dark color you pick, instead of dark gray, which can save battery on OLED screens. Cards and menus stay a shade lighter than the page. Turn on Black cards in Hushfacebook settings > Appearance to make them black too, and Lines between posts there for a thin gray line between posts in the feed. Light background color there gives light mode a soft color in place of white. Turn on dark mode in Facebook first. It isn't selected by default because undoing it means patching again. Turn on Expert mode in Manager to pick it.

- Upstream default patch selection: not selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.
- Patch option: **Background color** — The color dark mode's backgrounds use, as a six-digit color code (#RRGGBB), like #0D1117. Leave it blank for black. Cards and inputs get a slightly lighter shade. Grays up to about #535353 work, and lighter colors are refused so text stays readable. Default: `#000000`.

### [ ] H002 — Accent color

Swaps Facebook's blue on links, buttons, switches and the selected tab for a color you like better. Nothing changes until you pick one. Pick a color in Hushfacebook settings > Appearance.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H005 — Badge and logo colors

Paints the count badges on the tabs, the Facebook logo at the top of Home and the selected tab in colors you pick. Nothing changes until you type a color. Set them in Hushfacebook settings > Appearance.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H031 — Force dark mode

Keeps Facebook in dark mode whatever its own setting says. Useful on tablets, where Facebook's settings have no Dark mode. Starts off. Turn it on in Hushfacebook settings > Appearance, then restart Facebook.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H070 — Home header text

Shows your own words or picture at the top of Home instead of the Facebook logo. Words take Facebook's own colors for light and dark mode. Type them in Hushfacebook settings > Appearance > Home header text, or pick a picture under Home header picture. Blank keeps Facebook's logo.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H082 — Material You theme

Gives Facebook the colors of your wallpaper on Android 12 and newer, so it matches your phone. Dark mode takes them everywhere, and light mode on its grays, blues and selected tab. A switch in Hushfacebook's settings turns it off without patching again. It isn't selected by default because it recolors Facebook as soon as it's patched in. Turn on Expert mode in Manager to pick it.

- Upstream default patch selection: not selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H091 — Pick the app icon

Lets you change the icon on your home screen without patching again. In Hushfacebook settings > Appearance > App icon, pick the one you chose when patching (your own picture, if you gave Icon picture one), Facebook's own, Hushfacebook's logo in color, white on black or black on white, or Facebook's "f" in white on black or black on white. The new icon shows once you leave Facebook, and you may need to add it to your home screen again from the app drawer. Until you pick one, you keep the icon you patched with. App icon in recent apps, under it, puts that icon on Facebook's card in the recent apps screen too, in place of Facebook's gray logo.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H129 — Use the phone's emoji

Draws emoji with your phone's own emoji font instead of Meta's, so emoji in posts, comments and chats match your keyboard. Reactions and stickers stay as they are. Starts off. Turn it on in Hushfacebook settings > Appearance, where you can also pick an emoji font file, then restart Facebook.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H130 — Use the system font

Draws Facebook's text in your phone's font instead of Meta's, or in a font file you pick, so Facebook matches the rest of your phone. Icons and emoji keep their own. Starts off. Turn it on in Hushfacebook settings > Appearance, then restart Facebook.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

## Fixes (8)

### [ ] H016 — Clone install under another package name

Installs a second copy of Facebook beside the first under its own package name and app name, for a phone where Facebook came preinstalled and a patched one won't install over it. Hushfacebook settings open in the copy the same way. It isn't selected by default because push notifications may not reach the copy, and you only need it for a second Facebook. Turn on Expert mode in Manager to pick it. Works as soon as you patch it in, with no switch.

- Upstream default patch selection: not selected.
- Upstream dependencies: `Hushfacebook settings`, `Install beside Meta's apps`, `Patch`.
- Patch option: **Package name** — The copy's unique app ID, like com.facebook.katana.hush. Use words joined by dots, each starting with a letter. It can't match Facebook or another Meta app. Default: `com.facebook.katana.hush`.
- Patch option: **App name** — The name shown under the copy's home screen icon. Up to 40 characters, starting with a letter or number. Default: `Facebook Clone`.

### [ ] H021 — Disable Play Store updates

Stops Google Play offering Facebook updates, which a patched app can't take anyway. It isn't selected by default because once it's installed, a build without it can't install over it. It doesn't work on a Root Mount install. Turn on Expert mode in Manager to pick it.

- Upstream default patch selection: not selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H034 — GmsCore support

For phones that run microG-RE instead of Google Play services. Facebook asks microG-RE for its push notifications, and microG-RE gets the signature of Meta's own Facebook for the Google services that check one. Install microG-RE first. It isn't selected by default because Facebook then stops asking Google Play services, so on a phone without microG-RE push notifications stop and Google shows a notice asking you to get Play services. Turn on Expert mode in Manager to pick it. Works as soon as you patch it in, with no switch.

- Upstream default patch selection: not selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H073 — Install beside Meta's apps

Lets the official Messenger, Facebook Lite, Business Suite and Workplace install next to your patched Facebook. Without it, Android refuses them because they share two permissions with Facebook. Root Mount installs don't need it. Works as soon as you patch it in, with no switch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H096 — Remove the gap above Marketplace listings

Takes out the empty band some phones show between the status bar and a Marketplace listing's close and share buttons, like Pixels on Android 17. Phones without the gap look the same as before. On by default. Turn it off in Hushfacebook settings > Marketplace.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H097 — Restore screens on re-signed builds

Lets a Messenger or Facebook Lite patched in the same Manager sign in through a patched Facebook, and opens Instagram and Threads links in a patched Instagram or Threads, a copy of Instagram under another package name included (pick it under Links and sharing if Android doesn't). Profiles, photos, posts and Marketplace listings open on a patched Facebook with or without it. Root Mount installs don't need it. Works as soon as you patch it in, with no switch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H114 — Start on x86 devices

Stops Facebook crashing or freezing at start on x86 devices, such as computer emulators and x86 Chromebooks. Most phones and tablets don't need it, and it doesn't change how they start. Works as soon as you patch it in, with no switch.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`, `Patch`.

### [ ] H116 — Stop update prompts

Stops Facebook asking you to update, since a patched app can't install Meta's updates anyway. Meta App Manager's update prompts and chat prompts aimed at older versions go too. On by default. Turn it off in Hushfacebook settings > Updates.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

## Settings (2)

### [ ] H071 — Hushfacebook in the Menu

Adds a Hushfacebook settings row to Facebook's Menu, at the end of Settings and privacy, so the settings are easy to find. A Saved row joins it while the Saved shortcut switch is on, a Watch history row while the Watch history shortcut switch is, a Likes and reactions row while the Likes and reactions shortcut switch is, a Recently watched row while Recently watched in the Menu is, and a Free stuff row, Marketplace's free listings, while the Free stuff shortcut switch under Marketplace is. On by default. Turn it off with Settings row in Menu in Hushfacebook settings > Menu, unless it's the last way into the settings still on.

- Upstream default patch selection: selected.
- Upstream dependencies: `Hushfacebook settings`.

### [ ] H072 — Hushfacebook settings

Adds Hushfacebook settings to Facebook, where you turn features on or off, pause Hushfacebook and back up your choices. To open them, long-press the Facebook logo at the top of your feed, the title at the top of another tab, or Facebook's app icon. Its App name option shows a name you pick under the icon, Icon style can make the icon Hushfacebook's logo in color or black and white, Icon picture and Icon background use your own picture (PNG or SVG) and color, and Notification icon puts Hushfacebook's H on notifications. Other patches need it, so keep it selected.

- Upstream default patch selection: selected.
- Upstream dependencies: `Patch`.
- Patch option: **App name** — A name to show under the app icon, in App info and in recent apps instead of Facebook, up to 50 characters, so this copy is easy to tell apart. Leave it empty to keep Facebook's name. It only changes the name. Clone app is what lets a copy install next to the official Facebook. Default: `None`.
- Patch option: **Icon style** — Facebook colors keeps the home screen icon as it is. Hushfacebook draws Hushfacebook's blue H logo instead, so this copy is easy to tell apart from the official app, and its white on black and black on white versions draw the H alone. White on black and Black on white draw Facebook's "f" in one color on a plain icon. Themed icons on Android 13 and up still work. Default: `facebook`.
- Patch option: **Icon background** — A color like #1E88E5 to put behind the icon's logo, or behind your picture, instead of the style's own. Leave it empty to keep the style's. Default: `None`.
- Patch option: **Icon picture** — A PNG or SVG picture of your own to use as the home screen icon instead of the style's logo. It fills the middle of the icon, and your home screen rounds its corners to the same shape as every other icon. A PNG can be any shape from 48 to 2048 pixels a side and stays sharp from 288 up. An SVG has to be shapes in plain colors: text, gradients and pictures inside it can't be drawn. If the picture can't be used, the patch log says why and the icon is patched without it. With a picture, the style only sets the color behind it and there's no themed icon. A folder works too when the picture is the only one in it or is named icon.png or icon.svg. Leave it empty to keep the logo. Default: `None`.
- Patch option: **Notification icon** — Facebook keeps Facebook's "f" on notifications and in the status bar. Hushfacebook puts Hushfacebook's H there instead. Icons that show what a notification is about, like a friend request's, stay. Default: `facebook`.
