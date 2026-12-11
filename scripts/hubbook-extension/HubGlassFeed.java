/* HubBook feed backdrop. Integrates with Hushfacebook's HomeFeedPicture painter.
 * GPL-3.0-or-later; see the repository LICENSE and upstream notices.
 */
package app.morphe.extension.facebook.navigation;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;

import androidx.annotation.Nullable;

import app.morphe.extension.facebook.settings.Settings;
import app.morphe.extension.facebook.theme.DarkMode;

/** A small cached, opaque background behind the Home feed, not a live blur. */
final class HubGlassFeed {
    private static Bitmap light;
    private static Bitmap dark;

    private HubGlassFeed() {}

    /** Leave Facebook alone until its own theme is known, or when glass bars are off. */
    @Nullable
    static synchronized Bitmap wanted() {
        try {
            if (!Settings.TRANSLUCENT_BARS.get() || !DarkMode.hasAnswered()) return null;
            boolean night = DarkMode.on();
            Bitmap saved = night ? dark : light;
            if (saved != null && !saved.isRecycled()) return saved;
            // The small cached image has no user content and needs no resource edits.
            Bitmap made = Bitmap.createBitmap(96, 192, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(made);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            int top = night ? 0xFF20384D : 0xFFEDF6FD;
            int bottom = night ? 0xFF101D2D : 0xFFD5E7F5;
            paint.setShader(new LinearGradient(0, 0, 96, 192, top, bottom, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, 96, 192, paint);
            if (night) dark = made;
            else light = made;
            return made;
        } catch (Throwable ignored) {
            // A rendering failure must not stop Facebook from drawing its own feed.
            return null;
        }
    }
}
