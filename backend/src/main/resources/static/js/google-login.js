(() => {
  const errorMessage = document.getElementById('login-error');

  window.handleGoogleSignIn = async ({ credential }) => {
    if (!credential) {
      errorMessage.textContent = 'Google did not return an ID token. Please try again.';
      errorMessage.hidden = false;
      return;
    }

    errorMessage.hidden = true;
    try {
      const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
      const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
      const headers = { 'Content-Type': 'application/json' };
      if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;

      const response = await fetch('/web/auth/google', {
        method: 'POST',
        headers,
        credentials: 'same-origin',
        body: JSON.stringify({ idToken: credential }),
      });
      if (!response.ok) {
        const problem = await response.json().catch(() => null);
        throw new Error(problem?.detail || 'Sign-in failed. Please try again.');
      }
      window.location.assign('/dashboard');
    } catch (error) {
      errorMessage.textContent = error instanceof Error
        ? error.message
        : 'Sign-in failed. Please try again.';
      errorMessage.hidden = false;
    }
  };
})();
