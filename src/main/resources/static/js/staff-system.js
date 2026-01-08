/* ===== Elements ===== */
const menuGrid=document.getElementById("menu-grid");
const mainCategoryFilters=document.getElementById("main-category-filters");
const searchInput=document.getElementById("menu-search");
const clearSearch=document.getElementById("clear-search");
const prevBtn=document.getElementById("prev-page"), nextBtn=document.getElementById("next-page");
const firstBtn=document.getElementById("first-page"), lastBtn=document.getElementById("last-page");
const pageInfo=document.getElementById("page-info");
const orderItemsContainer=document.getElementById("order-items");
const orderTotalDisplay=document.getElementById("order-total");
const addToOrderListBtn=document.getElementById("add-to-orderlist");
const primaryActionLabel=document.getElementById("primary-action-label");
const selectedTableDisplay=document.getElementById("selected-table");
const orderModal=document.getElementById("order-management-modal");
const allOrdersContainer=document.getElementById("all-orders-container");
const confirmModal=document.getElementById("confirm-modal");
const confirmTitle=document.getElementById("confirm-title");
const confirmText=document.getElementById("confirm-text");
const confirmYesBtn=document.getElementById("confirm-yes-btn");
const confirmCancelBtn=document.getElementById("confirm-cancel-btn");
const editingPill=document.getElementById("editing-pill");
const viewingPill=document.getElementById("viewing-pill");
const purchasingPill=document.getElementById("purchasing-pill");
const purchaseOrderBtn=document.getElementById("purchase-order-btn");

/* Logout modal */
const logoutModal=document.getElementById("logout-modal");
const logoutConfirmBtn=document.getElementById("logout-confirm-btn");

/* Message modal */
const messageModal=document.getElementById("message-modal");
const messageTitleSpan=document.querySelector("#message-modal-title span");
const messageText=document.getElementById("message-modal-text");
const messageOkBtn=document.getElementById("message-modal-ok");

// Payment modal elements
const paymentModal = document.getElementById("payment-modal");
const paymentTableInfo = document.getElementById("payment-table-info");
const cashMethodsEl = document.getElementById("cash-methods");
const cardMethodsEl = document.getElementById("card-methods");
const paymentTotalEl = document.getElementById("payment-total");

// Category bar controls
const catLeft = document.getElementById('cat-left');
const catRight = document.getElementById('cat-right');
const catIndicator = document.getElementById('cat-indicator');

/* ===== Config ===== */
const PAPER_WIDTH_MM = 80;

/* ===== State ===== */
let menusData=[], filteredMenus=[], orderItems=[], currentPage=1, itemsPerPage=10, selectedTable=null;
let editingOrderIndex=null;
let viewOnly=false;
let purchaseMode=false;
let selectedPaymentMethodId=null;
let paymentMethodsMap = new Map();

/* ===== Utilities: Message Modal ===== */
function openMessageModal({ title='Message', text='', type='info', onOk=null } = {}) {
  messageModal.classList.remove('info','success','error');
  messageModal.classList.add(type);
  messageTitleSpan.textContent = title;
  messageText.textContent = text;
  messageOkBtn.onclick = () => {
    closeMessageModal();
    if (typeof onOk === 'function') onOk();
  };
  messageModal.style.display = 'flex';
}
function closeMessageModal(){ messageModal.style.display='none'; }

/* ===== Utilities: Confirm Modal (generic) ===== */
function openConfirm({ title='Confirm', text='Are you sure?', onYes=null, onCancel=null } = {}){
  confirmTitle.innerHTML = `<i class="fas fa-question-circle"></i> ${title}`;
  confirmText.textContent = text;
  confirmYesBtn.onclick = () => { closeConfirmModal(); if (typeof onYes==='function') onYes(); };
  confirmCancelBtn.onclick = () => { closeConfirmModal(); if (typeof onCancel==='function') onCancel(); };
  confirmModal.style.display = 'flex';
}
function closeConfirmModal(){ confirmModal.style.display='none'; }

/* ===== Clock ===== */
function updateTime(){const el=document.getElementById("current-time"); if(el) el.textContent=new Date().toLocaleTimeString();}
setInterval(updateTime,1000); updateTime();

/* ===== Logout modal wiring (no native confirm) ===== */
let pendingLogoutHref = null;
document.addEventListener('click', (e)=>{
  const link = e.target.closest('.js-logout');
  if(!link) return;
  e.preventDefault();
  pendingLogoutHref = link.getAttribute('href') || link.getAttribute('th:href');
  openLogoutModal();
});
function openLogoutModal(){ if(logoutModal) logoutModal.style.display='flex'; }
function closeLogoutModal(){ if(logoutModal) logoutModal.style.display='none'; }
if(logoutConfirmBtn){
  logoutConfirmBtn.addEventListener('click', ()=>{
    if(pendingLogoutHref) window.location.href = pendingLogoutHref;
  });
}

/* ===== Table select ===== */
document.querySelectorAll(".table-btn").forEach(b=>{
  b.onclick=()=>{
    document.querySelectorAll(".table-btn").forEach(x=>x.classList.remove("active"));
    b.classList.add("active");
    selectedTable=b.dataset.id;
    updateTableDisplay();
    checkPrimaryCta();
  };
});
function updateTableDisplay() {
  const label = (String(selectedTable).toLowerCase()==='takeaway') ? 'Takeaway' : (selectedTable ?? 'Not Selected');
  selectedTableDisplay.textContent = label;
}

/* ===== Category filter ===== */
mainCategoryFilters.addEventListener("click",e=>{
  if(e.target.tagName!=="BUTTON")return;
  mainCategoryFilters.querySelectorAll("button").forEach(btn=>{
    btn.classList.remove("active"); btn.setAttribute('aria-selected','false');
  });
  e.target.classList.add("active");
  e.target.setAttribute('aria-selected','true');
  fetchMenus(e.target.dataset.id);
  setTimeout(()=>{
    updateCategoryIndicator();
    updateCatScrollButtons();
    keepActiveInView(e.target);
  }, 0);
});

/* ===== Sort menus by stock (backup) ===== */
function sortMenusByStock(menus) {
  return menus.sort((a, b) => {
    if (a.inStock && !b.inStock) return -1;
    if (!a.inStock && b.inStock) return 1;
    return a.name.localeCompare(b.name);
  });
}

/* ===== Fetch menus ===== */
function fetchMenus(category="all"){
  menuGrid.innerHTML="<div>Loading...</div>";
  fetch(`/menu/byCategory/${category}`)
    .then(r=>r.json())
    .then(data=>{
      menusData = sortMenusByStock(data);
      filteredMenus = [...menusData];
      currentPage = 1;
      renderMenus();
    })
    .catch(()=>menuGrid.innerHTML="<div>Failed to load menu</div>");
}

/* ===== Search ===== */
searchInput.addEventListener("input",()=>{
  const q=searchInput.value.trim().toLowerCase();
  clearSearch.style.display=q?"block":"none";
  filteredMenus=menusData.filter(m=>(m.name||"").toLowerCase().includes(q));
  currentPage=1; renderMenus();
});
clearSearch.onclick=()=>{searchInput.value="";clearSearch.style.display="none";filteredMenus=[...menusData];currentPage=1;renderMenus();};

/* ===== Pagination ===== */
firstBtn.onclick=()=>{currentPage=1;renderMenus();};
prevBtn.onclick=()=>{if(currentPage>1){currentPage--;renderMenus();}};
nextBtn.onclick=()=>{if(currentPage<getTotalPages()){currentPage++;renderMenus();}};
lastBtn.onclick=()=>{currentPage=getTotalPages();renderMenus();};
function getTotalPages(){return Math.ceil(filteredMenus.length/itemsPerPage)||1;}

/* ===== Render menus ===== */
function renderMenus(){
  menuGrid.innerHTML="";
  if(filteredMenus.length===0){menuGrid.innerHTML='<div class="empty-order">No menu items found</div>';pageInfo.textContent="Page 0 of 0";return;}
  const start=(currentPage-1)*itemsPerPage,end=start+itemsPerPage;
  filteredMenus.slice(start,end).forEach(item=>{
    const card=document.createElement("div");
    card.className="menu-card";
    const isOutOfStock = item.inStock === false;
    const disabled = isOutOfStock || viewOnly || purchaseMode;
    if (isOutOfStock) card.classList.add('out-of-stock');
    card.innerHTML=`
      <img src="${item.photo}" alt="${item.name}">
      <h3>${item.name}</h3>
      <p>${Number(item.price).toLocaleString()} Ks</p>
      ${isOutOfStock ? '<div class="out-of-stock-badge">OUT OF STOCK</div>' : ''}
      <button class="add-to-order ${disabled?'out-of-stock':''}" ${disabled?'disabled':''}>
        ${isOutOfStock ? "Out of Stock" : (disabled ? "Unavailable" : "Add to Order")}
      </button>`;
    const btn=card.querySelector(".add-to-order");
    if(!disabled && !isOutOfStock){
      btn.addEventListener("click",()=>addItemToOrder(item));
    }
    menuGrid.appendChild(card);
  });
  pageInfo.textContent=`Page ${currentPage} of ${getTotalPages()}`;
  firstBtn.disabled=prevBtn.disabled=currentPage===1;
  nextBtn.disabled=lastBtn.disabled=currentPage===getTotalPages();
}

/* ===== Order management ===== */
function addItemToOrder(item){
  fetch(`/menu/checkStock/${item.id}`)
    .then(response => response.json())
    .then(data => {
      if (data.inStock) {
        const existing=orderItems.find(i=>i.id===item.id);
        if(existing) existing.qty++;
        else orderItems.push({...item,qty:1});
        renderOrderItems();checkPrimaryCta();
      } else {
        openMessageModal({ title:'Out of stock', text:'This item is now out of stock and cannot be added.', type:'error' });
        fetchMenus(mainCategoryFilters.querySelector('button.active')?.dataset.id || 'all');
      }
    })
    .catch(error => {
      console.error('Error checking stock:', error);
      openMessageModal({ title:'Stock check failed', text:'Unable to verify stock status. Please try again.', type:'error' });
    });
}

function computeTotal(){return orderItems.reduce((s,it)=>s+(+it.price)*(+it.qty),0);}

/* Delegate + / - / delete */
(function attachOrderItemsDelegation(){
  if(orderItemsContainer.dataset.delegated==='1') return;
  orderItemsContainer.dataset.delegated='1';
  orderItemsContainer.addEventListener('click', (e)=>{
    const btn = e.target.closest('button');
    if(!btn || !orderItemsContainer.contains(btn)) return;
    const action = btn.dataset.action;
    const id = btn.dataset.id;
    if(!action || id==null) return;
    if(viewOnly) return;
    if(action==='minus'){ changeQty(id,-1); }
    else if(action==='plus'){ changeQty(id,1); }
    else if(action==='delete'){ deleteOrderItem(id); }
  });
})();

function renderOrderItems(){
  orderItemsContainer.innerHTML="";
  document.getElementById('order-section').classList.toggle('readonly', viewOnly);
  if(orderItems.length===0){
    orderItemsContainer.innerHTML='<div class="empty-order">No items in order</div>';
    orderTotalDisplay.textContent="0 Ks"; return;
  }
  let total=0;
  orderItems.forEach(it=>{
    const subtotal=Number(it.price)*Number(it.qty); total+=subtotal;
    const div=document.createElement("div");
    div.className="order-item";
    div.innerHTML=`
      <div class="item-info">
        <div class="item-name">${it.name}</div>
        <div class="item-price">${Number(it.price).toLocaleString()} Ks</div>
      </div>
      <div class="item-quantity">
        <button type="button" class="qty-btn minus" data-action="minus" data-id="${it.id}" ${viewOnly?'disabled':''}>-</button>
        <span class="qty">${it.qty}</span>
        <button type="button" class="qty-btn plus" data-action="plus" data-id="${it.id}" ${viewOnly?'disabled':''}>+</button>
        <button type="button" class="delete-btn" data-action="delete" data-id="${it.id}" ${viewOnly?'style="display:none"':''} title="Remove"><i class="fas fa-trash"></i></button>
      </div>
      <div class="item-subtotal">${subtotal.toLocaleString()} Ks</div>`;
    orderItemsContainer.appendChild(div);
  });
  orderTotalDisplay.textContent=total.toLocaleString()+" Ks";
}

function changeQty(id,d){
  if(viewOnly) return;
  const it=orderItems.find(i=>String(i.id)===String(id));
  if(!it) return;
  it.qty+=d;
  if(it.qty<=0) orderItems=orderItems.filter(i=>String(i.id)!==String(id));
  renderOrderItems(); checkPrimaryCta();
}
function deleteOrderItem(id){
  if(viewOnly) return;
  orderItems=orderItems.filter(i=>String(i.id)!==String(id));
  renderOrderItems(); checkPrimaryCta();
}

function setPills(){
  editingPill.style.display=(editingOrderIndex!==null && !viewOnly && !purchaseMode)?'inline-flex':'none';
  viewingPill.style.display=viewOnly?'inline-flex':'none';
  purchasingPill.style.display=purchaseMode?'inline-flex':'none';
}
function checkPrimaryCta(){
  const hasItems = orderItems.length > 0;
  const hasTable = !!selectedTable;
  const canSubmit = !viewOnly && !purchaseMode && hasTable && hasItems;
  addToOrderListBtn.disabled = !canSubmit;
  const canPurchase = purchaseMode && hasTable && hasItems && editingOrderIndex !== null;
  if(purchaseOrderBtn) purchaseOrderBtn.disabled = !canPurchase;
  primaryActionLabel.textContent = editingOrderIndex !== null ? 'Update Order' : 'Add to Order List';
  setPills();
}

/* ===== Confirm add/update ===== */
function confirmAddOrder(){
  if(viewOnly || purchaseMode) return;
  const isUpdate = editingOrderIndex!==null;
  openConfirm({
    title: isUpdate ? 'Confirm Update' : 'Confirm Order',
    text: isUpdate ? 'Update this existing order?' : 'Are you sure you want to add this order?',
    onYes: addToOrderList
  });
}

/* ===== Submit create/update ===== */
window.addToOrderList=()=>{
  closeConfirmModal();
  if(!selectedTable || orderItems.length===0) return;
  const isTakeaway=String(selectedTable).toLowerCase()==="takeaway";
  const params=new URLSearchParams();
  if(!isTakeaway) params.append("table", Number(selectedTable));
  params.append("takeaway", isTakeaway ? "true" : "false");
  orderItems.forEach(it=>{
    params.append("menu", it.id);
    params.append("quantity", it.qty);
    params.append("status", "PENDING");
    params.append("price", it.price);
  });
  const isEditing=editingOrderIndex!==null;
  const url=isEditing?`/api/orders/${editingOrderIndex}`:`/api/orders/create`;
  const method=isEditing?"PUT":"POST";
  fetch(url,{method,headers:{"Content-Type":"application/x-www-form-urlencoded;charset=UTF-8"},body:params.toString()})
    .then(res=>{if(!res.ok) throw new Error("Failed to save order"); return res.text();})
    .then(msg=>{
      openMessageModal({
        title:'Success',
        text: msg || 'Order created successfully.',
        type:'success',
        onOk: ()=>{
          if(!isTakeaway){
            const btn=document.querySelector(`.table-btn[data-id='${selectedTable}']`);
            if(btn){
              btn.disabled = true;
              btn.classList.add('locked');
              btn.title = 'Occupied';
              btn.setAttribute('aria-label','Table occupied');
            }
          }
          resetEditingState(); openOrderManagement();
        }
      });
    })
    .catch(err=>{
      openMessageModal({ title:'Error', text:"❌ Error saving order: "+(err?.message||'Unknown error'), type:'error' });
    });
};

function resetEditingState() {
  orderItems = [];
  editingOrderIndex = null;
  viewOnly = false;
  purchaseMode = false;
  selectedTable = null;
  updateTableDisplay();
  renderOrderItems();
  checkPrimaryCta();
}
window.clearOrder=()=>{
  openConfirm({
    title:'Clear Order',
    text:'Clear current order?',
    onYes: resetEditingState
  });
};

/* ===== Orders modal ===== */
window.openOrderManagement=()=>{ renderAllOrders(); orderModal.style.display="flex"; };
window.closeOrderManagement=()=>{ orderModal.style.display="none"; };

/* ===== helpers ===== */
function parseOrderItems(raw){
  if(!raw) return [];
  if(Array.isArray(raw)) return raw;
  if(typeof raw==='string'){
    try{ const p=JSON.parse(raw); return Array.isArray(p)?p:[]; }
    catch{ return []; }
  }
  return [];
}

async function renderAllOrders(){
  allOrdersContainer.innerHTML="<p class='muted'>Loading pending orders...</p>";
  try{
    const res=await fetch("/api/orders/pending");
    if(!res.ok) throw new Error("Failed to load pending orders");
    const data=await res.json();

    allOrdersContainer.innerHTML="";
    if(!Array.isArray(data) || data.length===0){
      allOrdersContainer.innerHTML="<p class='muted'>No pending orders.</p>"; return;
    }

    // reset all non-takeaway tables
    document.querySelectorAll(".table-btn").forEach(btn=>{
      if(btn.dataset.id!=="takeaway"){
        btn.disabled=false;
        btn.classList.remove('locked');
        btn.removeAttribute('title');
        btn.removeAttribute('aria-label');
      }
    });

    data.forEach(order=>{
      const orderId=order.id ?? order.order_id ?? order.orderId; if(orderId==null) return;
      const tableId=order.tableId ?? order.table ?? null;
      const isTakeaway=!!order.takeaway;
      const createdAt=order.createdAt ?? order.order_time ?? order.createdAt;
      const items=parseOrderItems(order.items);
      const total=items.reduce((s,i)=>s+(Number(i.price||0)*Number(i.quantity ?? i.qty ?? 0)),0);

      if(!isTakeaway && tableId!=null){
        const btn=document.querySelector(`.table-btn[data-id='${tableId}']`);
        if(btn){
          btn.disabled = true;
          btn.classList.add('locked');
          btn.title = 'Occupied';
          btn.setAttribute('aria-label','Table occupied');
        }
      }

      const el=document.createElement("div");
      el.className="order-card";
      const itemsHtml = items.length
        ? items.map(i=>{
            const name = i.menuName ?? i.name ?? i.menu ?? 'Item';
            const qty  = i.quantity ?? i.qty ?? 0;
            const price= Number(i.price||0);
            return `<span class="chip">${name} × ${qty} — ${(price*qty).toLocaleString()} Ks</span>`;
          }).join("")
        : `<span class="muted">No items</span>`;
      const tableLabel = isTakeaway ? "Takeaway" : `Table ${tableId ?? '-'}`;

      el.innerHTML=`
        <div class="order-card__header">
          <span class="badge">${tableLabel}</span>
          <span class="muted">${createdAt ? formatDateTime(createdAt) : '—'}</span>
        </div>
        <div class="order-card__items">${itemsHtml}</div>
        <div class="order-card__footer">
          <div class="order-card__total">Total: ${total.toLocaleString()} Ks</div>
          <div class="actions">
            <button class="edit" onclick="editOrder(${orderId})"><i class="fas fa-pen"></i> Edit</button>
            <button class="edit" onclick="viewOrder(${orderId})"><i class="fas fa-eye"></i> View</button>
            <button class="edit" onclick="purchaseOrder(${orderId})"><i class="fas fa-credit-card"></i> Purchase</button>
          </div>
        </div>`;
      allOrdersContainer.appendChild(el);
    });
  }catch(err){
    allOrdersContainer.innerHTML=`<p class='muted'>Error: ${err.message}</p>`;
  }
}

async function fetchOrder(orderId){
  const res=await fetch(`/api/orders/${orderId}`);
  if(!res.ok) throw new Error("Failed to fetch order details");
  return res.json();
}
function applyOrderToUi(order){
  orderItems = parseOrderItems(order.items).map(i=>({
    id: i.menu ?? i.menuId ?? i.id,
    name: i.menuName ?? i.name ?? "Item",
    price: Number(i.price || 0),
    qty: Number(i.quantity || i.qty || 1)
  }));
  selectedTable = order.takeaway ? "takeaway" : (order.tableId ?? order.table ?? null);
  updateTableDisplay(); renderOrderItems(); checkPrimaryCta();
}
window.editOrder=async(orderId)=>{ try{ const order=await fetchOrder(orderId); editingOrderIndex=orderId; viewOnly=false; purchaseMode=false; applyOrderToUi(order); closeOrderManagement(); }catch(err){ openMessageModal({title:'Error', text:"❌ "+err.message, type:'error'}); } };
window.viewOrder=async(orderId)=>{ try{ const order=await fetchOrder(orderId); editingOrderIndex=orderId; viewOnly=true; purchaseMode=false; applyOrderToUi(order); closeOrderManagement(); }catch(err){ openMessageModal({title:'Error', text:"❌ "+err.message, type:'error'}); } };
window.purchaseOrder = async (orderId) => {
  try {
    const order = await fetchOrder(orderId);
    editingOrderIndex = orderId;
    viewOnly = false;
    purchaseMode = true;
    applyOrderToUi(order);
    setPills();
    checkPrimaryCta();
    closeOrderManagement();
  } catch(err) {
    openMessageModal({title:'Error', text:"❌ "+err.message, type:'error'});
  }
};

window.openPurchase=async()=>{
  if(!selectedTable || orderItems.length===0){
    openMessageModal({ title:'No selection', text:'Please choose a table and add items first.', type:'info' });
    return;
  }
  if(editingOrderIndex!==null && !purchaseMode) return;
  purchaseMode=true; setPills(); await openPaymentModal();
};

/* ===== Payment modal flow ===== */
function getPayBtn(){ return document.querySelector("#payment-modal .pay-btn"); }
function clearMethodSelection(){
  [cashMethodsEl, cardMethodsEl].forEach(c=>{
    if(!c) return;
    c.querySelectorAll('.method-card').forEach(x=>x.classList.remove('selected'));
    c.querySelectorAll('input[type="radio"][name="paymentMethod"]').forEach(r=>r.checked=false);
  });
  selectedPaymentMethodId=null;
  const payBtn=getPayBtn(); if(payBtn) payBtn.disabled=true;
}
function attachMethodDelegates(){
  const attachOnce=(container)=>{
    if(!container || container.dataset.delegated==='1') return;
    container.dataset.delegated='1';
    const onSelect=(label)=>{
      const radio=label.querySelector('input[type="radio"][name="paymentMethod"]'); if(!radio) return;
      clearMethodSelection();
      radio.checked=true; label.classList.add('selected');
      selectedPaymentMethodId=radio.value;
      const payBtn=getPayBtn(); if(payBtn) payBtn.disabled=!selectedPaymentMethodId;
    };
    container.addEventListener('click',(e)=>{ const label=e.target.closest('.method-card'); if(!label || !container.contains(label)) return; if(e.target.tagName!=='INPUT') e.preventDefault(); onSelect(label); });
    container.addEventListener('change',(e)=>{ const input=e.target; if(input?.name==='paymentMethod'){ const label=input.closest('.method-card'); if(label) onSelect(label); }});
    container.addEventListener('keydown',(e)=>{ if(e.key!=='Enter' && e.key!==' ') return; const label=e.target.closest('.method-card'); if(!label || !container.contains(label)) return; e.preventDefault(); onSelect(label); });
  };
  attachOnce(cashMethodsEl);
  attachOnce(cardMethodsEl);
}

async function openPaymentModal(){
  const total=computeTotal();
  paymentTotalEl.textContent=total.toLocaleString()+" Ks";
  clearMethodSelection();
  paymentTableInfo.textContent="Order for: "+(String(selectedTable).toLowerCase()==='takeaway' ? "Takeaway" : ("Table "+selectedTable));
  cashMethodsEl.innerHTML="<span class='muted'>Loading...</span>"; cardMethodsEl.innerHTML="";

  try{
    const res=await fetch("/api/payments/methods");
    if(!res.ok) throw new Error("Failed to fetch methods");
    const methods=await res.json();

    paymentMethodsMap = new Map(methods.map(m => [String(m.id), m]));

    const cash=methods.filter(m=>(m.name||'').toLowerCase().includes('cash'));
    const card=methods.filter(m=>(m.name||'').toLowerCase().includes('card'));

    const renderGroup=(container,list,iconHtml)=>{
      container.innerHTML="";
      if(!list.length){ container.innerHTML="<span class='muted'>No methods</span>"; return; }
      list.forEach(m=>{
        const id=`pay-method-${m.id}`;
        const label=document.createElement('label');
        label.className='method-card'; label.setAttribute('tabindex','0');
        label.innerHTML=`
          <span class="icon">${iconHtml}</span>
          <input type="radio" name="paymentMethod" id="${id}" value="${m.id}" aria-label="${m.name}">
          <span class="name">${m.name}</span>`;
        container.appendChild(label);
      });
    };
    renderGroup(cashMethodsEl,cash,'<i class="fas fa-money-bill-wave"></i>');
    renderGroup(cardMethodsEl,card,'<i class="fas fa-credit-card"></i>');
    attachMethodDelegates();
  }catch(e){
    cashMethodsEl.innerHTML="<span class='muted'>Failed to load methods</span>";
    cardMethodsEl.innerHTML="";
  }

  paymentModal.style.display="flex";
}

function closePaymentModal(){
  paymentModal.style.display="none";
  purchaseMode=false; setPills(); checkPrimaryCta();
}

/* ===== Receipt helpers ===== */
function ks(n){ return Number(n||0).toLocaleString() + " Ks"; }

function buildReceiptHtml({ brand="Cafe House", cashier="Cashier", orderId, tableLabel, items, total, methodName, timestamp, paperWidthMm=PAPER_WIDTH_MM }){
  const itemsRows = (items||[]).map(it => {
    const lineTotal = Number(it.price) * Number(it.qty);
    return `
      <tr>
        <td>${(it.name||"Item")}</td>
        <td style="text-align:right;">${Number(it.qty)}</td>
        <td style="text-align:right;">${ks(it.price)}</td>
        <td style="text-align:right;">${ks(lineTotal)}</td>
      </tr>`;
  }).join("");

  const printableMm = paperWidthMm === 58 ? 56 : 76;

  return `
<!doctype html>
<html>
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Receipt #${orderId}</title>
<style>
  html, body { margin:0; padding:0; width: ${paperWidthMm}mm; background:#fff; }
  * { box-sizing:border-box; font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, "Liberation Mono", monospace; }
  .rcpt { width: ${printableMm}mm; max-width: ${printableMm}mm; padding: 6mm 5mm; margin: 0 auto; }
  h1 { font-size: 16px; text-align:center; margin:0 0 4px; }
  .muted { color:#555; font-size:11px; text-align:center; margin-bottom:8px; }
  .line { border-top:1px dashed #000; margin:6px 0; }
  table { width:100%; border-collapse:collapse; font-size:12px; }
  th, td { padding: 4px 0; }
  th { text-align:left; border-bottom:1px dashed #000; }
  tfoot td { font-weight:700; border-top:1px dashed #000; padding-top:6px; }
  .meta { font-size:12px; margin:6px 0 8px; }
  .meta div { display:flex; justify-content:space-between; gap:8px; }
  .center { text-align:center; }
  @media print { @page { size: ${paperWidthMm}mm auto; margin: 0; } html, body { width: ${paperWidthMm}mm; } body { -webkit-print-color-adjust: exact; print-color-adjust: exact; } }
</style>
</head>
<body>
  <div class="rcpt">
    <h1>${brand}</h1>
    <div class="muted">Thanks for your purchase!</div>

    <div class="meta">
      <div><span><b>Order : </b> #${orderId}</span><span>${timestamp}</span></div>
      <div><span><b>Table : </b> ${tableLabel}</span><span><b>Cashier : </b> ${cashier}</span></div>
      <div><span><b>Payment : </b> ${methodName}</span></div>
    </div>

    <div class="line"></div>

    <table>
      <thead>
        <tr>
          <th>Item</th>
          <th style="text-align:right;">Qty</th>
          <th style="text-align:right;">Price</th>
          <th style="text-align:right;">Total</th>
        </tr>
      </thead>
      <tbody>
        ${itemsRows}
      </tbody>
      <tfoot>
        <tr>
          <td colspan="3" style="text-align:right;">Grand Total</td>
          <td style="text-align:right;">${ks(total)}</td>
        </tr>
      </tfoot>
    </table>

    <div class="line"></div>
    <div class="center" style="font-size:11px;">Powered by Cafe House POS</div>
  </div>

  <script>
    window.onload = function(){
      window.print();
      setTimeout(() => window.close(), 300);
    };
  <\/script>
</body>
</html>`;
}

function printReceiptInPopup(html, paperWidthMm = PAPER_WIDTH_MM){
  const pxPerMm = 96 / 25.4;
  const widthPx = Math.round(paperWidthMm * pxPerMm);
  const heightPx = Math.max(520, Math.round(220 * pxPerMm));
  const features = [`width=${widthPx}`,`height=${heightPx}`,'left=100','top=100','toolbar=0','location=0','status=0','menubar=0','scrollbars=1','resizable=0'].join(',');
  const w = window.open('', 'RECEIPT', features);
  if(!w){
    openMessageModal({ title:'Popup blocked', text:'Allow popups to print the receipt.', type:'error' });
    return;
  }
  w.document.open();
  w.document.write(html);
  w.document.close();
}

/* ===== Print confirmation (Yes/Cancel) ===== */
let pendingReceiptHtml = null;
let pendingReceiptWidth = PAPER_WIDTH_MM;

function openPrintConfirmModal(html, paperWidthMm) {
  pendingReceiptHtml = html;
  pendingReceiptWidth = paperWidthMm || PAPER_WIDTH_MM;
  document.getElementById('print-confirm-modal').style.display = 'flex';
}
function closePrintConfirmModal() {
  const m = document.getElementById('print-confirm-modal');
  if (m) m.style.display = 'none';
}
function proceedAfterPayment(shouldPrint) {
  closePrintConfirmModal();
  if (shouldPrint && pendingReceiptHtml) {
    printReceiptInPopup(pendingReceiptHtml, pendingReceiptWidth);
  }
  openMessageModal({ title:'Success', text:'✅ Payment successful and order completed.', type:'success' });

  const isTakeaway=String(selectedTable||'').toLowerCase()==='takeaway';
  if(!isTakeaway && selectedTable!=null){
    const btn=document.querySelector(`.table-btn[data-id='${selectedTable}']`);
    if(btn){
      btn.disabled = false;
      btn.classList.remove('locked');
      btn.removeAttribute('title');
      btn.removeAttribute('aria-label');
    }
  }
  closePaymentModal();
  resetEditingState();
  openOrderManagement();
  renderAllOrders();

  pendingReceiptHtml = null;
}

/* ===== submitPayment asks whether to print ===== */
async function submitPayment(){
  if(!purchaseMode || !editingOrderIndex) return;
  if(!selectedPaymentMethodId){
    openMessageModal({ title:'Choose method', text:'Please choose a payment method.', type:'info' });
    return;
  }
  const total=computeTotal();
  const params=new URLSearchParams();
  params.append("orderId", editingOrderIndex);
  params.append("amount", total);
  params.append("paymentMethod", selectedPaymentMethodId);
  try{
    const res=await fetch("/api/payments/pay",{ method:"POST", headers:{"Content-Type":"application/x-www-form-urlencoded;charset=UTF-8"}, body:params.toString() });
    if(!res.ok){ const txt=await res.text(); throw new Error(txt || "Payment failed"); }

    const method = paymentMethodsMap.get(String(selectedPaymentMethodId));
    const methodName = method?.name || "Unknown";
    const tableLabel = (String(selectedTable||'').toLowerCase()==='takeaway')
      ? "Takeaway" : (selectedTable != null ? String(selectedTable) : "—");

    const receiptHtml = buildReceiptHtml({
      brand: "Cafe House",
      cashier: document.querySelector('.logo strong')?.textContent?.trim() || "Cashier",
      orderId: editingOrderIndex,
      tableLabel,
      items: orderItems,
      total,
      methodName,
      timestamp: formatDateTime(new Date()),
      paperWidthMm: PAPER_WIDTH_MM
    });

    openPrintConfirmModal(receiptHtml, PAPER_WIDTH_MM);

  }catch(err){
    openMessageModal({ title:'Payment error', text:"❌ "+err.message, type:'error' });
  }
}

/* ===== Category bar indicator + scroll ===== */
function updateCategoryIndicator(){
  const active=mainCategoryFilters.querySelector('button.active');
  if(!active){ catIndicator.style.width='0'; return; }
  const parentRect=mainCategoryFilters.getBoundingClientRect();
  const btnRect=active.getBoundingClientRect();
  const left=(btnRect.left-parentRect.left)+mainCategoryFilters.scrollLeft;
  catIndicator.style.left=(left+10)+'px';
  catIndicator.style.width=btnRect.width+'px';
}
function updateCatScrollButtons(){
  const c=mainCategoryFilters;
  const atStart=c.scrollLeft<=2;
  const atEnd=Math.ceil(c.scrollLeft+c.clientWidth)>=c.scrollWidth-2;
  catLeft.disabled=atStart; catRight.disabled=atEnd;
}
function keepActiveInView(btn){
  const c=mainCategoryFilters;
  const left=btn.offsetLeft, right=left+btn.offsetWidth;
  const viewLeft=c.scrollLeft, viewRight=viewLeft+c.clientWidth;
  if(left<viewLeft) c.scrollTo({left:left-10,behavior:'smooth'});
  else if(right>viewRight) c.scrollTo({left:right-c.clientWidth+20,behavior:'smooth'});
}
catLeft.addEventListener('click',()=>mainCategoryFilters.scrollBy({left:-200,behavior:'smooth'}));
catRight.addEventListener('click',()=>mainCategoryFilters.scrollBy({left:200,behavior:'smooth'}));
mainCategoryFilters.addEventListener('scroll',()=>{ updateCategoryIndicator(); updateCatScrollButtons(); });

/* ===== Auto sync ===== */
let autoSyncInterval=null;
async function lockPendingTablesOnLoad(){
  try{
    const res=await fetch("/api/orders/pending");
    if(!res.ok) throw new Error("Failed to fetch pending orders");
    const data=await res.json();
    document.querySelectorAll(".table-btn").forEach(btn=>{
      if(btn.dataset.id!=="takeaway"){
        btn.disabled=false;
        btn.classList.remove('locked');
        btn.removeAttribute('title');
        btn.removeAttribute('aria-label');
      }
    });
    data.forEach(order=>{
      const isTakeaway=!!order.takeaway; const tableId=order.tableId ?? order.table ?? null;
      if(!isTakeaway && tableId!=null){
        const btn=document.querySelector(`.table-btn[data-id='${tableId}']`);
        if(btn){
          btn.disabled=true;
          btn.classList.add('locked');
          btn.title='Occupied';
          btn.setAttribute('aria-label','Table occupied');
        }
      }
    });
  }catch{/* ignore */}
}

/*function refreshOrdersIfOpen(){ if(orderModal.style.display==="flex"){ renderAllOrders(); } }
function startAutoSync(){
  lockPendingTablesOnLoad();
  refreshOrdersIfOpen();
  if(autoSyncInterval) clearInterval(autoSyncInterval);
  autoSyncInterval=setInterval(()=>{
    lockPendingTablesOnLoad();
    refreshOrdersIfOpen();
  }, 10000);
}*/

/* ===== Init ===== */
document.addEventListener("DOMContentLoaded",()=>{
  fetchMenus("all");
  updateCategoryIndicator();
  updateCatScrollButtons();
  lockPendingTablesOnLoad();
  startAutoSync();
});

/* ===== Date formatting (DD-MM-YYYY) ===== */
const pad = n => String(n).padStart(2, '0');
function formatDate(input){
  const d = new Date(input);
  if (Number.isNaN(d)) return '—';
  return `${pad(d.getDate())}-${pad(d.getMonth()+1)}-${d.getFullYear()}`;
}
function formatDateTime(input){
  const d = new Date(input);
  if (Number.isNaN(d)) return '—';
  return `${formatDate(d)} ${d.toLocaleTimeString()}`;
}
