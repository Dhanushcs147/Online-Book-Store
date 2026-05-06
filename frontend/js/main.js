// ============================================================
//   main.js – Homepage: book listing, search, categories
// ============================================================

let allBooks = [];
let activeCategory = '';

document.addEventListener('DOMContentLoaded', () => {
  loadCategories();
  loadBooks();
  setupSearch();
});

// ── Load categories ───────────────────────────────────────────
async function loadCategories() {
  try {
    const cats = await BooksAPI.getCategories();
    const wrap = document.getElementById('category-pills');
    if (!wrap) return;
    wrap.innerHTML = `<span class="pill active" data-cat="" onclick="filterByCategory(this,'')">All</span>`;
    cats.forEach(cat => {
      wrap.innerHTML += `<span class="pill" data-cat="${cat}" onclick="filterByCategory(this,'${cat}')">${cat}</span>`;
    });
  } catch (e) { console.error('Categories failed', e); }
}

// ── Load books ────────────────────────────────────────────────
async function loadBooks(search = '', category = '') {
  const grid = document.getElementById('books-grid');
  if (!grid) return;
  grid.innerHTML = `<div class="loader-wrap" style="grid-column:1/-1"><div class="loader"></div></div>`;
  try {
    allBooks = await BooksAPI.getAll(search, category);
    renderBooks(allBooks);
  } catch (e) {
    grid.innerHTML = `<div class="empty-state" style="grid-column:1/-1">
      <div class="empty-icon">📚</div>
      <h3>Could not load books</h3>
      <p>Make sure the backend server is running on port 8080.</p>
    </div>`;
  }
}

// ── Render book cards ─────────────────────────────────────────
function renderBooks(books) {
  const grid = document.getElementById('books-grid');
  const count = document.getElementById('book-count');
  if (count) count.textContent = `${books.length} book${books.length !== 1 ? 's' : ''}`;
  if (!books.length) {
    grid.innerHTML = `<div class="empty-state" style="grid-column:1/-1">
      <div class="empty-icon">🔍</div>
      <h3>No books found</h3>
      <p>Try a different search term or category.</p>
    </div>`;
    return;
  }
  grid.innerHTML = books.map(b => bookCardHTML(b)).join('');
}

function bookCardHTML(b) {
  const img = b.coverImage
    ? `<img class="book-cover" src="${b.coverImage}" alt="${b.title}" onerror="this.outerHTML='<div class=\\'book-cover-placeholder\\'>📖</div>'">`
    : `<div class="book-cover-placeholder">📖</div>`;
  return `
  <div class="book-card" onclick="location.href='book-details.html?id=${b.id}'" id="book-card-${b.id}">
    ${img}
    <div class="book-info">
      ${b.category ? `<div class="book-category">${b.category}</div>` : ''}
      <div class="book-title">${b.title}</div>
      <div class="book-author">by ${b.author}</div>
      <div class="book-rating">
        <span class="stars">${renderStars(b.rating || 0)}</span>
        <span style="color:var(--text-muted)">(${(b.rating||0).toFixed(1)})</span>
      </div>
    </div>
    <div class="book-footer">
      <span class="book-price">${formatPrice(b.price)}</span>
      <button class="btn-add-card" onclick="quickAddToCart(event, ${b.id})">+ Cart</button>
    </div>
  </div>`;
}

// ── Quick add to cart from homepage ──────────────────────────
async function quickAddToCart(event, bookId) {
  event.stopPropagation();
  if (!Auth.isLoggedIn()) {
    showToast('Please login to add items to cart', 'info');
    setTimeout(() => location.href = 'login.html', 1200);
    return;
  }
  try {
    await CartAPI.add(bookId, 1);
    showToast('Added to cart! 🛒', 'success');
    updateNavCartCount();
  } catch (e) {
    showToast(e.message, 'error');
  }
}

// ── Search ────────────────────────────────────────────────────
function setupSearch() {
  const input = document.getElementById('search-input');
  const btn   = document.getElementById('search-btn');
  if (!input || !btn) return;

  let timeout;
  input.addEventListener('input', () => {
    clearTimeout(timeout);
    timeout = setTimeout(() => {
      activeCategory = '';
      document.querySelectorAll('.pill').forEach(p => p.classList.remove('active'));
      const allPill = document.querySelector('.pill[data-cat=""]');
      if (allPill) allPill.classList.add('active');
      loadBooks(input.value.trim(), '');
    }, 400);
  });

  btn.addEventListener('click', () => {
    activeCategory = '';
    loadBooks(input.value.trim(), '');
  });

  input.addEventListener('keydown', e => {
    if (e.key === 'Enter') btn.click();
  });
}

// ── Category filter ───────────────────────────────────────────
function filterByCategory(el, cat) {
  activeCategory = cat;
  document.querySelectorAll('.pill').forEach(p => p.classList.remove('active'));
  el.classList.add('active');
  const search = document.getElementById('search-input');
  if (search) search.value = '';
  loadBooks('', cat);
}
