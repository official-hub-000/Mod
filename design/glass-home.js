(() => {
  const toast = document.querySelector('#toast');
  let timer;
  function notice(text) {
    toast.textContent = text;
    toast.classList.add('show');
    clearTimeout(timer);
    timer = setTimeout(() => toast.classList.remove('show'), 2500);
  }
  const like = document.querySelector('#like');
  like.addEventListener('click', () => {
    const selected = like.getAttribute('aria-pressed') !== 'true';
    like.setAttribute('aria-pressed', String(selected));
    like.classList.toggle('liked', selected);
    document.querySelector('#likes').textContent = selected ? '31' : '30';
  });
  document.querySelectorAll('[data-demo]').forEach(button => button.addEventListener('click', () => {
    notice(`${button.dataset.demo} is a visual preview, not connected to Facebook.`);
  }));
  document.querySelectorAll('[data-tab]').forEach(button => button.addEventListener('click', () => {
    if (button.dataset.tab !== 'Home') notice(`${button.dataset.tab} is not connected in this home-screen concept.`);
  }));
})();
