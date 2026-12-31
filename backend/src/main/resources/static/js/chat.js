(() => {
  function prepareChat() {
    const input = document.querySelector('[data-chat-input]');
    if (input && !input.dataset.ready) {
      input.dataset.ready = 'true';
      input.addEventListener('keydown', (event) => {
        if (event.key === 'Enter' && !event.shiftKey && !event.isComposing) {
          event.preventDefault();
          input.form?.requestSubmit();
        }
      });
    }

    const messages = document.querySelector('.chat-messages');
    if (messages) messages.scrollTop = messages.scrollHeight;
  }

  document.addEventListener('DOMContentLoaded', prepareChat);
  document.addEventListener('htmx:afterSwap', prepareChat);
})();
