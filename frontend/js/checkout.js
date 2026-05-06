// ============================================================
//   checkout.js – Checkout page logic
// ============================================================

let orderTotal = 0;
const UPI_ID = '9900668789@ybl'; // Change this to your real UPI ID if needed

document.addEventListener('DOMContentLoaded', () => {
  if (!Auth.isLoggedIn()) {
    location.href = 'login.html'; return;
  }
  prefillForm();
  loadOrderPreview();
  setupPaymentToggle();
  document.getElementById('checkout-form').addEventListener('submit', placeOrder);
});

function setupPaymentToggle() {
  const upiSection = document.getElementById('upi-details');
  document.querySelectorAll('input[name="payment-method"]').forEach(radio => {
    radio.addEventListener('change', (e) => {
      if (e.target.value === 'ONLINE_PAYMENT') {
        upiSection.style.display = 'block';
        generateUpiQR();
      } else {
        upiSection.style.display = 'none';
      }
    });
  });
}

// ── Pre-fill with saved user data ─────────────────────────────
function prefillForm() {
  const user = Auth.getUser();
  if (!user) return;
  const nameEl = document.getElementById('shipping-name');
  const emailEl = document.getElementById('shipping-email');
  if (nameEl && user.name) nameEl.value = user.name;
  if (emailEl && user.email) emailEl.value = user.email;
}

// ── Order preview (cart items) ────────────────────────────────
async function loadOrderPreview() {
  const preview = document.getElementById('order-preview');
  try {
    const data = await CartAPI.get();
    if (!data.items || !data.items.length) {
      preview.innerHTML = `<div class="empty-state"><div class="empty-icon">🛒</div><h3>Your cart is empty</h3><a href="index.html" class="btn btn-primary" style="margin-top:1rem">Browse Books</a></div>`;
      document.getElementById('place-order-btn').disabled = true;
      return;
    }
    const tax = data.total * 0.08;
    orderTotal = data.total + tax;

    preview.innerHTML = `
      <h3 style="font-weight:700;margin-bottom:1rem">Order Summary</h3>
      <div style="display:flex;flex-direction:column;gap:0.75rem;margin-bottom:1.25rem">
        ${data.items.map(i => `
          <div style="display:flex;gap:0.75rem;align-items:center">
            <img src="${i.bookCoverImage || ''}" style="width:44px;height:60px;object-fit:cover;border-radius:6px;background:var(--bg-secondary)" onerror="this.style.display='none'">
            <div style="flex:1">
              <div style="font-weight:600;font-size:0.88rem">${i.bookTitle}</div>
              <div style="color:var(--text-muted);font-size:0.78rem">Qty: ${i.quantity}</div>
            </div>
            <div style="font-weight:700;color:var(--accent-light)">${formatPrice(i.bookPrice * i.quantity)}</div>
          </div>`).join('')}
      </div>
      <div class="summary-row"><span>Subtotal</span><span>${formatPrice(data.total)}</span></div>
      <div class="summary-row"><span>Shipping</span><span style="color:var(--success)">Free</span></div>
      <div class="summary-row"><span>Tax (8%)</span><span>${formatPrice(tax)}</span></div>
      <div class="summary-row" style="border-top:2px solid var(--accent);margin-top:0.5rem;padding-top:0.5rem">
        <span style="font-weight:700;font-size:1.05rem">Total</span>
        <span class="summary-total">${formatPrice(orderTotal)}</span>
      </div>`;
  } catch (e) {
    preview.innerHTML = `<p style="color:var(--danger)">${e.message}</p>`;
  }
}

function generateUpiQR() {
  if (orderTotal <= 0) return;
  const qrImg = document.getElementById('upi-qr-img');
  // UPI URL format: upi://pay?pa=VPA&pn=NAME&am=AMOUNT&cu=INR
  const upiUrl = `upi://pay?pa=${UPI_ID}&pn=BookVerse&am=${orderTotal.toFixed(2)}&cu=INR`;
  const encodedUpi = encodeURIComponent(upiUrl);
  qrImg.src = `https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=${encodedUpi}`;
}

// ── Place order ───────────────────────────────────────────────
async function placeOrder(e) {
  e.preventDefault();
  const btn = document.getElementById('place-order-btn');
  btn.disabled = true; btn.textContent = 'Processing…';

  const shipping = {
    name: document.getElementById('shipping-name').value.trim(),
    email: document.getElementById('shipping-email').value.trim(),
    phone: document.getElementById('shipping-phone').value.trim(),
    address: document.getElementById('shipping-address').value.trim(),
    paymentMethod: document.querySelector('input[name="payment-method"]:checked').value
  };

  if (!shipping.name || !shipping.email || !shipping.address) {
    showToast('Please fill in all required fields', 'error');
    btn.disabled = false; btn.textContent = 'Place Order';
    return;
  }

  // UPI Specific Validation
  if (shipping.paymentMethod === 'ONLINE_PAYMENT') {
    const txnId = document.getElementById('upi-txn-id').value.trim();
    if (!txnId) {
      showToast('Please enter the Transaction ID for UPI payment', 'error');
      btn.disabled = false; btn.textContent = 'Place Order';
      return;
    }
    shipping.transactionId = txnId; // Add for backend if needed
  }

  try {
    const result = await OrdersAPI.checkout(shipping);
    // Show confirmation
    document.getElementById('checkout-page').innerHTML = confirmationHTML(result);
    updateNavCartCount();
  } catch (err) {
    showToast(err.message, 'error');
    btn.disabled = false; btn.textContent = 'Place Order';
  }
}

function confirmationHTML(result) {
  const order = result.order;
  return `
  <div class="section">
    <div class="confirm-wrap">
      <div class="confirm-icon">✅</div>
      <h1 class="confirm-title">Order Confirmed!</h1>
      <div class="confirm-id">Order #${result.orderId}</div>
      <p class="confirm-text">
        Thank you! Your order has been placed successfully.<br>
        A confirmation will be sent to <strong>${order?.shippingEmail || ''}</strong>.
      </p>
      <div style="background:var(--bg-card);border:1px solid var(--border);border-radius:var(--radius-md);padding:1.5rem;margin-bottom:2rem;text-align:left">
        <div style="font-weight:700;margin-bottom:1rem">Order Details</div>
        ${(order?.items || []).map(i => `
          <div style="display:flex;justify-content:space-between;padding:0.4rem 0;border-bottom:1px solid var(--border)">
            <span>${i.bookTitle} × ${i.quantity}</span>
            <span style="color:var(--accent-light)">${formatPrice(i.unitPrice * i.quantity)}</span>
          </div>`).join('')}
        <div style="display:flex;justify-content:space-between;padding-top:0.75rem;font-weight:700">
          <span>Total Paid</span>
          <span style="color:var(--accent-light);font-size:1.1rem">${formatPrice(order?.totalAmount || 0)}</span>
        </div>
      </div>
      <div style="display:flex;gap:1rem;justify-content:center;flex-wrap:wrap">
        <a href="index.html" class="btn btn-primary">Continue Shopping</a>
        <a href="orders.html" class="btn btn-outline">View Orders</a>
      </div>
    </div>
  </div>`;
}
