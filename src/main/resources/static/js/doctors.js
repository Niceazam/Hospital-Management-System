
const token = sessionStorage.getItem("hospitalToken");

if (!token) {
    window.location.href = "/login";
}

const API_URL = "/api/doctors";
const pageSize = 5;

let currentPage = 0;
let searchMode = false;

const tableBody = document.getElementById("doctorTableBody");
const formSection = document.getElementById("doctorFormSection");
const doctorForm = document.getElementById("doctorForm");
const message = document.getElementById("message");

async function apiRequest(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${token}`,
            ...(options.headers || {})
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
        window.location.href = "/login";
        throw new Error("Your session has expired. Please log in again.");
    }

    if (!response.ok) {
        throw new Error(
            typeof data === "string"
                ? data
                : data?.message || data?.error || `Request failed: ${response.status}`
        );
    }

    return data;
}

function showMessage(text, type = "success") {
    message.textContent = text;
    message.className = `message ${type}`;
}

function clearMessage() {
    message.textContent = "";
    message.className = "message";
}

function addCell(row, value) {
    const cell = document.createElement("td");
    cell.textContent = value ?? "-";
    row.appendChild(cell);
    return cell;
}

function displayDoctors(doctors) {
    tableBody.replaceChildren();

    if (!doctors || doctors.length === 0) {
        const row = document.createElement("tr");
        const cell = document.createElement("td");
        cell.colSpan = 7;
        cell.textContent = "No doctors found.";
        row.appendChild(cell);
        tableBody.appendChild(row);
        return;
    }

    doctors.forEach(doctor => {
        const row = document.createElement("tr");

        addCell(row, doctor.id);
        addCell(row, doctor.name);
        addCell(row, doctor.specialization);
        addCell(row, doctor.email);
        addCell(row, doctor.phoneNumber);
        addCell(row, doctor.qualification);

        const actionCell = document.createElement("td");
        const actions = document.createElement("div");
        actions.className = "action-buttons";

        const editButton = document.createElement("button");
        editButton.textContent = "Edit";
        editButton.className = "edit-btn";
        editButton.addEventListener("click", () => editDoctor(doctor));

        const deleteButton = document.createElement("button");
        deleteButton.textContent = "Delete";
        deleteButton.className = "delete-btn";
        deleteButton.addEventListener("click", () => deleteDoctor(doctor.id));

        actions.append(editButton, deleteButton);
        actionCell.appendChild(actions);
        row.appendChild(actionCell);

        tableBody.appendChild(row);
    });
}

async function loadDoctors() {
    searchMode = false;
    clearMessage();

    try {
        const data = await apiRequest(
            `${API_URL}/page?page=${currentPage}&size=${pageSize}&sortBy=id`
        );

        displayDoctors(data.content);
        document.getElementById("doctorCount").textContent =
            `Total Doctors: ${data.totalElements}`;

        document.getElementById("pageInfo").textContent =
            `Page ${data.totalPages === 0 ? 0 : data.number + 1} of ${data.totalPages}`;

        document.getElementById("prevBtn").disabled =
            data.first || data.totalPages === 0;

        document.getElementById("nextBtn").disabled =
            data.last || data.totalPages === 0;

    } catch (error) {
        showMessage(error.message, "error");
        tableBody.replaceChildren();
        document.getElementById("doctorCount").textContent = "Unable to load";
    }
}

async function searchDoctors() {
    const specialization =
        document.getElementById("searchInput").value.trim();

    if (!specialization) {
        showMessage("Please enter a specialization to search.", "error");
        return;
    }

    clearMessage();
    searchMode = true;

    try {
        const data = await apiRequest(
            `${API_URL}/search?specialization=${encodeURIComponent(specialization)}`
        );

        displayDoctors(data);
        document.getElementById("doctorCount").textContent =
            `Search Results: ${data.length}`;

        document.getElementById("pageInfo").textContent = "Search results";
        document.getElementById("prevBtn").disabled = true;
        document.getElementById("nextBtn").disabled = true;

    } catch (error) {
        showMessage(error.message, "error");
    }
}

function openAddForm() {
    clearMessage();
    doctorForm.reset();
    document.getElementById("doctorId").value = "";
    document.getElementById("formTitle").textContent = "Add New Doctor";
    document.getElementById("saveBtn").textContent = "Save Doctor";
    formSection.classList.remove("hidden");
    formSection.scrollIntoView({ behavior: "smooth" });
}

function editDoctor(doctor) {
    clearMessage();

    document.getElementById("doctorId").value = doctor.id;
    document.getElementById("name").value = doctor.name || "";
    document.getElementById("specialization").value =
        doctor.specialization || "";
    document.getElementById("email").value = doctor.email || "";
    document.getElementById("phoneNumber").value =
        doctor.phoneNumber || "";
    document.getElementById("qualification").value =
        doctor.qualification || "";

    document.getElementById("formTitle").textContent = "Edit Doctor";
    document.getElementById("saveBtn").textContent = "Update Doctor";

    formSection.classList.remove("hidden");
    formSection.scrollIntoView({ behavior: "smooth" });
}

doctorForm.addEventListener("submit", async function(event) {
    event.preventDefault();
    clearMessage();

    const doctorId = document.getElementById("doctorId").value;

    const doctor = {
        name: document.getElementById("name").value.trim(),
        specialization: document.getElementById("specialization").value.trim(),
        email: document.getElementById("email").value.trim(),
        phoneNumber: document.getElementById("phoneNumber").value.trim(),
        qualification: document.getElementById("qualification").value.trim()
    };

    try {
        if (doctorId) {
            await apiRequest(`${API_URL}/${doctorId}`, {
                method: "PUT",
                body: JSON.stringify(doctor)
            });

            showMessage("Doctor updated successfully!");
        } else {
            await apiRequest(API_URL, {
                method: "POST",
                body: JSON.stringify(doctor)
            });

            showMessage("Doctor added successfully!");
        }

        formSection.classList.add("hidden");
        doctorForm.reset();
        currentPage = 0;
        await loadDoctors();

    } catch (error) {
        showMessage(error.message, "error");
    }
});

async function deleteDoctor(id) {
    if (!confirm(`Are you sure you want to delete doctor ID ${id}?`)) {
        return;
    }

    clearMessage();

    try {
        await apiRequest(`${API_URL}/${id}`, {
            method: "DELETE"
        });

        showMessage("Doctor deleted successfully!");

        if (searchMode) {
            await searchDoctors();
        } else {
            await loadDoctors();
        }

    } catch (error) {
        showMessage(error.message, "error");
    }
}

document.getElementById("addDoctorBtn")
    .addEventListener("click", openAddForm);

document.getElementById("cancelBtn")
    .addEventListener("click", () => {
        formSection.classList.add("hidden");
        doctorForm.reset();
        clearMessage();
    });

document.getElementById("searchBtn")
    .addEventListener("click", searchDoctors);

document.getElementById("searchInput")
    .addEventListener("keydown", event => {
        if (event.key === "Enter") {
            searchDoctors();
        }
    });

document.getElementById("resetBtn")
    .addEventListener("click", () => {
        document.getElementById("searchInput").value = "";
        currentPage = 0;
        loadDoctors();
    });

document.getElementById("prevBtn")
    .addEventListener("click", () => {
        if (currentPage > 0) {
            currentPage--;
            loadDoctors();
        }
    });

document.getElementById("nextBtn")
    .addEventListener("click", () => {
        currentPage++;
        loadDoctors();
    });

document.getElementById("logoutBtn")
    .addEventListener("click", () => {
        sessionStorage.removeItem("hospitalToken");
        window.location.href = "/login";
    });

loadDoctors();
