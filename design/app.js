(() => {
  const phone = document.querySelector('.phone');
  const screenScroll = document.querySelector('#screen-scroll');
  const nav = [...document.querySelectorAll('.nav-item')];
  const screens = [...document.querySelectorAll('.screen')];
  const toast = document.querySelector('#toast');
  let timer;

  function showToast(message) {
    toast.textContent = message;
    toast.classList.add('show');
    clearTimeout(timer);
    timer = setTimeout(() => toast.classList.remove('show'), 2400);
  }

  nav.forEach(button => button.addEventListener('click', () => {
    nav.forEach(item => {
      const active = item === button;
      item.classList.toggle('active', active);
      if (active) item.setAttribute('aria-current', 'page');
      else item.removeAttribute('aria-current');
    });
    screens.forEach(screen => screen.classList.toggle('active', screen.dataset.screen === button.dataset.target));
    screenScroll.scrollTop = 0;
  }));

  const like = document.querySelector('#like-button');
  const count = document.querySelector('#like-count');
  like.addEventListener('click', () => {
    const selected = like.getAttribute('aria-pressed') !== 'true';
    like.setAttribute('aria-pressed', String(selected));
    like.classList.toggle('liked', selected);
    count.textContent = selected ? '129' : '128';
  });

  document.querySelectorAll('[data-action]').forEach(button => button.addEventListener('click', () => {
    showToast('Design preview only — no Facebook account is connected.');
  }));
  document.querySelectorAll('.story').forEach(button => button.addEventListener('click', () => {
    showToast('Stories are an example in this design preview.');
  }));
  const theme = document.querySelector('#theme-toggle');
  theme.setAttribute('aria-pressed', 'false');
  theme.addEventListener('click', () => {
    const active = phone.classList.toggle('dark');
    theme.setAttribute('aria-pressed', String(active));
  });
})();
