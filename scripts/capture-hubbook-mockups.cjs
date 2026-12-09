// Render the existing concept library into shareable section sheets using system Chrome.
// PLAYWRIGHT_CORE must point to an installed, pinned playwright-core package.
const { chromium } = require(process.env.PLAYWRIGHT_CORE || 'playwright-core');
const path = require('node:path');
const fs = require('node:fs');
const { pathToFileURL } = require('node:url');

(async () => {
  const browser = await chromium.launch({ executablePath: process.env.CHROME_PATH || '/usr/bin/google-chrome', args: ['--no-sandbox'], headless: true });
  try {
    const page = await browser.newPage({ viewport: { width: 1480, height: 1200 }, deviceScaleFactor: 1.5 });
    await page.goto(pathToFileURL(path.resolve('design/gallery.html')).href, { waitUntil: 'load' });
    const names = ['01-home-feed','02-stories','03-friends-profiles','04-video-reels','05-groups','06-marketplace','07-messages-calls','08-notifications','09-search','10-create-share','11-settings','12-events-pages-memories'];
    if (await page.locator('.concept-card').count() !== 120) throw new Error('Expected 120 screen concepts');
    if (await page.locator('.category-list button').count() !== 13) throw new Error('Expected 12 collections');
    fs.mkdirSync('design/mockups', {recursive:true});
    await page.addStyleTag({content: '.topbar,.sidebar,.toolbar,.mobile-categories,.look-info,.selection-panel,footer,.mobile-intro{display:none!important}.layout{display:block;max-width:none}.content{padding:30px}body{background:#f7f9fc}.grid{grid-template-columns:repeat(5,1fr);gap:28px 18px}.concept-open{padding:22px 8px}.phone-mock{zoom:1.15}.card-caption h3{font-size:15px}.card-caption span{font-size:11px}.save-button{display:none}.capture-heading{display:block;font-size:27px;letter-spacing:-.04em;margin:4px 0 8px}.capture-sub{font-size:13px;color:#839aab;margin:0 0 22px}'});
    await page.locator('.content').evaluate(el => el.insertAdjacentHTML('afterbegin','<h1 class="capture-heading"></h1><p class="capture-sub">HubBook design concepts · Air glass style · 10 screens</p>'));
    for (let i=0; i<names.length; i++) {
      // Buttons are intentionally hidden for the presentation sheet.
      await page.locator('.category-list button').nth(i+1).evaluate(el => el.click());
      const heading = await page.locator('#heading').textContent();
      if (await page.locator('.concept-card').count() !== 10) throw new Error(`Unexpected screen count for ${heading}`);
      await page.locator('.capture-heading').evaluate((el,text) => { el.textContent=text; },heading);
      await page.locator('.content').screenshot({path:`design/mockups/${names[i]}.png`, animations:'disabled'});
      console.log(`${heading}: 10 screens`);
    }
    // A separate, full-size home screen follows the user's chosen reference.
    const home = await browser.newPage({viewport:{width:420,height:910}, deviceScaleFactor:2});
    await home.goto(pathToFileURL(path.resolve('design/glass-home.html')).href, {waitUntil:'load'});
    if (await home.locator('.glass-nav button').count() !== 5) throw new Error('Expected five navigation icons');
    await home.locator('#like').click();
    if (await home.locator('#likes').textContent() !== '31') throw new Error('Like preview did not respond');
    await home.locator('#like').click();
    await home.screenshot({path:'design/mockups/glass-home.png', animations:'disabled'});
    await home.close();
  } finally { await browser.close(); }
})().catch(err => { console.error(err); process.exitCode=1; });
