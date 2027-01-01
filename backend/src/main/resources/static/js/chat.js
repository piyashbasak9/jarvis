(() => {
  function scrollToBottom(messages) {
    messages.scrollTop = messages.scrollHeight;
  }

  function appendMessage(messages, role, text) {
    const article = document.createElement('article');
    article.classList.add('chat-bubble', role === 'USER' ? 'user-message' : 'assistant-message');

    const label = document.createElement('div');
    label.className = 'small text-body-secondary';
    label.textContent = role === 'USER' ? 'You' : 'Jarvis';

    const content = document.createElement('p');
    content.className = 'mb-0 message-text';
    content.textContent = text;

    article.append(label, content);
    messages.append(article);
    return { article, content };
  }

  function dispatchEventBlock(block, onEvent) {
    let name = 'message';
    const data = [];
    for (const line of block.split(/\r?\n/)) {
      if (line.startsWith('event:')) name = line.slice(6).trim();
      if (line.startsWith('data:')) data.push(line.slice(5).replace(/^ /, ''));
    }
    if (data.length > 0) onEvent(name, data.join('\n'));
  }

  async function readEventStream(response, onEvent) {
    if (!response.body) throw new Error('Streaming is not supported by this browser.');
    const reader = response.body.getReader();
    const decoder = new TextDecoder();
    let buffer = '';

    while (true) {
      const { value, done } = await reader.read();
      buffer += decoder.decode(value || new Uint8Array(), { stream: !done });
      const blocks = buffer.split(/\r?\n\r?\n/);
      buffer = blocks.pop() || '';
      blocks.filter((block) => block.trim()).forEach((block) => dispatchEventBlock(block, onEvent));
      if (done) break;
    }

    if (buffer.trim()) dispatchEventBlock(buffer, onEvent);
  }

  async function sendMessage(form, event) {
    event.preventDefault();
    if (form.dataset.sending === 'true') return;

    const input = form.querySelector('[data-chat-input]');
    const messages = document.querySelector('.chat-messages');
    const button = form.querySelector('button[type="submit"]');
    const text = input?.value.trim();
    if (!input || !messages || !button || !text) return;

    form.dataset.sending = 'true';
    const originalButton = button.innerHTML;
    appendMessage(messages, 'USER', text);
    const assistantMessage = appendMessage(messages, 'ASSISTANT', 'Jarvis is thinking');
    assistantMessage.content.classList.add('thinking-indicator');
    document.querySelectorAll('.chat-empty-state').forEach((element) => element.remove());

    const conversationTitle = document.querySelector('.chat-conversation-title');
    const activeConversation = document.querySelector('.active-conversation');
    if (conversationTitle?.textContent.trim() === 'New conversation') {
      const title = text.slice(0, 80);
      conversationTitle.textContent = title;
      if (activeConversation) activeConversation.textContent = title;
    }

    const formData = new FormData(form);
    formData.set('text', text);
    formData.set('clientMessageId', crypto.randomUUID());

    input.value = '';
    input.disabled = true;
    button.disabled = true;
    button.textContent = 'Sending…';
    scrollToBottom(messages);

    let streamedText = '';
    let streamError = '';
    try {
      const response = await fetch(form.action, {
        method: 'POST',
        body: formData,
        credentials: 'same-origin',
        headers: { Accept: 'text/event-stream' },
      });
      if (!response.ok) throw new Error(`Jarvis could not accept the message (${response.status}).`);
      if (!response.headers.get('content-type')?.includes('text/event-stream')) {
        throw new Error('Your session may have expired. Refresh the page and sign in again.');
      }

      await readEventStream(response, (name, data) => {
        if (name === 'delta') {
          if (assistantMessage.content.classList.contains('thinking-indicator')) {
            assistantMessage.content.textContent = '';
            assistantMessage.content.classList.remove('thinking-indicator');
          }
          streamedText += data;
          assistantMessage.content.textContent = streamedText;
          scrollToBottom(messages);
        } else if (name === 'error') {
          streamError = data;
        }
      });

      if (streamError) {
        assistantMessage.content.textContent = streamError;
        assistantMessage.content.classList.remove('thinking-indicator');
        assistantMessage.article.classList.add('assistant-error');
      } else if (!streamedText) {
        assistantMessage.content.textContent = 'Jarvis did not return a reply. Please try again.';
        assistantMessage.content.classList.remove('thinking-indicator');
      }
    } catch (error) {
      assistantMessage.content.textContent = error instanceof Error
        ? error.message
        : 'Could not connect to Jarvis. Please try again.';
      assistantMessage.content.classList.remove('thinking-indicator');
      assistantMessage.article.classList.add('assistant-error');
    } finally {
      input.disabled = false;
      button.disabled = false;
      button.innerHTML = originalButton;
      form.dataset.sending = 'false';
      input.focus();
      scrollToBottom(messages);
    }
  }

  function prepareChat() {
    const input = document.querySelector('[data-chat-input]');
    const form = input?.form;
    if (form && !form.dataset.streamReady) {
      form.dataset.streamReady = 'true';
      form.addEventListener('submit', (event) => sendMessage(form, event));
      input.addEventListener('keydown', (event) => {
        if (event.key === 'Enter' && !event.shiftKey && !event.isComposing) {
          event.preventDefault();
          form.requestSubmit();
        }
      });
    }

    const messages = document.querySelector('.chat-messages');
    if (messages) scrollToBottom(messages);

    document.querySelectorAll('[data-chat-suggestion]').forEach((button) => {
      if (button.dataset.ready) return;
      button.dataset.ready = 'true';
      button.addEventListener('click', () => {
        if (!input) return;
        input.value = button.dataset.chatSuggestion || '';
        input.focus();
      });
    });
  }

  document.addEventListener('DOMContentLoaded', prepareChat);
  document.addEventListener('htmx:afterSwap', prepareChat);
})();
