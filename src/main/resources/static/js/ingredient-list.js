// Tooltips
(function () {
  const list = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
  list.map(el => new bootstrap.Tooltip(el));
})();

// Auto-hide alerts after 3s
(function () {
  const alerts = document.querySelectorAll('.alert.fade.show');
  setTimeout(() => { alerts.forEach(a => bootstrap.Alert.getOrCreateInstance(a).close()); }, 3000);
})();

// ---------- EDIT MODAL (prefill + validate + loading) ----------
(function () {
  const editModalEl = document.getElementById('editIngredientModal');
  const editModal = new bootstrap.Modal(editModalEl);
  const idInput = document.getElementById('editIngredientId');
  const nameInput = document.getElementById('editIngredientName');
  const form = document.getElementById('editIngredientForm');
  const submitBtn = document.getElementById('editSubmitBtn');

  // helper: check duplicate
  function isDuplicateName(name, excludeId = null) {
    const rows = document.querySelectorAll('.ingredient-row');
    const lowerName = name.trim().toLowerCase();
    return Array.from(rows).some(r => {
      const existingName = (r.querySelector('h6')?.textContent || '').trim().toLowerCase();
      const existingId = r.getAttribute('data-id');
      return existingName === lowerName && existingId !== excludeId;
    });
  }

  // Open with data from row
  document.querySelectorAll('.btn-edit-ingredient').forEach(btn => {
    btn.addEventListener('click', () => {
      const id = btn.getAttribute('data-id');
      const name = btn.getAttribute('data-name') || '';
      idInput.value = id;
      nameInput.value = name;
      nameInput.classList.remove('is-invalid');
      nameInput.removeAttribute('data-error');
      editModal.show();
      setTimeout(() => nameInput.focus(), 150);
    });
  });

  // Validate and show spinner on submit
  form.addEventListener('submit', (e) => {
    const name = nameInput.value.trim();
    if (!name || name.length < 2) {
      e.preventDefault();
      nameInput.classList.add('is-invalid');
      nameInput.setAttribute('data-error', 'ingredent name already exist!');
      nameInput.focus();
      return;
    }

    if (isDuplicateName(name, idInput.value)) {
      e.preventDefault();
      nameInput.classList.add('is-invalid');
      nameInput.setAttribute('data-error', 'This ingredient name already exists!');
      nameInput.focus();
      return;
    }

    nameInput.classList.remove('is-invalid');
    submitBtn.disabled = true;
    submitBtn.querySelector('.btn-text').classList.add('d-none');
    submitBtn.querySelector('.spinner-border').classList.remove('d-none');
  });

  nameInput.addEventListener('input', () => nameInput.classList.remove('is-invalid'));
})();

// ---------- ADD MODAL open from FAB ----------
(function () {
  const addFab = document.getElementById('openAddModalFab');
  const addModalEl = document.getElementById('addIngredientModal');
  if (addFab && addModalEl) {
    const addModal = new bootstrap.Modal(addModalEl);
    addFab.addEventListener('click', () => {
      addModal.show();
      setTimeout(() => document.getElementById('ingredientName')?.focus(), 150);
    });
  }

  const addForm = document.getElementById('addIngredientForm');
  const addName = document.getElementById('ingredientName');
  const addBtn = document.getElementById('addSubmitBtn');

  function isDuplicateName(name) {
    const rows = document.querySelectorAll('.ingredient-row');
    const lowerName = name.trim().toLowerCase();
    return Array.from(rows).some(r => {
      const existingName = (r.querySelector('h6')?.textContent || '').trim().toLowerCase();
      return existingName === lowerName;
    });
  }

  if (addForm) {
    addForm.addEventListener('submit', (e) => {
      const name = addName.value.trim();
      let errorMsg = '';

      // 🟠 Check for duplicate first
      if (isDuplicateName(name)) {
        errorMsg = 'This ingredient name already exists!';
      } 
      // 🔴 Then check for empty or short name
      else if (!name || name.length < 2 || name.length > 100) {
        errorMsg = 'Please enter a valid name (2–100 chars).';
      }

      if (errorMsg) {
        e.preventDefault();
        addName.classList.add('is-invalid');
        addName.setAttribute('data-error', errorMsg);
        addName.focus();
        return;
      }

      // ✅ Valid submission
      addName.classList.remove('is-invalid');
      addBtn.disabled = true;
      addBtn.querySelector('.btn-text').classList.add('d-none');
      addBtn.querySelector('.spinner-border').classList.remove('d-none');
    });

    addName?.addEventListener('input', () => addName.classList.remove('is-invalid'));
  }
})();


// ---------- Search + stock filters + pagination ----------
(function () {
  const ROWS_PER_PAGE = 10;
  const table = document.getElementById('ingredientsTable');
  const searchIn = document.getElementById('searchInput');
  const noResults = document.getElementById('noResults');
  const pagerUL = document.getElementById('pager');
  const pageInfo = document.getElementById('pageInfo');
  const allRows = Array.from(document.querySelectorAll('.ingredient-row'));
  let currentFilter = 'all';
  let currentQuery = '';
  let currentPage = 1;
  let filteredRows = allRows.slice();

  function rowMatchesText(row, q) {
    if (!q) return true;
    const name = (row.querySelector('h6')?.textContent || '').trim().toLowerCase();
    return name.includes(q);
  }
  function rowMatchesStock(row, filter) {
    const stock = parseInt(row.getAttribute('data-stock') || '0', 10);
    if (filter === 'all') return true;
    if (filter === 'out') return stock === 0;
    if (filter === 'low') return stock > 0 && stock < 10;
    return true;
  }
  function clamp(v, lo, hi) { return Math.max(lo, Math.min(hi, v)); }

  function applyFilters() {
    filteredRows = allRows.filter(r => rowMatchesText(r, currentQuery) && rowMatchesStock(r, currentFilter));
    const totalPages = Math.max(1, Math.ceil(filteredRows.length / ROWS_PER_PAGE));
    currentPage = clamp(currentPage, 1, totalPages);
    render();
  }

  function render() {
    allRows.forEach(r => r.style.display = 'none');
    const total = filteredRows.length;
    const startIdx = (currentPage - 1) * ROWS_PER_PAGE;
    const endIdx = Math.min(startIdx + ROWS_PER_PAGE, total);
    filteredRows.slice(startIdx, endIdx).forEach(r => r.style.display = '');

    if (total === 0 && allRows.length > 0) {
      table && (table.style.display = 'none');
      noResults && noResults.classList.remove('d-none');
    } else {
      table && (table.style.display = '');
      noResults && noResults.classList.add('d-none');
    }

    if (pageInfo) {
      pageInfo.textContent = `Showing ${total === 0 ? 0 : (startIdx + 1)} to ${total === 0 ? 0 : endIdx} of ${total} entries`;
    }
    buildPager(Math.max(1, Math.ceil(total / ROWS_PER_PAGE)));
  }

  function buildPager(totalPages) {
    if (!pagerUL) return;
    pagerUL.innerHTML = '';
    if (totalPages <= 1) return;

    const addItem = (label, page, disabled = false, active = false, aria = '') => {
      const li = document.createElement('li');
      li.className = `page-item ${disabled ? 'disabled' : ''} ${active ? 'active' : ''}`;
      const a = document.createElement('a');
      a.className = 'page-link';
      a.href = '#';
      if (aria) a.setAttribute('aria-label', aria);
      a.textContent = label;
      a.addEventListener('click', (e) => {
        e.preventDefault();
        if (!disabled && currentPage !== page) {
          currentPage = page;
          render();
        }
      });
      li.appendChild(a);
      pagerUL.appendChild(li);
    };

    addItem('«', 1, currentPage === 1, false, 'First');
    addItem('‹', Math.max(1, currentPage - 1), currentPage === 1, false, 'Previous');
    for (let i = 1; i <= totalPages; i++) addItem(String(i), i, false, i === currentPage);
    addItem('›', Math.min(totalPages, currentPage + 1), currentPage === totalPages, false, 'Next');
    addItem('»', totalPages, currentPage === totalPages, false, 'Last');
  }

  // Debounced search
  let searchTimer = null;
  searchIn?.addEventListener('input', function () {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(() => {
      currentQuery = (searchIn.value || '').trim().toLowerCase();
      currentPage = 1;
      applyFilters();
    }, 120);
  });

  // Stock filter buttons
  window.filterStock = function (type, el) {
    currentFilter = type;
    currentPage = 1;
    document.querySelectorAll('.btn-group .btn').forEach(b => b.classList.remove('active'));
    if (el) el.classList.add('active');
    applyFilters();
  };

  const form = document.getElementById('searchForm');
  if (form) {
    form.addEventListener('submit', (e) => e.preventDefault());
    if (location.search.includes('q=')) history.replaceState(null, '', location.pathname);
  }

  document.getElementById('btnAll')?.classList.add('active');
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', applyFilters, { once: true });
  } else {
    applyFilters();
  }
})();
