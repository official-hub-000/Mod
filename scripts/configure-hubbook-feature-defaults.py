#!/usr/bin/env python3
"""Enable reviewed Hush switches matching selected HubBook checklist items.

Changes only defaults in the pinned source, leaving saved preferences intact.
Hush hooks, OS version, Facebook/server behavior, and device tests determine
whether these actually work. Privacy behavior must never be treated as proven.
"""
import argparse
import hashlib
import json
from pathlib import Path
import re

SETTINGS = 'extensions/facebook/src/main/java/app/morphe/extension/facebook/settings/Settings.java'
STORIES = 'extensions/facebook/src/main/java/app/morphe/extension/facebook/settings/StoriesSetting.java'
NOTIFICATIONS = 'extensions/facebook/src/main/java/app/morphe/extension/facebook/notifications/NotificationKinds.java'
# Exact pinned upstream file, not proof of Facebook's server-side classification.
NOTIFICATIONS_SHA256 = '5d6c3e1919bd0870c1f35c060f70c9a234e30e1b8592bbec23e3e238366ad6e3'
QUALITY_OLD = 'new EnumSetting<>("hushfacebook_playback_quality", PlaybackQuality.AUTO);'
QUALITY_NEW = 'new EnumSetting<>("hushfacebook_playback_quality", PlaybackQuality.HIGHEST);'
# Checklist mapping records approximate coverage, not proof of complete items.
# In particular Tap to play covers more media than just videos and reels; PiP
# is Android 12+ and only the Hush-supported video surfaces.
KEYS = {
    'hushfacebook_hide_feed_reels': [15],
    'hushfacebook_block_return_refresh': [18, 19],
    'hushfacebook_return_refresh_no_limit': [18, 19],
    'hushfacebook_hide_create_story': [17],
    'hushfacebook_view_stories_anonymously': [48],
    'hushfacebook_allow_screenshots': [43],
    'hushfacebook_block_screenshot_detection': [44],
    'hushfacebook_hide_chat_typing': [45],
    'hushfacebook_hide_read_receipts': [47],
    'hushfacebook_tap_to_play': [23, 24],
    'hushfacebook_picture_in_picture': [28],
    'hushfacebook_keep_playing_in_background': [27],
    'hushfacebook_block_trending_video_notifications': [53],
    'hushfacebook_block_memory_notifications': [52],
    'hushfacebook_block_birthday_notifications': [51],
    'hushfacebook_hide_app_icon_count': [55],
    'hushfacebook_hide_reels_tab': [21, 22],
    'hushfacebook_default_playback_quality': [25],
    'hushfacebook_post_download_button': [31],
    'hushfacebook_download_videos': [31],
    'hushfacebook_post_menu_photo_save': [32],
    'hushfacebook_original_audio': [38],
    'hushfacebook_upload_stories_in_hd': [41],
}
NOTIFICATION_MAP = {
    'TOP_TRENDING_VIDEO': 'TRENDING_VIDEOS', 'PERSONALIZED_REELS': 'TRENDING_VIDEOS',
    'ONTHISDAY': 'MEMORIES', 'BIRTHDAY_REMINDER': 'BIRTHDAYS',
}


def transform(settings: str, stories: str, notifications: str):
    if 'import static java.lang.Boolean.TRUE;' not in settings:
        raise ValueError('Boolean TRUE import missing')
    # Check the whole source, not just a subset of map entries: added categories
    # or changed control flow must receive a fresh security review.
    if hashlib.sha256(notifications.encode('utf-8')).hexdigest() != NOTIFICATIONS_SHA256:
        raise ValueError('notification filter differs from reviewed pinned source')
    # Check upstream's selective push filtering remains structurally intact.
    entries = dict(re.findall(r'kinds\.put\("([A-Z0-9_]+)", Group\.([A-Z_]+)\);', notifications))
    if any(entries.get(kind) != group for kind, group in NOTIFICATION_MAP.items()):
        raise ValueError('notification kind mapping changed')
    if any(any(word in kind for word in ('MESSAGE', 'LOGIN', 'SECURITY', 'PASSWORD')) for kind in entries):
        raise ValueError('notification filter contains a protected kind')
    if ('if (kind == null) return false;' not in notifications or
            'boolean block = group != null && Utils.settingsReady()' not in notifications or
            'return false;\n        }\n    }' not in notifications):
        raise ValueError('notification filter no longer has expected fail-open guards')
    updated = settings
    for key in KEYS:
        old = f'new BooleanSetting("{key}", FALSE'
        new = f'new BooleanSetting("{key}", TRUE'
        if settings.count(old) != 1 or settings.count(new):
            raise ValueError(f'{key}: unexpected default or duplicate')
        updated = updated.replace(old, new, 1)
    if settings.count(QUALITY_OLD) != 1 or settings.count(QUALITY_NEW):
        raise ValueError('playback quality default changed')
    updated = updated.replace(QUALITY_OLD, QUALITY_NEW, 1)
    old_stories = 'super(key, false, false);'
    new_stories = 'super(key, true, false);'
    if stories.count(old_stories) != 1 or stories.count(new_stories):
        raise ValueError('StoriesSetting constructor changed')
    return updated, stories.replace(old_stories, new_stories, 1)


def apply(root: Path, report: Path):
    paths = [root / SETTINGS, root / STORIES]
    before = [p.read_text(encoding='utf-8') for p in paths]
    notifications = (root / NOTIFICATIONS).read_text(encoding='utf-8')
    after = transform(*before, notifications)
    changes = [{'file': str(p.relative_to(root)), 'beforeSha256': hashlib.sha256(old.encode()).hexdigest(),
                'afterSha256': hashlib.sha256(new.encode()).hexdigest()} for p, old, new in zip(paths, before, after)]
    for path, text in zip(paths, after):
        path.write_text(text, encoding='utf-8')
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(json.dumps({'changedDefaults': KEYS, 'storiesTrayAndBetweenPosts': [16],
        'allowedNotificationsChecked': list(NOTIFICATION_MAP), 'notificationSourceSha256': NOTIFICATIONS_SHA256,
        'playbackQualityDefault': 'highest available per video', 'changes': changes,
        'savedPreferencesOverridden': False, 'runtimeValidated': False,
        'warning': 'Approximate partial feature coverage. No device, privacy, login, security or message delivery validation.'}, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source', type=Path)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    apply(args.source, args.report)
