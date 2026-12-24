
const API_URL = "/api/medical-records";
const PATIENT_API = "/api/patients";

const token = sessionStorage.getItem("hospitalToken");

let records = [];
let patients = [];
let currentPage = 0;
const pageSize = 5;
let isPatient = false;
let userRole = "";

const form = document.getElementById("medicalRecordForm");
const tableBody = document.getElementById("recordsTableBody");
const message = document.getElementById("message");

if (!token) {
    window.location.href = "/login";
}

// Read role from JWT payload
function getUserRole() {
    try {
        const payload = JSON.parse(
            atob(token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/"))
        );

        const roleValue =
            payload.role ||
            payload.roles ||
            payload.authorities ||
            payload.userRole ||
            "";

        if (Array.isArray(roleValue)) {
            return roleValue.map(r =>
                typeof r === "string" ? r : r.authority
            ).join(" ").toUpperCase();
        }

        return String(roleValue).toUpperCase();

    } catch (error) {
        return "";
    }
}

userRole = getUserRole();

function authHeaders() {
    return {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
    };
}

function showMessage(text, success = false) {
    message.textContent = text;
    message.style.color = success ? "green" : "red";
}

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

function patientName(patient) {
    if (!patient) return "N/A";

    return patient.name ||
        [patient.firstName, patient.lastName].filter(Boolean).join(" ") ||
        patient.fullName ||
        "Patient #" + (patient.id ?? "");
}

// Load patients for ADMIN and DOCTOR
async function loadPatients() {
    try {
        const response = await fetch(PATIENT_API, {
            headers: authHeaders()
        });

        if (response.status === 401) {
            window.location.href = "/login";
            return;
        }

        if (response.status === 403) {
            isPatient = true;
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load patients");
        }

        patients = await response.json();

        const patientSelect = document.getElementById("patientId");

        patientSelect.innerHTML =
            '<option value="">Select Patient</option>';

        patients.forEach(patient => {
            const option = document.createElement("option");
            option.value = patient.id;
            option.textContent =
                patientName(patient) + " (ID: " + patient.id + ")";
            patientSelect.appendChild(option);
        });

    } catch (error) {
        showMessage(error.message);
    }
}

// Load medical records
async function loadRecords() {
    try {
        let response = await fetch(API_URL, {
            headers: authHeaders()
        });

        if (response.status === 401) {
            window.location.href = "/login";
            return;
        }

        // PATIENT cannot access all records.
        // Load only their own records instead.
        if (response.status === 403) {
            isPatient = true;

            response = await fetch(API_URL + "/my-records", {
                headers: authHeaders()
            });
        }

        if (!response.ok) {
            throw new Error("Unable to load medical records");
        }

        records = await response.json();

        if (!Array.isArray(records)) {
            throw new Error("Unexpected medical records response");
        }

        if (isPatient) {
            document.getElementById("recordFormSection").style.display = "none";
            document.getElementById("actionHeader").style.display = "none";
        } else {
            document.getElementById("recordFormSection").style.display = "block";
            document.getElementById("actionHeader").style.display = "table-cell";
        }

        renderRecords();

    } catch (error) {
        showMessage(error.message);
        tableBody.innerHTML =
            '<tr><td colspan="7">Unable to load records.</td></tr>';
    }
}

// Display records
function renderRecords() {
    const searchValue =
        document.getElementById("searchInput").value.toLowerCase();

    const filteredRecords = records.filter(record => {
        const name = patientName(record.patient).toLowerCase();

        return (
            name.includes(searchValue) ||
            String(record.id).includes(searchValue) ||
            String(record.diagnosis ?? "").toLowerCase().includes(searchValue) ||
            String(record.treatment ?? "").toLowerCase().includes(searchValue) ||
            String(record.prescription ?? "").toLowerCase().includes(searchValue)
        );
    });

    document.getElementById("totalRecords").textContent = records.length;

    const totalPages = Math.ceil(filteredRecords.length / pageSize);
    const startIndex = currentPage * pageSize;
    const displayedRecords =
        filteredRecords.slice(startIndex, startIndex + pageSize);

    tableBody.innerHTML = "";

    if (displayedRecords.length === 0) {
        tableBody.innerHTML =
            '<tr><td colspan="7">No medical records found.</td></tr>';
    }

    displayedRecords.forEach(record => {
        const row = document.createElement("tr");

        const actions = isPatient
            ? ""
            : `
                <button class="edit-btn"
                    onclick="editRecord(${Number(record.id)})">
                    Edit
                </button>
                ${userRole.includes("ADMIN") ? `
                <button class="delete-btn"
                    onclick="deleteRecord(${Number(record.id)})">
                    Delete
                </button>` : ""}
              `;

        row.innerHTML = `
            <td>${escapeHTML(record.id)}</td>
            <td>${escapeHTML(patientName(record.patient))}</td>
            <td>${escapeHTML(record.diagnosis)}</td>
            <td>${escapeHTML(record.treatment)}</td>
            <td>${escapeHTML(record.prescription)}</td>
            <td>${escapeHTML(record.recordDate)}</td>
            <td>${actions}</td>
        `;

        tableBody.appendChild(row);
    });

    document.getElementById("pageInfo").textContent =
        `Page ${totalPages === 0 ? 0 : currentPage + 1} of ${totalPages}`;

    document.getElementById("previousBtn").disabled = currentPage === 0;
    document.getElementById("nextBtn").disabled =
        currentPage >= totalPages - 1;
}

// Add or update medical record
form.addEventListener("submit", async function(event) {
    event.preventDefault();

    const recordId = document.getElementById("recordId").value;

    const record = {
        diagnosis: document.getElementById("diagnosis").value.trim(),
        treatment: document.getElementById("treatment").value.trim(),
        prescription: document.getElementById("prescription").value.trim(),
        recordDate: document.getElementById("recordDate").value
    };

    if (!record.diagnosis || !record.treatment ||
        !record.prescription || !record.recordDate) {
        showMessage("Please fill all required fields.");
        return;
    }

    if (!recordId) {
        const patientId = document.getElementById("patientId").value;

        if (!patientId) {
            showMessage("Please select a patient.");
            return;
        }

        record.patientId = Number(patientId);
    }

    try {
        const url = recordId
            ? API_URL + "/" + recordId
            : API_URL;

        const response = await fetch(url, {
            method: recordId ? "PUT" : "POST",
            headers: authHeaders(),
            body: JSON.stringify(record)
        });

        if (response.status === 401) {
            window.location.href = "/login";
            return;
        }

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Unable to save medical record");
        }

        showMessage(
            recordId
                ? "Medical record updated successfully!"
                : "Medical record added successfully!",
            true
        );

        resetForm();
        await loadRecords();

    } catch (error) {
        showMessage(error.message);
    }
});

// Edit record
function editRecord(id) {
    const record = records.find(item => item.id === id);

    if (!record) return;

    document.getElementById("recordId").value = record.id;
    document.getElementById("diagnosis").value = record.diagnosis || "";
    document.getElementById("treatment").value = record.treatment || "";
    document.getElementById("prescription").value = record.prescription || "";
    document.getElementById("recordDate").value = record.recordDate || "";

    // Hide patient dropdown during editing
    document.getElementById("patientGroup").style.display = "none";

    // Important: disable required validation for hidden dropdown
    document.getElementById("patientId").required = false;

    document.getElementById("formTitle").textContent = "Update Medical Record";
    document.getElementById("saveBtn").textContent = "Update Record";

    window.scrollTo({ top: 0, behavior: "smooth" });
}

// Delete record (ADMIN only)
async function deleteRecord(id) {
    if (!userRole.includes("ADMIN")) {
        showMessage("Only ADMIN can delete medical records.");
        return;
    }

    if (!confirm("Are you sure you want to delete this medical record?")) {
        return;
    }

    try {
        const response = await fetch(API_URL + "/" + id, {
            method: "DELETE",
            headers: authHeaders()
        });

        if (response.status === 401) {
            window.location.href = "/login";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to delete medical record");
        }

        showMessage("Medical record deleted successfully!", true);
        await loadRecords();

    } catch (error) {
        showMessage(error.message);
    }
}

// Reset form
function resetForm() {
    form.reset();

    document.getElementById("recordId").value = "";
    document.getElementById("patientGroup").style.display = "flex";

    // Restore required validation for adding records
    document.getElementById("patientId").required = true;

    document.getElementById("formTitle").textContent = "Add Medical Record";
    document.getElementById("saveBtn").textContent = "Save Record";
}

// Cancel button
document.getElementById("cancelBtn").addEventListener("click", function() {
    resetForm();
    showMessage("");
});

// Search
document.getElementById("searchInput").addEventListener("input", function() {
    currentPage = 0;
    renderRecords();
});

// Pagination
document.getElementById("previousBtn").addEventListener("click", function() {
    if (currentPage > 0) {
        currentPage--;
        renderRecords();
    }
});

document.getElementById("nextBtn").addEventListener("click", function() {
    const searchValue =
        document.getElementById("searchInput").value.toLowerCase();

    const filteredRecords = records.filter(record =>
        patientName(record.patient).toLowerCase().includes(searchValue) ||
        String(record.id).includes(searchValue) ||
        String(record.diagnosis ?? "").toLowerCase().includes(searchValue) ||
        String(record.treatment ?? "").toLowerCase().includes(searchValue) ||
        String(record.prescription ?? "").toLowerCase().includes(searchValue)
    );

    if ((currentPage + 1) * pageSize < filteredRecords.length) {
        currentPage++;
        renderRecords();
    }
});

// Logout
document.getElementById("logoutBtn").addEventListener("click", function() {
    sessionStorage.removeItem("hospitalToken");
    window.location.href = "/login";
});

// Initial loading
async function initializePage() {
    await loadPatients();
    await loadRecords();
}

initializePage();
