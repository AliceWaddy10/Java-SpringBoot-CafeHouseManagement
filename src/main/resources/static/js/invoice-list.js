(function () {
const rowsPerPage = 10; // limit = 10
const tbody = document.getElementById('invoiceTbody');
if (!tbody) return;

const allRows = Array.from(tbody.querySelectorAll('.data-row'));
const pager = document.getElementById('pager');
const searchInput = document.getElementById('searchInput');
const showingStart = document.getElementById('showingStart');
const showingEnd = document.getElementById('showingEnd');
const totalRecords = document.getElementById('totalRecords');

let filtered = allRows.slice();
let current = 1;

function updatePaginationInfo() {
const totalItems = filtered.length;
const start = Math.min((current - 1) * rowsPerPage + 1, totalItems);
const end = Math.min(current * rowsPerPage, totalItems);

showingStart.textContent = totalItems > 0 ? start : 0;
showingEnd.textContent = totalItems > 0 ? end : 0;
totalRecords.textContent = totalItems;
}

function renderPager(totalPages){
pager.innerHTML = '';
if (totalPages <= 1) return;

const addItem = (label, page, disabled=false, active=false) => {
const li = document.createElement('li');
li.className = `page-item ${disabled ? 'disabled' : ''} ${active ? 'active' : ''}`;
const a = document.createElement('a');
a.className = 'page-link';
a.textContent = label;
a.addEventListener('click', (e) => {
e.preventDefault();
if (!disabled && current !== page) {
current = page;
render();
}
});
li.appendChild(a);
pager.appendChild(li);
};

// First page
addItem('First', 1, current === 1);
// Previous page
addItem('‹', Math.max(1, current - 1), current === 1);

// Calculate page range to show
const showPages = 5; // Show max 5 page numbers
let startPage = Math.max(1, current - Math.floor(showPages / 2));
let endPage = Math.min(totalPages, startPage + showPages - 1);

// Adjust if we're at the end
if (endPage - startPage + 1 < showPages) {
startPage = Math.max(1, endPage - showPages + 1);
}

// Add ellipsis if needed
if (startPage > 1) {
addItem('1', 1);
if (startPage > 2) {
const li = document.createElement('li');
li.className = 'page-item disabled';
li.innerHTML = '<span class="page-link">...</span>';
pager.appendChild(li);
}
}

// Add page numbers
for (let i = startPage; i <= endPage; i++) {
addItem(String(i), i, false, i === current);
}

// Add ellipsis if needed
if (endPage < totalPages) {
if (endPage < totalPages - 1) {
const li = document.createElement('li');
li.className = 'page-item disabled';
li.innerHTML = '<span class="page-link">...</span>';
pager.appendChild(li);
}
addItem(String(totalPages), totalPages);
}

// Next page
addItem('›', Math.min(totalPages, current + 1), current === totalPages);
// Last page
addItem('Last', totalPages, current === totalPages);
}

function render(){
// hide all
allRows.forEach(r => r.style.display = 'none');

const totalPages = Math.max(1, Math.ceil(filtered.length / rowsPerPage));
if (current > totalPages) current = totalPages;

const start = (current - 1) * rowsPerPage;
const end = start + rowsPerPage;

filtered.slice(start, end).forEach(r => r.style.display = '');
renderPager(totalPages);
updatePaginationInfo();
}

function applySearch(){
const q = (searchInput.value || '').toLowerCase().trim();
filtered = allRows.filter(row => {
const inv = row.querySelector('.inv-no')?.innerText.toLowerCase() || '';
return inv.includes(q);
});
current = 1;
render();
}

// Enhanced search with debouncing
let searchTimeout;
searchInput.addEventListener('input', function() {
clearTimeout(searchTimeout);
searchTimeout = setTimeout(applySearch, 300);
});

// Initial render
render();

// Show loading animation during search
searchInput.addEventListener('input', function() {
if (this.value.length > 0) {
pager.style.opacity = '0.5';
} else {
pager.style.opacity = '1';
}
});

// Keyboard navigation
document.addEventListener('keydown', function(e) {
if (e.target === searchInput) return;

const totalPages = Math.ceil(filtered.length / rowsPerPage);
if (e.key === 'ArrowLeft' && current > 1) {
current--;
render();
} else if (e.key === 'ArrowRight' && current < totalPages) {
current++;
render();
}
});
})();

// Auto-hide Bootstrap alerts after 3s
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('.alert').forEach(el => {
    setTimeout(() => {
      try {
        // Use Bootstrap's API if available
        bootstrap.Alert.getOrCreateInstance(el).close();
      } catch {
        // Fallback: remove manually
        el.classList.remove('show');
        el.parentNode && el.parentNode.removeChild(el);
      }
    }, 2000);
  });
});
