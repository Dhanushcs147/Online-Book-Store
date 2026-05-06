// ============================================================
//   admin.js – Dashboard logic
// ============================================================

document.addEventListener('DOMContentLoaded', () => {
  // 1. Security Check: Only ADMIN role can access this page
  const user = Auth.getUser();
  if (!user || user.role !== 'ADMIN') {
    window.location.href = 'index.html';
    return;
  }

  loadAdminBooks();

  // 2. Handle Add Book Form
  const addForm = document.getElementById('add-book-form');
  if (addForm) {
    addForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      
      const submitBtn = addForm.querySelector('button[type="submit"]');
      submitBtn.disabled = true;
      submitBtn.textContent = 'Adding...';

      const bookData = {
        title: document.getElementById('title').value,
        author: document.getElementById('author').value,
        category: document.getElementById('category').value,
        price: parseFloat(document.getElementById('price').value),
        stock: parseInt(document.getElementById('stock').value),
        isbn: document.getElementById('isbn').value,
        coverImage: document.getElementById('coverImage').value,
        description: document.getElementById('description').value,
        rating: 0.0
      };

      try {
        await BooksAPI.add(bookData);
        showToast('Book added successfully!', 'success');
        addForm.reset();
        loadAdminBooks(); // Refresh list
      } catch (err) {
        showToast(err.message, 'error');
      } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = 'Add Book';
      }
    });
  }
});

// 3. Load & Render Book Table
async function loadAdminBooks() {
  const container = document.getElementById('admin-book-list');
  if (!container) return;

  try {
    const data = await BooksAPI.getAll();
    const books = data.books || [];

    if (books.length === 0) {
      container.innerHTML = `<div style="text-align:center;padding:2rem;color:var(--text-muted)">No books in inventory.</div>`;
      return;
    }

    let html = `
      <table class="book-list-table">
        <thead>
          <tr>
            <th>Book</th>
            <th>Category</th>
            <th>Price</th>
            <th>Stock</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
    `;

    books.forEach(b => {
      html += `
        <tr>
          <td>
            <div style="display:flex;align-items:center;gap:1rem">
              <img src="${b.coverImage}" class="table-img" onerror="this.src='https://via.placeholder.com/40x56?text=?'">
              <div>
                <div style="font-weight:600;font-size:0.9rem">${b.title}</div>
                <div style="color:var(--text-muted);font-size:0.75rem">${b.author}</div>
              </div>
            </div>
          </td>
          <td style="font-size:0.85rem">${b.category || '-'}</td>
          <td style="font-weight:600;color:var(--accent-light)">${formatPrice(b.price)}</td>
          <td style="font-size:0.85rem">${b.stock}</td>
          <td>
            <button class="btn-delete" onclick="handleDeleteBook(${b.id}, '${b.title.replace(/'/g, "\\'")}')">
              Delete
            </button>
          </td>
        </tr>
      `;
    });

    html += `</tbody></table>`;
    container.innerHTML = html;

  } catch (err) {
    container.innerHTML = `<div style="color:var(--danger)">Failed to load books: ${err.message}</div>`;
  }
}

// 4. Handle Delete Action
async function handleDeleteBook(id, title) {
  if (!confirm(`Are you sure you want to delete "${title}"?`)) return;

  try {
    await BooksAPI.delete(id);
    showToast('Book deleted successfully', 'success');
    loadAdminBooks(); // Refresh list
  } catch (err) {
    showToast(err.message, 'error');
  }
}

// Attach delete handler to window for global access (from onclick)
window.handleDeleteBook = handleDeleteBook;
