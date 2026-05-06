// ============================================================
//   api.js – Shared API utility & auth helpers
// ============================================================

const API_BASE = 'http://localhost:8080/api';

// ── Auth helpers ─────────────────────────────────────────────
const Auth = {
  getToken:  () => localStorage.getItem('bs_token'),
  getUser:   () => JSON.parse(localStorage.getItem('bs_user') || 'null'),
  isLoggedIn:() => !!localStorage.getItem('bs_token'),

  save(token, user) {
    localStorage.setItem('bs_token', token);
    localStorage.setItem('bs_user', JSON.stringify(user));
  },

  logout() {
    localStorage.removeItem('bs_token');
    localStorage.removeItem('bs_user');
    window.location.href = 'login.html';
  }
};

// ── Generic fetch wrapper ─────────────────────────────────────
async function apiFetch(path, options = {}) {
  const token = Auth.getToken();
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const data = await res.json().catch(() => ({}));

  if (!res.ok) {
    throw new Error(data.error || `Request failed (${res.status})`);
  }
  return data;
}

// ── Books API ─────────────────────────────────────────────────
const BooksAPI = {
  getAll:       (search='', category='') =>
    apiFetch(`/books?search=${encodeURIComponent(search)}&category=${encodeURIComponent(category)}`),
  getById:      (id)  => apiFetch(`/books/${id}`),
  getCategories:()    => apiFetch('/books/categories'),
  add:          (book)=> apiFetch('/books', { method:'POST', body: JSON.stringify(book) }),
  delete:       (id)  => apiFetch(`/books/${id}`, { method:'DELETE' }),
};


// ── Cart API ──────────────────────────────────────────────────
const CartAPI = {
  get:            ()               => apiFetch('/cart'),
  add:            (bookId, qty=1)  => apiFetch('/cart', { method:'POST', body: JSON.stringify({ bookId, quantity: qty }) }),
  remove:         (cartItemId)     => apiFetch(`/cart/${cartItemId}`, { method:'DELETE' }),
  updateQty:      (cartItemId, qty)=> apiFetch(`/cart/${cartItemId}`, { method:'PATCH', body: JSON.stringify({ quantity: qty }) }),
};

// ── Orders API ────────────────────────────────────────────────
const OrdersAPI = {
  checkout: (shipping) => apiFetch('/orders/checkout', { method:'POST', body: JSON.stringify(shipping) }),
  getAll:   ()         => apiFetch('/orders'),
  getById:  (id)       => apiFetch(`/orders/${id}`),
  getAllAdmin: () => apiFetch('/orders/admin/all'),
};

// ── Reviews API ───────────────────────────────────────────────
const ReviewsAPI = {
  getByBook: (bookId)             => apiFetch(`/reviews/book/${bookId}`),
  add:       (bookId, rating, comment) =>
    apiFetch(`/reviews/book/${bookId}`, { method:'POST', body: JSON.stringify({ rating, comment }) }),
};

// ── Auth API ──────────────────────────────────────────────────
const AuthAPI = {
  login:  (email, password)        => apiFetch('/auth/login',  { method:'POST', body: JSON.stringify({ email, password }) }),
  signup: (name, email, password)  => apiFetch('/auth/signup', { method:'POST', body: JSON.stringify({ name, email, password }) }),
};

// ── Toast notifications ───────────────────────────────────────
function showToast(message, type = 'info', duration = 3000) {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    container.className = 'toast-container';
    document.body.appendChild(container);
  }
  const icons = { success: '✅', error: '❌', info: 'ℹ️' };
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.innerHTML = `<span>${icons[type] || ''}</span><span>${message}</span>`;
  container.appendChild(toast);
  setTimeout(() => { toast.style.opacity = '0'; toast.style.transform = 'translateX(120%)'; toast.style.transition = '0.3s'; setTimeout(() => toast.remove(), 300); }, duration);
}

// ── Navbar cart count updater ─────────────────────────────────
async function updateNavCartCount() {
  const el = document.getElementById('nav-cart-count');
  if (!el) return;
  if (!Auth.isLoggedIn()) { el.textContent = '0'; return; }
  try {
    const data = await CartAPI.get();
    el.textContent = data.itemCount || 0;
  } catch { el.textContent = '0'; }
}

// ── Navbar user state ─────────────────────────────────────────
function initNavbar() {
  const loginBtn  = document.getElementById('nav-login-btn');
  const logoutBtn = document.getElementById('nav-logout-btn');
  const userName  = document.getElementById('nav-user-name');

  if (Auth.isLoggedIn()) {
    const user = Auth.getUser();
    if (loginBtn)  loginBtn.style.display  = 'none';
    if (logoutBtn) logoutBtn.style.display = 'flex';
    if (userName)  userName.textContent = user?.name?.split(' ')[0] || 'Account';

    // Show Admin Link if user is ADMIN
    if (user?.role === 'ADMIN') {
      const navList = document.querySelector('.navbar-nav');
      if (navList && !document.getElementById('nav-admin-link')) {
        const li = document.createElement('li');
        li.innerHTML = `<a href="admin-orders.html" id="nav-admin-link" class="nav-link">Dashboard</a>`;
        navList.appendChild(li);
      }
    }
  } else {
    if (loginBtn)  loginBtn.style.display  = 'flex';
    if (logoutBtn) logoutBtn.style.display = 'none';
  }
  if (logoutBtn) logoutBtn.addEventListener('click', Auth.logout);
  updateNavCartCount();
}

// ── Star renderer ─────────────────────────────────────────────
function renderStars(rating, max = 5) {
  const full = Math.round(rating);
  return '★'.repeat(full) + '☆'.repeat(max - full);
}

// ── Format currency ───────────────────────────────────────────
function formatPrice(price) {
  return `₹${parseFloat(price).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
}

// ── Format date ───────────────────────────────────────────────
function formatDate(iso) {
  if (!iso) return '';
  return new Date(iso).toLocaleDateString('en-US', { year:'numeric', month:'short', day:'numeric' });
}

// Run navbar init on every page load
document.addEventListener('DOMContentLoaded', initNavbar);
