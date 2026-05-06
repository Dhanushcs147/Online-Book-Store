// ============================================================
//   orders.js – Order history page logic
// ============================================================

document.addEventListener('DOMContentLoaded', () => {
  if (!Auth.isLoggedIn()) {
    location.href = 'login.html'; return;
  }
  loadOrders();
});

async function loadOrders() {
  const container = document.getElementById('orders-list');
  try {
    const orders = await OrdersAPI.getAll();
    if (!orders || !orders.length) {
      container.innerHTML = `
        <div class="empty-state">
          <div class="empty-icon">📦</div>
          <h3>No orders yet</h3>
          <p>You haven't placed any orders yet.</p>
          <a href="index.html" class="btn btn-primary" style="margin-top:1rem">Start Shopping</a>
        </div>`;
      return;
    }

    container.innerHTML = orders.map(order => renderOrderCard(order)).join('');
  } catch (e) {
    container.innerHTML = `<p style="color:var(--danger)">Error loading orders: ${e.message}</p>`;
  }
}

function renderOrderCard(order) {
  const date = formatDate(order.createdAt);
  const itemsHtml = (order.items || []).map(item => `
    <div style="display:flex;justify-content:space-between;padding:0.5rem 0;border-bottom:1px solid rgba(255,255,255,0.05)">
      <span style="font-size:0.9rem">${item.bookTitle} <span style="color:var(--text-muted)">× ${item.quantity}</span></span>
      <span style="font-weight:600">${formatPrice(item.unitPrice * item.quantity)}</span>
    </div>
  `).join('');

  return `
    <div class="checkout-card" style="margin-bottom:2rem;padding:1.5rem">
      <div style="display:flex;justify-content:space-between;align-items:flex-start;margin-bottom:1.5rem;border-bottom:1px solid var(--border);padding-bottom:1rem">
        <div>
          <div style="color:var(--accent-light);font-weight:700;font-size:1.1rem;margin-bottom:0.25rem">Order #${order.id}</div>
          <div style="color:var(--text-muted);font-size:0.85rem">${date}</div>
        </div>
        <div style="text-align:right">
          <span style="background:rgba(34,197,94,0.15);color:var(--success);padding:0.25rem 0.75rem;border-radius:999px;font-size:0.75rem;font-weight:700;text-transform:uppercase">
            ${order.status}
          </span>
          <div style="margin-top:0.5rem;font-weight:700;font-size:1.2rem;color:var(--text-primary)">
            ${formatPrice(order.totalAmount)}
          </div>
        </div>
      </div>
      
      <div style="margin-bottom:1.5rem">
        <div style="font-weight:700;font-size:0.85rem;text-transform:uppercase;color:var(--text-muted);margin-bottom:0.75rem">Items</div>
        ${itemsHtml}
      </div>

      <div style="display:grid;grid-template-columns:repeat(auto-fit, minmax(200px, 1fr));gap:1.5rem;background:var(--bg-secondary);padding:1rem;border-radius:var(--radius-sm)">
        <div>
          <div style="font-weight:700;font-size:0.75rem;text-transform:uppercase;color:var(--text-muted);margin-bottom:0.4rem">Shipping Address</div>
          <div style="font-size:0.85rem;line-height:1.4">${order.shippingName}<br>${order.shippingAddress}</div>
        </div>
        <div>
          <div style="font-weight:700;font-size:0.75rem;text-transform:uppercase;color:var(--text-muted);margin-bottom:0.4rem">Payment Method</div>
          <div style="font-size:0.85rem;display:flex;align-items:center;gap:0.4rem">
            ${order.paymentMethod === 'ONLINE_PAYMENT' ? '💳 Online Payment' : '💵 Cash on Delivery'}
          </div>
        </div>
      </div>
    </div>
  `;
}
