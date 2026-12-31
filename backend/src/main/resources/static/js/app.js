(() => {
  const root = document.documentElement;
  const savedTheme = localStorage.getItem('jarvis.theme');
  if (savedTheme === 'light' || savedTheme === 'dark') {
    root.dataset.bsTheme = savedTheme;
  }

  document.querySelectorAll('[data-theme-toggle]').forEach((button) => {
    button.addEventListener('click', () => {
      const theme = root.dataset.bsTheme === 'dark' ? 'light' : 'dark';
      root.dataset.bsTheme = theme;
      localStorage.setItem('jarvis.theme', theme);
    });
  });
})();
