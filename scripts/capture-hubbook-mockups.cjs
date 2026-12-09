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

    // Also export every conceptual screen as its own high-resolution image.
    const individual = await browser.newPage({viewport:{width:1050,height:1200},deviceScaleFactor:2});
    await individual.goto(pathToFileURL(path.resolve('design/gallery.html')).href, {waitUntil:'load'});
    await individual.addStyleTag({content:'dialog{max-width:1000px;width:1000px;max-height:none} .dialog-body .phone-mock{width:184px!important;height:373px!important;zoom:2.1!important} .dialog-body{align-items:flex-start}'});
    const cards=individual.locator('.concept-card');
    if (await cards.count() !== 120) throw new Error('Individual export requires 120 screen concepts');
    fs.mkdirSync('design/pages', {recursive:true});
    const index=['# HubBook glass screen mockups','','120 illustrative screen concepts in the Air glass style. These are not screenshots of the real Facebook app, an exhaustive inventory, or an APK. Several screens share common templates.',''];
    let currentGroup='';
    for (let i=0; i<120; i++) {
      const card=cards.nth(i);
      const title=await card.locator('.card-caption h3').textContent();
      const meta=await card.locator('.card-caption div > span').textContent();
      const group=meta.split('·')[0].trim();
      if (group!==currentGroup) { currentGroup=group; index.push(`## ${group}`, ''); }
      const slug=title.toLowerCase().replace(/[^a-z0-9]+/g,'-').replace(/^-|-$/g,'');
      const filename=`${String(i+1).padStart(3,'0')}-${slug}.jpg`;
      await card.locator('[data-open]').evaluate(el => el.click());
      const mock=individual.locator('#dialog-phone .phone-mock');
      if (await mock.count() !== 1) throw new Error(`Missing preview: ${title}`);
      await mock.screenshot({path:`design/pages/${filename}`,type:'jpeg',quality:90,animations:'disabled'});
      index.push(`- ${String(i+1).padStart(3,'0')}. [${title}](${filename})`);
      await individual.locator('#dialog-close').click();
    }
    index.push('', 'The interactive library in `../gallery.html` lets you browse styles and save choices.', '');
    // The chosen reference-based home is more detailed than its thumbnail.
    await home.screenshot({path:'design/pages/001-home-feed.jpg', type:'jpeg', quality:90, animations:'disabled'});
    fs.writeFileSync('design/pages/README.md',index.join('\n'));
    console.log('Exported 120 individual mockups.');
    await individual.close();
    await home.close();
  } finally { await browser.close(); }
})().catch(err => { console.error(err); process.exitCode=1; });
