function addOrderItemRow() {
    const container = document.getElementById('order-items-container');
    if (!container) return;
    const index = container.querySelectorAll('.order-item-row').length;
    const row = document.createElement('div');
    row.className = 'row g-2 mb-2 order-item-row';
    row.innerHTML = `
        <div class="col-md-4"><input type="text" name="items[${index}].productName" class="form-control" placeholder="Product Name" required></div>
        <div class="col-md-2"><input type="text" name="items[${index}].productSku" class="form-control" placeholder="SKU" required></div>
        <div class="col-md-2"><input type="number" name="items[${index}].quantity" class="form-control" placeholder="Qty" min="1" value="1" required></div>
        <div class="col-md-2"><input type="number" step="0.01" name="items[${index}].unitPrice" class="form-control" placeholder="Price" required></div>
        <div class="col-md-2"><input type="number" step="0.01" name="items[${index}].productWeight" class="form-control" placeholder="Weight (kg)" value="1.0"></div>
    `;
    container.appendChild(row);
}
