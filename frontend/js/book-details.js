// ============================================================
//   book-details.js – Book detail page logic
// ============================================================

const params  = new URLSearchParams(window.location.search);
const bookId  = params.get('id');

document.addEventListener('DOMContentLoaded', () => {
  if (!bookId) { location.href = 'index.html'; return; }
  loadBook();
  loadReviews();
  setupReviewForm();
});

// ── Load book ─────────────────────────────────────────────────
async function loadBook() {
  const container = document.getElementById('book-detail-container');
  container.innerHTML = `<div class="loader-wrap"><div class="loader"></div></div>`;
  try {
    const book = await BooksAPI.getById(bookId);
    document.title = `${book.title} – BookVerse`;
    renderBook(book);
  } catch (e) {
    container.innerHTML = `<div class="empty-state"><div class="empty-icon">❌</div><h3>Book not found</h3><a href="index.html" class="btn btn-primary" style="margin-top:1rem">← Back to Store</a></div>`;
  }
}

function renderBook(book) {
  const container = document.getElementById('book-detail-container');
  const img = book.coverImage
    ? `<img class="detail-cover" src="${book.coverImage}" alt="${book.title}" onerror="this.outerHTML='<div class=\\'book-cover-placeholder\\'style=\\'height:400px\\'>📖</div>'">`
    : `<div class="book-cover-placeholder" style="height:400px;border-radius:14px">📖</div>`;

  container.innerHTML = `
    <div class="detail-layout">
      <div>${img}</div>
      <div>
        ${book.category ? `<span class="detail-badge">${book.category}</span>` : ''}
        <h1 class="detail-title">${book.title}</h1>
        <div class="detail-author">by <strong>${book.author}</strong></div>
        <div class="book-rating" style="font-size:1rem;margin-bottom:1rem">
          <span class="stars" style="font-size:1.2rem">${renderStars(book.rating||0)}</span>
          <span style="color:var(--text-secondary)">${(book.rating||0).toFixed(1)} out of 5</span>
        </div>
        <div class="detail-price">${formatPrice(book.price)}</div>
        ${book.isbn ? `<p style="color:var(--text-muted);font-size:0.82rem;margin-bottom:0.5rem">ISBN: ${book.isbn}</p>` : ''}
        <div class="stock-badge" style="margin-bottom:1.5rem">
          <span class="stock-dot" style="background:${book.stock>0?'var(--success)':'var(--danger)'}"></span>
          ${book.stock > 0 ? `In Stock (${book.stock} available)` : 'Out of Stock'}
        </div>
        <p class="detail-desc">${book.description || 'No description available.'}</p>
        <div class="detail-actions">
          <button id="add-to-cart-btn" class="btn btn-primary" onclick="addToCart(${book.id})" ${book.stock===0?'disabled':''}>
            🛒 Add to Cart
          </button>
          <a href="index.html" class="btn btn-outline">← Back to Store</a>
        </div>
      </div>
    </div>`;
}

// ── Add to cart ───────────────────────────────────────────────
async function addToCart(id) {
  if (!Auth.isLoggedIn()) {
    showToast('Please login to add items to cart', 'info');
    setTimeout(() => location.href = 'login.html', 1200);
    return;
  }
  const btn = document.getElementById('add-to-cart-btn');
  btn.disabled = true; btn.textContent = 'Adding…';
  try {
    await CartAPI.add(id, 1);
    showToast('Added to cart! 🛒', 'success');
    updateNavCartCount();
    btn.textContent = '✓ Added to Cart';
    setTimeout(() => { btn.disabled = false; btn.innerHTML = '🛒 Add to Cart'; }, 2000);
  } catch (e) {
    showToast(e.message, 'error');
    btn.disabled = false; btn.innerHTML = '🛒 Add to Cart';
  }
}

// ── Reviews ───────────────────────────────────────────────────
async function loadReviews() {
  const wrap = document.getElementById('reviews-list');
  if (!wrap) return;
  try {
    const reviews = await ReviewsAPI.getByBook(bookId);
    if (!reviews.length) {
      wrap.innerHTML = `<p style="color:var(--text-muted)">No reviews yet. Be the first!</p>`;
      return;
    }
    wrap.innerHTML = reviews.map(r => `
      <div class="review-card">
        <div class="review-header">
          <span class="reviewer-name">${r.userName || 'Anonymous'}</span>
          <span class="review-date">${formatDate(r.createdAt)}</span>
        </div>
        <div class="review-stars">${'★'.repeat(r.rating)}${'☆'.repeat(5-r.rating)}</div>
        <div class="review-text">${r.comment || ''}</div>
      </div>`).join('');
  } catch (e) {
    wrap.innerHTML = `<p style="color:var(--text-muted)">Could not load reviews.</p>`;
  }
}

// ── Review form ───────────────────────────────────────────────
let selectedRating = 0;

function setupReviewForm() {
  const form = document.getElementById('review-form-wrap');
  if (!form) return;
  if (!Auth.isLoggedIn()) {
    form.innerHTML = `<p style="color:var(--text-muted)"><a href="login.html" style="color:var(--accent-light)">Login</a> to write a review.</p>`;
    return;
  }
  document.querySelectorAll('.star-select span').forEach((star, i) => {
    star.addEventListener('mouseover', () => highlightStars(i + 1));
    star.addEventListener('mouseout',  () => highlightStars(selectedRating));
    star.addEventListener('click',     () => { selectedRating = i + 1; highlightStars(selectedRating); });
  });

  document.getElementById('submit-review-btn').addEventListener('click', submitReview);
}

function highlightStars(n) {
  document.querySelectorAll('.star-select span').forEach((s, i) => {
    s.classList.toggle('active', i < n);
  });
}

async function submitReview() {
  if (selectedRating === 0) { showToast('Please select a star rating', 'error'); return; }
  const comment = document.getElementById('review-comment').value.trim();
  const btn = document.getElementById('submit-review-btn');
  btn.disabled = true; btn.textContent = 'Submitting…';
  try {
    await ReviewsAPI.add(bookId, selectedRating, comment);
    showToast('Review submitted! ⭐', 'success');
    document.getElementById('review-comment').value = '';
    selectedRating = 0; highlightStars(0);
    loadReviews();
    loadBook(); // refresh rating
  } catch (e) {
    showToast(e.message, 'error');
  } finally {
    btn.disabled = false; btn.textContent = 'Submit Review';
  }
}
