import importlib.util
import json
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('glass', Path(__file__).with_name('prepare-glass-hub-settings.py'))
glass = importlib.util.module_from_spec(spec)
spec.loader.exec_module(glass)

COLORS = '''class ScreenColors {
    static final int CARD_RADIUS_DP = 14;
    private ScreenColors(TonePalette palette, boolean light) {
    }
    void palette() {
        if (!materialYou()) return light ? fixedLight() : null;
        return new ScreenColors(MaterialYouTheme.phonePalette(context), light);
    }
    void paintSurface() {
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(card);
        surface.setStroke(dp(row, 1), preference.isSelectable() ? interactionOutline(outline)
    }
}
'''
DIALOG = '''class SettingsDialog {
    void render() {
        root.setBackgroundColor(background());
        surface.setCornerRadius(dp(10));
    }
}
'''


def luminance(color):
    channels = [int(color[i:i+2], 16)/255 for i in (0, 2, 4)]
    return sum(w * (v/12.92 if v <= .04045 else ((v+.055)/1.055)**2.4)
               for w, v in zip((.2126, .7152, .0722), channels))


def contrast(a, b):
    low, high = sorted((luminance(a), luminance(b)))
    return (high + .05) / (low + .05)


class GlassTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        for name, content in ((glass.COLORS, COLORS), (glass.DIALOG, DIALOG)):
            path = self.root / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(content)
        self.report = self.root / 'report.json'

    def test_adapts_only_settings_sources(self):
        glass.adapt(self.root, self.report)
        colors = (self.root / glass.COLORS).read_text()
        dialog = (self.root / glass.DIALOG).read_text()
        self.assertIn('return new ScreenColors(light);', colors)
        self.assertIn('CARD_RADIUS_DP = 20', colors)
        self.assertIn('GradientDrawable.Orientation.TOP_BOTTOM', colors)
        self.assertIn('palette.light ? new int[]', dialog)
        self.assertFalse(json.loads(self.report.read_text())['runtimeVerified'])
        with self.assertRaises(ValueError):
            glass.adapt(self.root, self.report)

    def test_unknown_source_never_partially_edits(self):
        path = self.root / glass.DIALOG
        path.write_text(DIALOG.replace('dp(10)', 'dp(11)'))
        with self.assertRaises(ValueError):
            glass.adapt(self.root, self.report)
        self.assertEqual((self.root / glass.COLORS).read_text(), COLORS)
        self.assertFalse(self.report.exists())

    def test_text_contrast_over_palette_and_card_gradient(self):
        for palette, endpoints in ((glass.LIGHT, ('DDEAF4', 'EEF5FA', 'CDDFED')),
                                   (glass.DARK, ('20344A', '1D344A', '101D2F'))):
            for role in ('title', 'summary', 'hint', 'heading', 'error'):
                for surface in ('background', 'dialog', 'card'):
                    self.assertGreaterEqual(contrast(palette[role], palette[surface]), 4.5, (role, surface))
                for endpoint in endpoints:
                    self.assertGreaterEqual(contrast(palette[role], endpoint), 4.5, (role, endpoint))
            self.assertGreaterEqual(contrast(palette['onAccent'], palette['accent']), 4.5)


if __name__ == '__main__':
    unittest.main()
