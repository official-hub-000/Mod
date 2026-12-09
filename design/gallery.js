(() => {
  // Conceptual coverage, not a claim about Facebook's real screen inventory.
  const groups = [
    ['Home & feed', '⌂', [
      ['Home feed','feed','A little more of what matters'],['Following feed','feed','Updates from your people'],['Favorites feed','feed','The people you love most'],['Recent posts','feed','Fresh from your circle'],['Feed filters','list','Make your feed feel like you'],['Post detail','post','A moment worth sharing'],['Post comments','comments','Keep the conversation going'],['Reactions','people','A little love goes a long way'],['Shared post','post','Something worth passing along'],['Saved feed','list','Keep the good stuff close']]],
    ['Stories & moments', '◉', [
      ['Stories tray','stories','Little moments, lately'],['Story viewer','story','Today, in a moment'],['Create a story','editor','Make a little moment'],['Story camera','camera','Capture what is happening'],['Story audience','settings','Choose who can see'],['Story replies','comments','A conversation starts here'],['Story viewers','people','People who stopped by'],['Story archive','grid','Moments to look back on'],['Story highlights','grid','Keep your favorite moments'],['Story settings','settings','Make stories your own']]],
    ['Friends & profiles', '♧', [
      ['Friends overview','people','Good things are better together'],['Friend requests','people','New connections await'],['People you may know','people','Find your kind of people'],['All friends','people','Your people, all in one place'],['Your profile','profile','Your little corner of the world'],['Friend profile','profile','A little about Nora'],['Profile photos','grid','The faces behind the moments'],['Profile details','list','A few things about you'],['Edit profile','form','Make it feel like you'],['Friend lists','list','The circles that matter']]],
    ['Video & reels', '▷', [
      ['Watch home','video','Find something worth staying for'],['Video player','player','A quieter kind of morning'],['Video comments','comments','The conversation continues'],['Reels feed','reel','A little escape, on repeat'],['Create a reel','camera','Make something worth sharing'],['Reel editor','editor','Make it yours'],['Following videos','video','From the creators you follow'],['Saved videos','grid','Watch them whenever'],['Live videos','video','Happening right now'],['Video settings','settings','Your viewing experience']]],
    ['Groups & communities', '◎', [
      ['Groups home','list','Find your people'],['Your groups','list','Your communities'],['Discover groups','list','There is a place for everyone'],['Group feed','feed','A space to share together'],['Group details','profile','All about this community'],['Group members','people','Meet the community'],['Create a group','form','Bring people together'],['Group discussion','comments','Join the conversation'],['Group events','list','Something to look forward to'],['Group settings','settings','Your community, your way']]],
    ['Marketplace', '◇', [
      ['Marketplace home','market','Good finds, close to home'],['Browse categories','categories','A little something for everyone'],['Item details','product','A find worth keeping'],['Marketplace search','market','Find just the right thing'],['Saved items','market','Your favorite finds'],['Seller profile','profile','Get to know the seller'],['Create listing','form','Give something a new home'],['Your listings','list','Everything you are selling'],['Buying activity','list','Keep track of your finds'],['Marketplace settings','settings','Make shopping feel right']]],
    ['Messages & calls', '◌', [
      ['Messages inbox','messages','Stay close, wherever you are'],['Conversation','chat','The conversation continues'],['New message','people','Who is on your mind?'],['Message requests','messages','A hello from someone new'],['Shared media','grid','Moments you shared'],['Chat details','settings','Make this space your own'],['Voice call','call','A little closer, from afar'],['Video call','call','See a familiar face'],['Call history','list','Your recent connections'],['Message settings','settings','A conversation on your terms']]],
    ['Notifications & activity', '♢', [
      ['Notifications','notifications','The little things you missed'],['Mentions','notifications','Someone is talking about you'],['Activity log','list','Your activity, at a glance'],['Notification settings','settings','Only what matters to you'],['Push preferences','settings','Stay in the know'],['Email preferences','settings','Your inbox, your choice'],['Recent activity','list','Catch up on the latest'],['Security alerts','notifications','Keeping your account safe'],['Birthdays','people','Celebrate your favorite people'],['Reminders','list','A little nudge for later']]],
    ['Search & discovery', '⌕', [
      ['Search home','search','What are you looking for?'],['Search results','list','Here is what we found'],['People search','people','Find a familiar face'],['Post search','feed','Conversations worth finding'],['Photo search','grid','See what is out there'],['Video search','video','Find your next watch'],['Group search','list','Find your people'],['Places search','list','Explore somewhere new'],['Recent searches','list','Pick up where you left off'],['Trending topics','categories','See what is happening']]],
    ['Create & share', '＋', [
      ['Create a post','editor','Share what is on your mind'],['Add photos','grid','Choose a little moment'],['Audience selector','settings','Share with the right people'],['Tag friends','people','Better together'],['Add location','search','Where are you?'],['Feeling or activity','categories','How are you feeling?'],['Post background','editor','Add a little color'],['Share a post','share','Pass a little joy along'],['Schedule a post','form','Save a moment for later'],['Drafts','list','Ideas waiting for their moment']]],
    ['Menu & settings', '☷', [
      ['Your menu','menu','Everything you need, right here'],['Settings home','settings','Make it feel like yours'],['Account center','settings','Your accounts, together'],['Privacy settings','settings','Your privacy matters'],['Security settings','settings','A safer space for you'],['Appearance','appearance','Find your favorite look'],['Language & region','settings','Feel right at home'],['Accessibility','settings','Designed for everyone'],['Help & support','list','We are here to help'],['About HubBook','list','A little more about this space']]],
    ['Events, pages & memories', '✧', [
      ['Events home','events','Something to look forward to'],['Event details','event','Make a little time for joy'],['Create event','form','Bring everyone together'],['Your events','list','Good times, coming up'],['Pages home','list','Follow what inspires you'],['Page profile','profile','A space for the things you love'],['Followed pages','list','The things you follow'],['Memories home','feed','A moment from the past'],['Memory detail','post','A moment worth keeping'],['Saved collections','grid','A little collection of good things']]]
  ];
  const themes = {
    air:['Air glass','Cool whites, sky-blue accents and soft translucent surfaces.'],
    midnight:['Midnight glass','Deep navy, luminous blue and a softer take on dark mode.'],
    pearl:['Warm pearl','Creamy surfaces, warm neutrals and a gentle golden glow.'],
    mint:['Mint glass','Fresh sea-glass greens and airy, calming surfaces.'],
    lavender:['Lavender haze','Soft lilac, misty whites and delicate violet accents.']
  };
  const pages = groups.flatMap(([group, icon, items]) => items.map(([name,type,subtitle],i)=>({id:group.toLowerCase().replace(/[^a-z]+/g,'-')+'-'+(i+1),group,icon,name,type,subtitle})));
  const $ = s => document.querySelector(s);
  const grid = $('#grid'), search = $('#search'), theme = $('#theme');
  let category = 'All screens', savedOnly = false, active = null;
  let saved = [];
  try { const value = JSON.parse(localStorage.getItem('hubbook-concept-favorites') || '[]'); if (Array.isArray(value)) saved = value; } catch (_) {}
  function store(){try{localStorage.setItem('hubbook-concept-favorites',JSON.stringify(saved))}catch(_){}}
  const key = page => page.id + '::' + theme.value;
  const isSaved = page => saved.includes(key(page));
  const esc = s => String(s).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const avatars = ['N','J','M','S','E'];
  const avatar = (letter='N',i=0) => `<span class="av a${i%5}">${letter}</span>`;
  const people = (labels=['Nora Ellis','Jordan Lee','Maya Chen','Sam Brooks']) => labels.map((name,i)=>`<div class="row">${avatar(name[0],i)}<span><b>${name}</b><small>${['A little moment, lately','12 mutual connections','Recently active','Here with you'][i%4]}</small></span><i>›</i></div>`).join('');
  const list = labels => labels.map((label,i)=>`<div class="row"><span class="mini-icon">${['✧','◌','♡','▦','◷'][i%5]}</span><span><b>${label}</b><small>${['A little more for you','Take a closer look','Made to feel like yours'][i%3]}</small></span><i>›</i></div>`).join('');
  const settingLabels = {
    'Privacy settings':['Your audience','Profile visibility','Blocked accounts','Privacy checkup'], 'Security settings':['Password and security','Login alerts','Two-factor authentication','Where you are logged in'], 'Notification settings':['Push notifications','Email notifications','In-app alerts','Your preferences'], 'Appearance':['System appearance','Light mode','Dark mode','Reduced motion'], 'Accessibility':['Text size','Color and contrast','Reduce motion','Screen reader'], 'Audience selector':['Public','Friends','Friends except…','Only me'], 'Story audience':['Friends','Close friends','Custom audience','Hide story from']
  };
  function body(p){
    const t = p.type;
    if(t==='feed') return `${post()}<div class="section-line"><b>Stories</b><span>See all ↗</span></div><div class="story-line">${avatars.map((a,i)=>`<span>${avatar(a,i)}<small>${['Your story','Nora','Jordan','Maya','Sam'][i]}</small></span>`).join('')}</div>`;
    if(t==='post') return post(true);
    if(t==='comments') return `<div class="soft-card"><div class="section-line"><b>Conversation</b><span>Most relevant ⌄</span></div>${people(['Nora Ellis','Jordan Lee','Maya Chen'])}<div class="input-line">Write a thoughtful reply... <b>↗</b></div></div>`;
    if(t==='people') return `<div class="pill-row"><b>All</b><span>Suggested</span><span>Recent</span></div><div class="soft-card">${people()}</div><span class="ghost">See more people</span>`;
    if(t==='stories') return `<div class="section-line"><b>New stories</b><span>See all ↗</span></div><div class="story-grid">${['Your story','Nora','Jordan','Maya'].map((n,i)=>`<div class="story-tile st${i}">${avatar(n[0],i)}<b>${n}</b></div>`).join('')}</div><div class="soft-card">${list(['Recently viewed','Your story archive'])}</div>`;
    if(t==='story'||t==='reel') return `<div class="immersive"><div>${avatar('N',0)} <b>Nora Ellis</b> <span>2h · · ·</span></div><p>Find the light<br>in little things. ✧</p><footer>♡ &nbsp; Send a little love &nbsp; ↗</footer></div>`;
    if(t==='camera') return `<div class="camera-surface"><span>✦</span><p>Your next little moment<br>starts here.</p><div class="capture"></div><small>STORY &nbsp; &nbsp; REEL &nbsp; &nbsp; PHOTO</small></div>`;
    if(t==='editor') return `<div class="soft-card editor"><div class="row">${avatar('A',1)}<span><b>Alex Morgan</b><small>Friends ⌄</small></span></div><p>What's on your mind?</p><div class="editor-box">A little space for your thoughts... <span>✧</span></div>${list(['Add a photo','Tag a friend','Feeling or activity'])}</div>`;
    if(t==='grid') return `<div class="pill-row"><b>All</b><span>Recent</span><span>Collections</span></div><div class="image-grid">${Array.from({length:6},(_,i)=>`<div class="image-tile tile${i}">${i===0?'✧':''}</div>`).join('')}</div><div class="soft-card compact"><b>A little collection of good things</b><small>Made for looking back</small></div>`;
    if(t==='profile') return `<div class="profile-cover"></div><div class="profile-summary">${avatar('N',0)}<h4>Nora Ellis</h4><p>Finding joy in the little things ✧</p><div><span class="mock-button">＋ Follow</span><span class="mock-button">Message</span></div></div><div class="soft-card">${list(['About','Friends and connections','Photos and moments'])}</div>`;
    if(t==='form') return `<div class="soft-card form-card"><b>The little details</b><small>Let's make this feel just right.</small>${['Name','Description','Add a detail'].map(x=>`<label>${x}<span>Tap to add ${x.toLowerCase()}</span></label>`).join('')}<span class="mock-button">Continue →</span></div>`;
    if(t==='video'||t==='player') return `<div class="video-tile"><div class="play-icon">▶</div></div><div class="video-info"><span>THE SLOW EDIT</span><b>A quieter kind of morning</b><small>1.2k views · 4 min</small></div><div class="soft-card">${list(['More to discover','Saved for later'])}</div>`;
    if(t==='settings'||t==='appearance') return `<div class="soft-card settings-card">${(settingLabels[p.name]||[p.name,'Your preferences','Who can see this','More options']).map((x,i)=>`<div class="row"><span class="mini-icon">${['✧','◌','♡','⚙'][i]}</span><span><b>${x}</b><small>${i===0?'Personalize your experience':'Manage your preferences'}</small></span>${i===1?'<em class="switch on"></em>':'<i>›</i>'}</div>`).join('')}</div><div class="tip"><b>A little more control.</b><br>Everything here is yours to choose.</div>`;
    if(t==='market') return `<div class="fake-search">⌕ &nbsp; Search Marketplace</div><div class="pill-row"><b>For you</b><span>Nearby</span><span>Saved</span></div><div class="market-grid">${['A quiet morning','Ceramic vase','Vintage chair','Coffee table'].map((n,i)=>`<div><div class="market-img tile${i}"></div><b>$${[24,18,45,36][i]}</b><small>${n}</small></div>`).join('')}</div>`;
    if(t==='product') return `<div class="product-image"></div><div class="product-info"><span>JUST FOR YOU</span><h4>Handmade ceramic vase</h4><b>$24</b><p>A little something for a cozy corner.</p><span class="mock-button">Message seller</span></div>`;
    if(t==='categories'||t==='menu') return `<div class="menu-tiles">${(t==='menu'?['Friends','Saved','Groups','Memories','Events','Settings']:['For you','Nearby','Inspiration','Recently added','Favorites','Explore']).map((x,i)=>`<div><span>${['♡','✧','◌','◷','♢','⚙'][i]}</span><b>${x}</b><small>Explore more</small></div>`).join('')}</div>`;
    if(t==='messages') return `<div class="fake-search">⌕ &nbsp; Search conversations</div><div class="story-line message-stories">${avatars.map((a,i)=>`<span>${avatar(a,i)}<small>${['You','Nora','Jordan','Maya','Sam'][i]}</small></span>`).join('')}</div><div class="soft-card">${people(['Nora Ellis','Jordan Lee','Maya Chen','Sam Brooks'])}</div>`;
    if(t==='chat') return `<div class="chat-day">TODAY, 9:41 AM</div><div class="bubble other">Hey! How have you been? ✨</div><div class="bubble self">Really good, thank you! How about you?</div><div class="bubble other">Taking it slow and enjoying the little things ☀</div><div class="chat-spacer"></div><div class="input-line">＋ &nbsp; Write a message... <b>↗</b></div>`;
    if(t==='call') return `<div class="call-card">${avatar('N',0)}<h4>Nora Ellis</h4><p>Connected · 02:18</p><div>◉ &nbsp;&nbsp; ♬ &nbsp;&nbsp; ◇</div><span class="call-end">✕</span></div>`;
    if(t==='notifications') return `<div class="section-line"><b>Recent</b><span>All caught up</span></div><div class="soft-card">${people(['Nora Ellis','Maya Chen','Sam Brooks'])}</div><div class="tip">✧ &nbsp; You are all caught up.</div>`;
    if(t==='search') return `<div class="fake-search active-search">⌕ &nbsp; Search HubBook <span>×</span></div><div class="section-line"><b>Recent searches</b><span>Clear all</span></div><div class="soft-card">${list(['Nora Ellis','Coastal mornings','Weekend inspiration','Your favorite places'])}</div>`;
    if(t==='share') return `<div class="soft-card"><div class="section-line"><b>Share this moment</b><span>✧</span></div>${list(['Share to your feed','Send in a message','Share to your story','Copy link'])}</div>`;
    if(t==='events'||t==='event') return `<div class="event-hero"><span>✳</span><small>COMING UP</small><b>A little gathering<br>by the sea</b><p>Saturday · 10:00 AM</p></div><div class="soft-card">${list(['Event details','Friends going','More things to do'])}</div>`;
    return `<div class="soft-card">${list([p.name,'For you','Your recent activity','Discover more','Your preferences'])}</div><div class="tip"><b>Made for your moments.</b><br>A little more of what matters to you.</div>`;
  }
  function post(detail=false){return `<div class="post-card"><div class="row post-author">${avatar('N',0)}<span><b>Nora Ellis</b><small>2 hours ago · ◉</small></span><i>•••</i></div><p>A little light for the weekend. ✧</p><div class="feed-photo"></div><div class="reactions">♥ &nbsp;128 people loved this <span>12 comments</span></div><div class="post-buttons">♡ Like &nbsp;&nbsp;&nbsp; ◌ Comment &nbsp;&nbsp;&nbsp; ↗ Share</div>${detail?'<div class="input-line">Write a comment... <b>↗</b></div>':''}</div>`}
  const icon = name => {
    const paths = {
      home:'<path d="M3 10.5 12 3l9 7.5h-2v9H5v-9Z"/><path d="M10 19v-6h4v6"/>',
      friends:'<circle cx="8" cy="8" r="3"/><circle cx="16.5" cy="8.5" r="2.5"/><path d="M2.5 19v-1c0-2.5 2.5-4 5.5-4s5.5 1.5 5.5 4v1ZM14.5 14.5c3.8-.6 7 1 7 3.5v1h-5"/>',
      video:'<rect x="3" y="4" width="18" height="16" rx="2.5"/><path d="M3 9h18M7 4l3 5m4-5 3 5m-7 2 5 3-5 3z"/>',
      bell:'<path d="M5 17c1.2-1 1.8-2.7 1.8-5.2a5.2 5.2 0 0 1 10.4 0c0 2.5.6 4.2 1.8 5.2.4.5.2 1-.5 1h-13c-.7 0-.9-.5-.5-1ZM10 20a2.2 2.2 0 0 0 4 0"/>',
      menu:'<rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>'
    };
    return `<svg class="nav-svg" viewBox="0 0 24 24" aria-hidden="true">${paths[name]}</svg>`;
  };
  function phone(p){
    const active = ({'Home & feed':'home','Friends & profiles':'friends','Video & reels':'video','Notifications & activity':'bell','Menu & settings':'menu'})[p.group];
    const nav = ['home','friends','video','bell','menu'].map(name => `<span class="${name===active?'selected ':''}${name}">${icon(name)}</span>`).join('');
    return `<div class="phone-mock theme-${esc(theme.value)}"><div class="mock-glass-header"><div class="phone-status"><b>9:41</b><span>▂▄▆ ◉ ▰</span></div><div class="phone-top"><span class="back">${p.name==='Home feed'?'': '‹'}</span><span class="phone-brand">${p.name==='Home feed'?'HubBook':esc(p.group)}</span><span class="phone-actions">⌕ &nbsp; ▢</span></div></div><div class="phone-content"><div class="phone-title"><h3>${esc(p.name)}</h3><p>${esc(p.subtitle)}</p></div>${body(p)}</div><div class="phone-nav">${nav}</div><div class="phone-gesture"></div></div>`
  }
  function renderCategories(){
    const all = [['All screens','✳',pages.length],...groups.map(([name,icon,items])=>[name,icon,items.length])];
    $('#category-list').innerHTML=all.map(([name,icon,count])=>`<button data-category="${esc(name)}" class="${category===name?'active':''}"><span>${icon}</span><b>${esc(name)}</b><small>${count}</small></button>`).join('');
    $('#category-select').innerHTML=all.map(([name,,count])=>`<option value="${esc(name)}" ${category===name?'selected':''}>${esc(name)} (${count})</option>`).join('');
    $('#collection-count').textContent=groups.length;
  }
  function render(){
    const q=search.value.trim().toLowerCase();
    const visible=pages.filter(p=>(category==='All screens'||p.group===category)&&(!q||(p.name+' '+p.group+' '+p.subtitle).toLowerCase().includes(q))&&(!savedOnly||isSaved(p)));
    $('#heading').textContent=savedOnly?'Your saved concepts':category;
    $('#result-count').textContent=`${visible.length} ${visible.length===1?'screen':'screens'} · ${pages.length} concepts in the collection`;
    $('#look-title').textContent=themes[theme.value][0]; $('#look-description').textContent=themes[theme.value][1];
    $('.look-badge').textContent='CONCEPT 0'+(Object.keys(themes).indexOf(theme.value)+1);
    $('#saved-count').textContent=saved.length;
    $('#selection-panel').hidden=!savedOnly;
    $('#selection-text').value=saved.map(s=>{const [id,look]=s.split('::');const page=pages.find(p=>p.id===id);return page && themes[look] ? `${page.group} / ${page.name} — ${themes[look][0]}` : null}).filter(Boolean).join('\n') || 'No saved combinations yet.';
    $('#favorites-filter').setAttribute('aria-pressed',String(savedOnly));
    grid.innerHTML=visible.map((p,i)=>`<article class="concept-card"><button class="concept-open" data-open="${esc(p.id)}" aria-label="Open ${esc(p.name)} mockup">${phone(p)}</button><div class="card-caption"><div><span>${esc(p.group)} <i>·</i> ${String(pages.indexOf(p)+1).padStart(3,'0')}</span><h3>${esc(p.name)}</h3></div><button class="save-button ${isSaved(p)?'saved':''}" data-save="${esc(p.id)}" aria-label="${isSaved(p)?'Unsave':'Save'} ${esc(p.name)} in ${esc(themes[theme.value][0])}" aria-pressed="${isSaved(p)}">${isSaved(p)?'♥':'♡'}</button></div></article>`).join('');
    $('#empty').hidden=visible.length>0;
    renderCategories();
  }
  function toggle(p){const k=key(p);saved=isSaved(p)?saved.filter(s=>s!==k):[...saved,k];store();render();if(active)renderDialog()}
  function renderDialog(){if(!active)return;$('#dialog-title').textContent=active.name;$('#dialog-name').textContent=active.name;$('#dialog-collection').textContent=active.group;$('#dialog-phone').innerHTML=phone(active);$('#dialog-theme').value=theme.value;$('#dialog-save').textContent=isSaved(active)?'♥  Saved to your choices':'♡  Save this look';$('#dialog-save').setAttribute('aria-pressed',String(isSaved(active)))}
  $('#category-list').addEventListener('click',e=>{const b=e.target.closest('[data-category]');if(b){category=b.dataset.category;render()}});
  $('#category-select').addEventListener('change',e=>{category=e.target.value;render()});
  search.addEventListener('input',render);theme.addEventListener('change',render);
  $('#favorites-filter').addEventListener('click',()=>{savedOnly=!savedOnly;render()});
  $('#copy-selections').addEventListener('click',async()=>{const text=$('#selection-text');try{await navigator.clipboard.writeText(text.value);$('#copy-status').textContent='Copied. Paste the list into the chat.'}catch(_){text.focus();text.select();$('#copy-status').textContent='Select and copy the list above.'}});
  grid.addEventListener('click',e=>{const b=e.target.closest('[data-open],[data-save]');if(!b)return;const p=pages.find(x=>x.id===(b.dataset.open||b.dataset.save));if(b.dataset.save)toggle(p);else{active=p;renderDialog();$('#preview-dialog').showModal()}});
  $('#dialog-close').addEventListener('click',()=>{$('#preview-dialog').close();active=null});
  $('#preview-dialog').addEventListener('close',()=>{active=null});
  $('#preview-dialog').addEventListener('click',e=>{if(e.target===$('#preview-dialog'))$('#preview-dialog').close()});
  $('#dialog-theme').addEventListener('change',e=>{theme.value=e.target.value;render();renderDialog()});
  $('#dialog-save').addEventListener('click',()=>{if(active)toggle(active)});
  render();
})();
