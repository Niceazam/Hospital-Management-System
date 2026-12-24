
const token = sessionStorage.getItem("hospitalToken");

const tableBody = document.getElementById("patientTableBody");
const patientForm = document.getElementById("patientForm");
const formContainer = document.getElementById("patientFormContainer");
const message = document.getElementById("message");

const patientCount = document.getElementById("patientCount");
const pageInfo = document.getElementById("pageInfo");

const addButton = document.getElementById("addPatientButton");
const searchButton = document.getElementById("searchButton");
const resetButton = document.getElementById("resetButton");
const refreshButton = document.getElementById("refreshButton");

let currentPage = 0;
const pageSize = 5;
let totalPages = 0;
let currentSearch = "";

// Check login
if (!token) {
    window.location.replace("/login");
}

// API request helper
async function apiRequest(url, options = {}) {

    const response = await fetch(url, {
        ...options,
        headers: {
            "Authorization": "Bearer " + token,
            "Content-Type": "application/json",
            ...options.headers
        }
    });

    const responseText = await response.text();

    let data = null;

    if (responseText) {
        try {
            data = JSON.parse(responseText);
        } catch {
            data = responseText;
        }
    }

    if (response.status === 401) {
        sessionStorage.removeItem("hospitalToken");
        window.location.replace("/login");
        throw new Error("Your login session has expired.");
    }

    if (!response.ok) {
        const errorMessage =
            typeof data === "object" && data !== null
                ? data.message || data.error || "Request failed."
                : data || "Request failed.";

        if (response.status === 403) {
            throw new Error(
                "Access denied. Only ADMIN can add, update or delete patients."
            );
        }

        throw new Error(errorMessage);
    }

    return data;
}

// Display messages
function showMessage(text, type) {
    message.textContent = text;
    message.className = "patient-message " + type;

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });
}

function clearMessage() {
    message.textContent = "";
    message.className = "patient-message";
}

// Format table cell safely
function createCell(value) {
    const cell = document.createElement("td");
    cell.textContent = value ?? "";
    return cell;
}

// Load patient records
async function loadPatients(page = 0) {

    currentPage = page;
    clearMessage();

    tableBody.innerHTML = `
        <tr>
            <td colspan="8" class="empty-row">Loading patients...</td>
        </tr>
    `;

    try {

        let patients = [];

        if (currentSearch) {

            // Search by patient name
            const data = await apiRequest(
                "/api/patients/search?name=" +
                encodeURIComponent(currentSearch)
            );

            patients = Array.isArray(data) ? data : [];

            totalPages = 1;
            patientCount.textContent = patients.length;
            pageInfo.textContent = "Search Results: " + patients.length;

            document.getElementById("previousButton").disabled = true;
            document.getElementById("nextButton").disabled = true;

        } else {

            // Pagination
            const data = await apiRequest(
                `/api/patients/page?page=${currentPage}&size=${pageSize}&sortBy=id`
            );

            patients = data.content || [];

            totalPages = data.totalPages || 0;

            patientCount.textContent =
                (data.totalElements ?? patients.length).toLocaleString("en-IN");

            pageInfo.textContent =
                `Page ${currentPage + 1} of ${Math.max(totalPages, 1)}`;

            document.getElementById("previousButton").disabled =
                currentPage <= 0;

            document.getElementById("nextButton").disabled =
                currentPage >= totalPages - 1;
        }

        displayPatients(patients);

    } catch (error) {

        tableBody.innerHTML = `
            <tr>
                <td colspan="8" class="empty-row">
                    Unable to load patients.
                </td>
            </tr>
        `;

        showMessage(error.message, "error");
    }
}

// Display patient table
function displayPatients(patients) {

    tableBody.innerHTML = "";

    if (patients.length === 0) {

        tableBody.innerHTML = `
            <tr>
                <td colspan="8" class="empty-row">
                    No patients found.
                </td>
            </tr>
        `;

        return;
    }

    patients.forEach(patient => {

        const row = document.createElement("tr");

        row.appendChild(createCell(patient.id));
        row.appendChild(createCell(patient.name));
        row.appendChild(createCell(patient.age));
        row.appendChild(createCell(patient.gender));
        row.appendChild(createCell(patient.email));
        row.appendChild(createCell(patient.phoneNumber));
        row.appendChild(createCell(patient.address));

        const actionCell = document.createElement("td");

        const editButton = document.createElement("button");
        editButton.textContent = "Edit";
        editButton.className = "action-button edit-button";

        editButton.addEventListener("click", () => {
            editPatient(patient);
        });

        const deleteButton = document.createElement("button");
        deleteButton.textContent = "Delete";
        deleteButton.className = "action-button delete-button";

        deleteButton.addEventListener("click", () => {
            deletePatient(patient.id);
        });

        actionCell.appendChild(editButton);
        actionCell.appendChild(deleteButton);

        row.appendChild(actionCell);

        tableBody.appendChild(row);
    });
}

// Open Add Patient form
addButton.addEventListener("click", function () {

    patientForm.reset();

    document.getElementById("patientId").value = "";
    document.getElementById("formHeading").textContent = "Add New Patient";
    document.getElementById("saveButton").textContent = "Save Patient";

    formContainer.hidden = false;
    clearMessage();

    formContainer.scrollIntoView({
        behavior: "smooth"
    });
});

// Close form
function closeForm() {
    formContainer.hidden = true;
    patientForm.reset();
}

document.getElementById("closeFormButton").addEventListener("click", closeForm);
document.getElementById("cancelButton").addEventListener("click", closeForm);

// Edit patient
function editPatient(patient) {

    document.getElementById("patientId").value = patient.id;
    document.getElementById("patientName").value = patient.name ?? "";
    document.getElementById("patientAge").value = patient.age ?? "";
    document.getElementById("patientGender").value = patient.gender ?? "";
    document.getElementById("patientEmail").value = patient.email ?? "";
    document.getElementById("patientPhone").value = patient.phoneNumber ?? "";
    document.getElementById("patientAddress").value = patient.address ?? "";

    document.getElementById("formHeading").textContent = "Update Patient";
    document.getElementById("saveButton").textContent = "Update Patient";

    formContainer.hidden = false;

    formContainer.scrollIntoView({
        behavior: "smooth"
    });

    clearMessage();
}

// Add or update patient
patientForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const id = document.getElementById("patientId").value;

    const patient = {
        name: document.getElementById("patientName").value.trim(),
        age: Number(document.getElementById("patientAge").value),
        gender: document.getElementById("patientGender").value,
        email: document.getElementById("patientEmail").value.trim(),
        phoneNumber: document.getElementById("patientPhone").value.trim(),
        address: document.getElementById("patientAddress").value.trim()
    };

    const saveButton = document.getElementById("saveButton");

    saveButton.disabled = true;
    saveButton.textContent = "Saving...";

    try {

        if (id) {

            // Update patient
            await apiRequest(`/api/patients/${id}`, {
                method: "PUT",
                body: JSON.stringify(patient)
            });

            closeForm();
            currentSearch = "";
            document.getElementById("searchInput").value = "";

            showMessage("Patient updated successfully!", "success");

        } else {

            // Add patient
            await apiRequest("/api/patients", {
                method: "POST",
                body: JSON.stringify(patient)
            });

            closeForm();
            currentSearch = "";
            document.getElementById("searchInput").value = "";

            showMessage("Patient added successfully!", "success");
        }

        await loadPatients(0);

    } catch (error) {

        showMessage(error.message, "error");

    } finally {

        saveButton.disabled = false;
        saveButton.textContent = id ? "Update Patient" : "Save Patient";
    }
});

// Delete patient
async function deletePatient(id) {

    const confirmed = confirm(
        "Are you sure you want to delete patient ID " + id + "?"
    );

    if (!confirmed) {
        return;
    }

    try {

        await apiRequest(`/api/patients/${id}`, {
            method: "DELETE"
        });

        showMessage("Patient deleted successfully!", "success");

        if (currentSearch) {
            await loadPatients(0);
        } else {
            await loadPatients(currentPage);
        }

    } catch (error) {

        showMessage(error.message, "error");
    }
}

// Search
async function searchPatients() {

    currentSearch = document.getElementById("searchInput").value.trim();

    await loadPatients(0);
}

searchButton.addEventListener("click", searchPatients);

document.getElementById("searchInput").addEventListener("keydown", function (event) {
    if (event.key === "Enter") {
        searchPatients();
    }
});

// Reset search
resetButton.addEventListener("click", async function () {

    document.getElementById("searchInput").value = "";

    currentSearch = "";

    await loadPatients(0);
});

// Pagination
document.getElementById("previousButton").addEventListener("click", function () {

    if (currentPage > 0) {
        loadPatients(currentPage - 1);
    }
});

document.getElementById("nextButton").addEventListener("click", function () {

    if (currentPage < totalPages - 1) {
        loadPatients(currentPage + 1);
    }
});

// Logout
document.getElementById("logoutButton").addEventListener("click", function () {

    sessionStorage.removeItem("hospitalToken");

    window.location.replace("/login");
});

// Initial load
if (token) {
    loadPatients(0);
}
