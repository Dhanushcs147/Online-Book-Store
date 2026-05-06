// ============================================================
//   auth.js – Login & Signup page logic
// ============================================================

document.addEventListener('DOMContentLoaded', () => {
  // If already logged in, go to homepage
  if (Auth.isLoggedIn() && !window.location.pathname.includes('signup')) {
    // allow re-visit to signup for creating new accounts
  }

  const loginForm  = document.getElementById('login-form');
  const signupForm = document.getElementById('signup-form');

  if (loginForm)  loginForm.addEventListener('submit', handleLogin);
  if (signupForm) signupForm.addEventListener('submit', handleSignup);

  // Toggle password visibility
  document.querySelectorAll('.toggle-password').forEach(btn => {
    btn.addEventListener('click', () => {
      const input = document.getElementById(btn.dataset.target);
      input.type = input.type === 'password' ? 'text' : 'password';
      btn.textContent = input.type === 'password' ? '👁' : '🙈';
    });
  });
});

// ── Login ─────────────────────────────────────────────────────
async function handleLogin(e) {
  e.preventDefault();
  clearErrors();
  const email    = document.getElementById('login-email').value.trim();
  const password = document.getElementById('login-password').value;
  const btn      = document.getElementById('login-btn');

  if (!email)    return setError('email-error', 'Email is required');
  if (!password) return setError('password-error', 'Password is required');

  btn.disabled = true; btn.textContent = 'Signing in…';
  try {
    const data = await AuthAPI.login(email, password);
    Auth.save(data.token, { id: data.id, name: data.name, email: data.email, role: data.role });
    showToast(`Welcome back, ${data.name}! 👋`, 'success');
    setTimeout(() => location.href = 'index.html', 800);
  } catch (err) {
    showToast(err.message, 'error');
    setError('password-error', err.message);
  } finally {
    btn.disabled = false; btn.textContent = 'Sign In';
  }
}

// ── Signup ────────────────────────────────────────────────────
async function handleSignup(e) {
  e.preventDefault();
  clearErrors();
  const name     = document.getElementById('signup-name').value.trim();
  const email    = document.getElementById('signup-email').value.trim();
  const password = document.getElementById('signup-password').value;
  const confirm  = document.getElementById('signup-confirm').value;
  const btn      = document.getElementById('signup-btn');

  if (!name)                   return setError('name-error', 'Full name is required');
  if (!email)                  return setError('email-error', 'Email is required');
  if (!validateEmail(email))   return setError('email-error', 'Enter a valid email address');
  if (password.length < 6)     return setError('password-error', 'Password must be at least 6 characters');
  if (password !== confirm)    return setError('confirm-error', 'Passwords do not match');

  btn.disabled = true; btn.textContent = 'Creating account…';
  try {
    const data = await AuthAPI.signup(name, email, password);
    Auth.save(data.token, { id: data.id, name: data.name, email: data.email, role: data.role });
    showToast(`Account created! Welcome, ${data.name}! 🎉`, 'success');
    setTimeout(() => location.href = 'index.html', 800);
  } catch (err) {
    showToast(err.message, 'error');
    setError('email-error', err.message);
  } finally {
    btn.disabled = false; btn.textContent = 'Create Account';
  }
}

// ── Helpers ───────────────────────────────────────────────────
function setError(id, msg) {
  const el = document.getElementById(id);
  if (el) { el.textContent = msg; el.style.display = 'block'; }
}
function clearErrors() {
  document.querySelectorAll('.form-error').forEach(el => { el.textContent = ''; el.style.display = 'none'; });
}
function validateEmail(email) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}
