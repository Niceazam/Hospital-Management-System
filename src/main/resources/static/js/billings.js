
const API_URL = "/api/billings";

const token = sessionStorage.getItem("hospitalToken");

let currentPage = 0;
const pageSize = 5;

let patientMode = false;
let allBills = [];
let currentBills = [];

const tableBody = document.getElementById("billingTableBody");
const billingModal = document.getElementById("billingModal");
const billingForm = document.getElementById("billingForm");

if (!token) {
    window.location.href = "/login";
}

// API helper
async function apiRequest(url, options = {}) {

    const response = await fetch(url, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${token}`,
            ...(options.headers || {})
        }
    });

    if (response.status === 401) {
        sessionStorage.removeItem("hospitalToken");
        window.location.href = "/login";
        throw new Error("Session expired. Please login again.");
    }

    let data = null;

    if (response.status !== 204) {
        const text = await response.text();

        if (text) {
            try {
                data = JSON.parse(text);
            } catch {
                data = text;
            }
        }
    }

    if (!response.ok) {
        const message =
            typeof data === "object" && data !== null
                ? data.message || "Request failed"
                : data || "Request failed";

        const error = new Error(message);
        error.status = response.status;
        throw error;
    }

    return data;
}

// Load billing records
async function loadBillings() {

    tableBody.innerHTML =
        `<tr><td colspan="6">Loading billing records...</td></tr>`;

    try {

        // First try the ADMIN API
        const data = await apiRequest(
            `${API_URL}/page?page=${currentPage}&size=${pageSize}&sortBy=id`
        );

        patientMode = false;

        currentBills = data.content || [];

        renderBills(currentBills);

        document.getElementById("adminActions").hidden = false;
        document.getElementById("actionsHeader").hidden = false;
        document.getElementById("pageInfo").textContent =
            `Page ${data.totalPages === 0 ? 0 : data.number + 1} of ${data.totalPages}`;

        document.getElementById("previousBtn").disabled =
            data.first || data.totalPages === 0;

        document.getElementById("nextBtn").disabled =
            data.last || data.totalPages === 0;

        document.getElementById("billingMessage").textContent =
            `${data.totalElements} billing record(s) found`;

    } catch (error) {

        if (error.status !== 403) {
            showMessage(error.message);
            return;
        }

        // PATIENT fallback
        try {

            patientMode = true;

            allBills = await apiRequest(`${API_URL}/my-billings`);

            currentBills = allBills;

            document.getElementById("adminActions").hidden = true;
            document.getElementById("actionsHeader").hidden = true;
            document.getElementById("previousBtn").disabled = true;
            document.getElementById("nextBtn").disabled = true;
            document.getElementById("pageInfo").textContent =
                "Patient View";

            document.getElementById("billingMessage").textContent =
                `${allBills.length} personal billing record(s) found`;

            renderBills(allBills);

        } catch (patientError) {
            showMessage(patientError.message);
        }
    }
}

// Display billing table
function renderBills(bills) {

    tableBody.innerHTML = "";

    if (!bills || bills.length === 0) {
        tableBody.innerHTML =
            `<tr><td colspan="6">No billing records found.</td></tr>`;
        return;
    }

    bills.forEach(bill => {

        const row = document.createElement("tr");

        const patientName =
            bill.patient?.name || "Patient information unavailable";

        const status = String(bill.paymentStatus || "UNKNOWN");
        const statusClass = getStatusClass(status);

        row.innerHTML = `
            <td>${bill.id}</td>
            <td>${escapeHTML(patientName)}</td>
            <td>₹${Number(bill.totalAmount).toFixed(2)}</td>
            <td>
                <span class="status-badge ${statusClass}">
                    ${escapeHTML(status)}
                </span>
            </td>
            <td>${escapeHTML(bill.paymentDate || "-")}</td>
            <td class="action-cell"></td>
        `;

        if (!patientMode) {

            const actionCell = row.querySelector(".action-cell");

            const editButton = document.createElement("button");
            editButton.className = "action-btn edit-btn";
            editButton.textContent = "Edit";
            editButton.addEventListener("click", () => openEditModal(bill));

            const deleteButton = document.createElement("button");
            deleteButton.className = "action-btn delete-btn";
            deleteButton.textContent = "Delete";
            deleteButton.addEventListener("click", () => deleteBilling(bill.id));

            actionCell.append(editButton, deleteButton);

        } else {
            row.querySelector(".action-cell").remove();
        }

        tableBody.appendChild(row);
    });
}

function getStatusClass(status) {

    switch (status.toUpperCase()) {
        case "PAID":
            return "status-paid";
        case "PENDING":
            return "status-pending";
        case "FAILED":
            return "status-failed";
        default:
            return "status-other";
    }
}

function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

function showMessage(message) {
    tableBody.innerHTML =
        `<tr><td colspan="6">${escapeHTML(message)}</td></tr>`;
}

// Load patients for the Create Bill form
async function loadPatients() {

    const patientSelect = document.getElementById("patientId");

    patientSelect.innerHTML =
        `<option value="">Loading patients...</option>`;

    try {

        const patients = await apiRequest("/api/patients");

        patientSelect.innerHTML =
            `<option value="">Select Patient</option>`;

        patients.forEach(patient => {

            const option = document.createElement("option");

            option.value = patient.id;
            option.textContent =
                `${patient.name} (ID: ${patient.id})`;

            patientSelect.appendChild(option);
        });

    } catch (error) {
        patientSelect.innerHTML =
            `<option value="">Unable to load patients</option>`;

        alert("Could not load patients: " + error.message);
    }
}

// Open create form
document.getElementById("addBillingBtn").addEventListener("click", async () => {

    billingForm.reset();

    document.getElementById("billingId").value = "";
    document.getElementById("modalTitle").textContent = "Create Bill";
    document.getElementById("patientGroup").hidden = false;

    await loadPatients();

    billingModal.hidden = false;
});

// Open edit form
function openEditModal(bill) {

    billingForm.reset();

    document.getElementById("billingId").value = bill.id;
    document.getElementById("modalTitle").textContent =
        `Edit Bill #${bill.id}`;

    document.getElementById("patientGroup").hidden = true;

    document.getElementById("totalAmount").value = bill.totalAmount;
    document.getElementById("paymentStatus").value =
        bill.paymentStatus || "";
    document.getElementById("paymentDate").value =
        bill.paymentDate || "";

    billingModal.hidden = false;
}

// Save create or update
billingForm.addEventListener("submit", async event => {

    event.preventDefault();

    const id = document.getElementById("billingId").value;

    const totalAmount =
        Number(document.getElementById("totalAmount").value);

    const paymentStatus =
        document.getElementById("paymentStatus").value;

    const paymentDate =
        document.getElementById("paymentDate").value;

    if (!Number.isFinite(totalAmount) || totalAmount <= 0) {
        alert("Total amount must be greater than zero.");
        return;
    }

    let url = API_URL;
    let method = "POST";

    let requestBody;

    if (id) {

        method = "PUT";
        url = `${API_URL}/${id}`;

        requestBody = {
            totalAmount,
            paymentStatus,
            paymentDate
        };

    } else {

        const patientId =
            Number(document.getElementById("patientId").value);

        if (!patientId) {
            alert("Please select a patient.");
            return;
        }

        requestBody = {
            patientId,
            totalAmount,
            paymentStatus,
            paymentDate
        };
    }

    try {

        await apiRequest(url, {
            method,
            body: JSON.stringify(requestBody)
        });

        alert(id
            ? "Bill updated successfully."
            : "Bill created successfully.");

        billingModal.hidden = true;
        await loadBillings();

    } catch (error) {
        alert("Billing operation failed: " + error.message);
    }
});

// Delete bill
async function deleteBilling(id) {

    if (!confirm(`Are you sure you want to delete bill #${id}?`)) {
        return;
    }

    try {

        await apiRequest(`${API_URL}/${id}`, {
            method: "DELETE"
        });

        alert("Bill deleted successfully.");

        await loadBillings();

    } catch (error) {
        alert("Delete failed: " + error.message);
    }
}

// Search by payment status
document.getElementById("searchBtn").addEventListener("click", async () => {

    const status = document.getElementById("statusFilter").value;

    if (!status) {
        currentPage = 0;
        await loadBillings();
        return;
    }

    try {

        const bills = await apiRequest(
            `${API_URL}/search?status=${encodeURIComponent(status)}`
        );

        renderBills(bills);

        document.getElementById("billingMessage").textContent =
            `${bills.length} bill(s) with status ${status}`;

        document.getElementById("previousBtn").disabled = true;
        document.getElementById("nextBtn").disabled = true;
        document.getElementById("pageInfo").textContent = "Search Results";

    } catch (error) {
        showMessage(error.message);
    }
});

// Reset search
document.getElementById("resetBtn").addEventListener("click", async () => {

    document.getElementById("statusFilter").value = "";
    currentPage = 0;

    await loadBillings();
});

// Pagination
document.getElementById("previousBtn").addEventListener("click", async () => {

    if (currentPage > 0) {
        currentPage--;
        await loadBillings();
    }
});

document.getElementById("nextBtn").addEventListener("click", async () => {

    currentPage++;
    await loadBillings();
});

// Modal close buttons
document.getElementById("closeModalBtn").addEventListener("click", () => {
    billingModal.hidden = true;
});

document.getElementById("cancelBtn").addEventListener("click", () => {
    billingModal.hidden = true;
});

// Logout
document.getElementById("logoutBtn").addEventListener("click", () => {

    sessionStorage.removeItem("hospitalToken");
    window.location.href = "/login";
});

// Initial load
loadBillings();
