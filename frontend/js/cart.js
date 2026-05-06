// ============================================================
//   cart.js – Cart page logic
// ============================================================

document.addEventListener('DOMContentLoaded', () => {
  if (!Auth.isLoggedIn()) {
    document.getElementById('cart-content').innerHTML = `
      <div class="empty-state">
        <div class="empty-icon">🔒</div>
        <h3>Please login to view your cart</h3>
        <a href="login.html" class="btn btn-primary" style="margin-top:1rem">Login</a>
      </div>`;
    return;
  }
  loadCart();
});

async function loadCart() {
  const content  = document.getElementById('cart-content');
  const sidebar  = document.getElementById('cart-sidebar');
  content.innerHTML = `<div class="loader-wrap"><div class="loader"></div></div>`;
  try {
    const data = await CartAPI.get();
    renderCart(data);
  } catch (e) {
    content.innerHTML = `<div class="empty-state"><div class="empty-icon">❌</div><h3>${e.message}</h3></div>`;
  }
}

function renderCart(data) {
  const content = document.getElementById('cart-content');
  const sidebar = document.getElementById('cart-sidebar');
  const { items, total, itemCount } = data;

  updateNavCartCount();

  if (!items || !items.length) {
    content.innerHTML = `
      <div class="empty-state">
        <div class="empty-icon">🛒</div>
        <h3>Your cart is empty</h3>
        <p>Discover great books and add them to your cart.</p>
        <a href="index.html" class="btn btn-primary" style="margin-top:1.5rem">Browse Books</a>
      </div>`;
    sidebar.innerHTML = '';
    return;
  }

  content.innerHTML = `
    <div style="display:flex;flex-direction:column;gap:1rem">
      ${items.map(item => cartItemHTML(item)).join('')}
    </div>`;

  sidebar.innerHTML = `
    <div class="order-summary">
      <h3 style="font-size:1.1rem;font-weight:700;margin-bottom:1rem">Order Summary</h3>
      <div class="summary-row"><span>Items (${itemCount})</span><span>${formatPrice(total)}</span></div>
      <div class="summary-row"><span>Shipping</span><span style="color:var(--success)">Free</span></div>
      <div class="summary-row"><span>Tax (8%)</span><span>${formatPrice(total * 0.08)}</span></div>
      <div class="summary-row" style="margin-top:0.5rem;padding-top:0.5rem;border-top:2px solid var(--accent)">
        <span style="font-weight:700">Total</span>
        <span class="summary-total">${formatPrice(total * 1.08)}</span>
      </div>
      <a href="checkout.html" class="btn btn-primary" style="width:100%;margin-top:1.5rem;justify-content:center">
        Proceed to Checkout →
      </a>
      <a href="index.html" class="btn btn-outline" style="width:100%;margin-top:0.75rem;justify-content:center">
        Continue Shopping
      </a>
    </div>`;
}

function cartItemHTML(item) {
  const img = item.bookCoverImage
    ? `<img class="cart-item-img" src="${item.bookCoverImage}" alt="${item.bookTitle}" onerror="this.style.display='none'">`
    : `<div class="cart-item-img" style="display:flex;align-items:center;justify-content:center;font-size:2rem">📖</div>`;
  return `
  <div class="cart-item-card" id="cart-item-${item.id}">
    ${img}
    <div class="cart-item-info">
      <div class="cart-item-title">${item.bookTitle}</div>
      <div class="cart-item-author">by ${item.bookAuthor}</div>
      <div class="qty-control" style="margin-top:0.75rem">
        <button class="qty-btn" onclick="changeQty(${item.id}, ${item.quantity - 1})">−</button>
        <span class="qty-value" id="qty-${item.id}">${item.quantity}</span>
        <button class="qty-btn" onclick="changeQty(${item.id}, ${item.quantity + 1})">+</button>
        <button class="btn btn-danger btn-sm" style="margin-left:1rem" onclick="removeItem(${item.id})">Remove</button>
      </div>
    </div>
    <div class="cart-item-price">${formatPrice(item.subtotal || item.bookPrice * item.quantity)}</div>
  </div>`;
}

async function changeQty(itemId, newQty) {
  try {
    await CartAPI.updateQty(itemId, newQty);
    loadCart();
  } catch(e) { showToast(e.message, 'error'); }
}

async function removeItem(itemId) {
  const row = document.getElementById(`cart-item-${itemId}`);
  if (row) { row.style.opacity = '0.4'; row.style.pointerEvents = 'none'; }
  try {
    await CartAPI.remove(itemId);
    showToast('Item removed', 'success');
    loadCart();
  } catch(e) { showToast(e.message, 'error'); if (row) { row.style.opacity = '1'; row.style.pointerEvents = 'auto'; } }
}
