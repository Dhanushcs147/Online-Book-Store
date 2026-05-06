// ============================================================
//   admin-orders.js – Admin Dashboard Logic
// ============================================================

document.addEventListener('DOMContentLoaded', () => {
  const user = Auth.getUser();
  if (!user || user.role !== 'ADMIN') {
    alert('Access Denied: Admins Only');
    location.href = 'index.html';
    return;
  }
  loadAllOrders();
});

async function loadAllOrders() {
  const container = document.getElementById('admin-orders-list');
  try {
    const orders = await OrdersAPI.getAllAdmin();
    if (!orders || !orders.length) {
      container.innerHTML = `
        <div class="empty-state">
          <div class="empty-icon">📦</div>
          <h3>No customer orders</h3>
          <p>Orders will appear here once customers start buying.</p>
        </div>`;
      return;
    }

    container.innerHTML = orders.map(order => renderAdminOrderCard(order)).join('');
  } catch (e) {
    container.innerHTML = `<p style="color:var(--danger)">Error loading orders: ${e.message}</p>`;
  }
}

function renderAdminOrderCard(order) {
  const date = formatDate(order.createdAt);
  const itemsHtml = (order.items || []).map(item => `
    <div style="display:flex;justify-content:space-between;padding:0.4rem 0;border-bottom:1px solid rgba(255,255,255,0.05)">
      <span style="font-size:0.85rem">${item.bookTitle} <span style="color:var(--text-muted)">× ${item.quantity}</span></span>
      <span style="font-weight:600">${formatPrice(item.unitPrice * item.quantity)}</span>
    </div>
  `).join('');

  return `
    <div class="checkout-card" style="margin-bottom:2rem;padding:1.5rem;border-left:4px solid var(--accent)">
      <div style="display:flex;justify-content:space-between;align-items:flex-start;margin-bottom:1rem;border-bottom:1px solid var(--border);padding-bottom:0.75rem">
        <div>
          <div style="display:flex;align-items:center;gap:0.75rem;margin-bottom:0.25rem">
            <span style="color:var(--accent-light);font-weight:700;font-size:1.1rem">Order #${order.id}</span>
            <span style="background:rgba(34,197,94,0.15);color:var(--success);padding:0.15rem 0.6rem;border-radius:999px;font-size:0.7rem;font-weight:700">
              ${order.status}
            </span>
          </div>
          <div style="color:var(--text-muted);font-size:0.8rem">${date}</div>
        </div>
        <div style="text-align:right">
          <div style="font-weight:700;font-size:1.2rem;color:var(--text-primary)">${formatPrice(order.totalAmount)}</div>
          <div style="color:var(--text-muted);font-size:0.75rem">via ${order.paymentMethod === 'ONLINE_PAYMENT' ? 'Online' : 'COD'}</div>
        </div>
      </div>
      
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:2rem">
        <div>
          <div style="font-weight:700;font-size:0.75rem;text-transform:uppercase;color:var(--accent-light);margin-bottom:0.75rem">Delivery Details</div>
          <div style="font-size:0.9rem;line-height:1.5;color:var(--text-primary)">
            <strong>${order.shippingName}</strong><br>
            ${order.shippingAddress}<br>
            <span style="color:var(--text-secondary)">📧 ${order.shippingEmail}</span><br>
            <span style="color:var(--text-secondary)">📞 ${order.shippingPhone}</span>
          </div>
        </div>
        <div>
          <div style="font-weight:700;font-size:0.75rem;text-transform:uppercase;color:var(--accent-light);margin-bottom:0.75rem">Items Ordered</div>
          ${itemsHtml}
        </div>
      </div>
    </div>
  `;
}
