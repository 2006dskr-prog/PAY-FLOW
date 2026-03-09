let invoiceCounter = localStorage.getItem("invoiceCounter") || 1001;
document.getElementById("invoiceNo").innerText = invoiceCounter;
document.getElementById("invoiceDate").innerText = new Date().toLocaleDateString();

let items = [];
let subTotal = 0;

document.getElementById("addItem").addEventListener("click", () => {
    let code = itemCode.value;
    let name = itemName.value;
    let qty = Number(itemQty.value);
    let price = Number(itemPrice.value);

    if (!name || qty <= 0 || price <= 0) return alert("Invalid item");

    let total = qty * price;
    items.push({ code, name, qty, price, total });

    renderTable();
    clearInputs();
});

function renderTable() {
    let tbody = document.querySelector("#billTable tbody");
    tbody.innerHTML = "";
    subTotal = 0;

    items.forEach((item, index) => {
        subTotal += item.total;

        let row = `
        <tr>
            <td>${item.name}</td>
            <td>${item.code}</td>
            <td contenteditable="true" onblur="editQty(${index}, this)">${item.qty}</td>
            <td contenteditable="true" onblur="editPrice(${index}, this)">${item.price}</td>
            <td>₹${item.total}</td>
            <td><button onclick="editItem(${index})">✎</button></td>
            <td><button onclick="deleteItem(${index})">🗑</button></td>
        </tr>`;
        tbody.innerHTML += row;
    });

    updateTotals();
}

function editQty(i, el) {
    items[i].qty = Number(el.innerText);
    items[i].total = items[i].qty * items[i].price;
    renderTable();
}

function editPrice(i, el) {
    items[i].price = Number(el.innerText);
    items[i].total = items[i].qty * items[i].price;
    renderTable();
}

function deleteItem(i) {
    items.splice(i, 1);
    renderTable();
}

function updateTotals() {
    let discountPercent = Number(document.getElementById("discount").value) || 0;
    let taxPercent = Number(document.getElementById("taxType").value);

    let discountAmount = (subTotal * discountPercent) / 100;
    let taxable = subTotal - discountAmount;
    let taxAmount = (taxable * taxPercent) / 100;
    let grand = taxable + taxAmount;

    document.getElementById("subTotal").innerText = subTotal.toFixed(2);
    document.getElementById("discountAmount").innerText = discountAmount.toFixed(2);
    document.getElementById("taxAmount").innerText = taxAmount.toFixed(2);
    document.getElementById("grandTotal").innerText = grand.toFixed(2);
}

function clearInputs() {
    itemCode.value = "";
    itemName.value = "";
    itemQty.value = "";
    itemPrice.value = "";
};

document.getElementById("saveBill").addEventListener("click", () => {
    let bill = {
        invoice: invoiceCounter,
        date: new Date().toLocaleDateString(),
        customer: customerName.value,
        phone: customerPhone.value,
        items,
        total: document.getElementById("grandTotal").innerText
    };

    localStorage.setItem("bill_" + invoiceCounter, JSON.stringify(bill));
    invoiceCounter++;
    localStorage.setItem("invoiceCounter", invoiceCounter);

    alert("Bill Saved");
});

document.getElementById("loadBills").addEventListener("click", () => {
    let keys = Object.keys(localStorage).filter(k => k.startsWith("bill_"));
    alert("Saved Bills:\n" + keys.join("\n"));
});

document.getElementById("exportExcel").addEventListener("click", () => {
    let csv = "Item,Code,Qty,Price,Total\n";
    items.forEach(i => {
        csv += `${i.name},${i.code},${i.qty},${i.price},${i.total}\n`;
    });

    let blob = new Blob([csv], { type: "text/csv" });
    let link = document.createElement("a");
    link.href = URL.createObjectURL(blob);
    link.download = "bill.csv";
    link.click();
});