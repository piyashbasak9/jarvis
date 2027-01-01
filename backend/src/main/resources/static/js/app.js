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

  document.querySelectorAll('[data-transaction-type]').forEach((select) => {
    const form = select.form;
    const transferField = form?.querySelector('[data-transfer-field]');
    const toAccount = form?.querySelector('#toAccountId');
    const categoryField = form?.querySelector('[data-category-field]');
    const updateFields = () => {
      const transfer = select.value === 'TRANSFER';
      if (transferField) transferField.hidden = !transfer;
      if (toAccount) toAccount.required = transfer;
      if (categoryField) categoryField.hidden = transfer;
    };
    select.addEventListener('change', updateFields);
    updateFields();
  });
})();
