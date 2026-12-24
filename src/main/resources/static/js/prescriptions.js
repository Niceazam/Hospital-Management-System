
const API_URL = "/api/prescriptions";
const PATIENT_API = "/api/patients";
const DOCTOR_API = "/api/doctors";

const token = sessionStorage.getItem("hospitalToken");

const formSection = document.getElementById("formSection");
const prescriptionForm = document.getElementById("prescriptionForm");
const tableBody = document.getElementById("prescriptionTableBody");
const message = document.getElementById("message");

let prescriptions = [];
let patients = [];
let doctors = [];

// -------------------- AUTHENTICATION --------------------

function getRole() {
    if (!token) return "";

    try {
        const payload = JSON.parse(atob(token.split(".")[1]));

        if (Array.isArray(payload.authorities)) {
            return payload.authorities
                .map(item => typeof item === "string" ? item : item.authority)
                .join(",")
                .toUpperCase();
        }

        if (Array.isArray(payload.roles)) {
            return payload.roles.join(",").toUpperCase();
        }

        return String(payload.role || payload.userRole || "").toUpperCase();

    } catch (error) {
        console.error("Unable to read user role:", error);
        return "";
    }
}

function isAdmin() {
    return getRole().includes("ADMIN");
}

function authHeaders() {
    return {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
    };
}

async function apiRequest(url, options = {}) {

    const response = await fetch(url, {
        ...options,
        headers: {
            ...authHeaders(),
            ...(options.headers || {})
        }
    });

    const responseText = await response.text();

    if (!response.ok) {

        if (response.status === 401) {
            sessionStorage.removeItem("hospitalToken");
            window.location.href = "/login";
            throw new Error("Session expired. Please login again.");
        }

        if (response.status === 403) {
            throw new Error("Access denied. You do not have permission.");
        }

        throw new Error(
            responseText || "Request failed. HTTP " + response.status
        );
    }

    if (!responseText) return null;

    try {
        return JSON.parse(responseText);
    } catch {
        return responseText;
    }
}

// -------------------- MESSAGES --------------------

function showMessage(text, success = false) {

    message.textContent = text;

    message.style.color = success ? "#16803c" : "#b42318";
}

function hideForm() {

    formSection.classList.add("hidden");

    prescriptionForm.reset();

    document.getElementById("prescriptionId").value = "";

    document.getElementById("formTitle").textContent =
        "Add Prescription";
}

function showForm() {

    formSection.classList.remove("hidden");

    formSection.scrollIntoView({
        behavior: "smooth"
    });
}

// -------------------- HELPER METHODS --------------------

function extractList(data) {

    if (Array.isArray(data)) {
        return data;
    }

    if (data && Array.isArray(data.content)) {
        return data.content;
    }

    if (data && Array.isArray(data.data)) {
        return data.data;
    }

    return [];
}

function getPatientName(prescription) {

    const patient = prescription.patient;

    if (!patient) return "N/A";

    return patient.name ||
        patient.fullName ||
        patient.patientName ||
        patient.email ||
        "Patient " + (patient.id || "");
}

function getDoctorName(prescription) {

    const doctor = prescription.doctor;

    if (!doctor) return "N/A";

    return doctor.name ||
        doctor.fullName ||
        doctor.doctorName ||
        doctor.email ||
        "Doctor " + (doctor.id || "");
}

// -------------------- LOAD PATIENTS --------------------

async function loadPatients() {

    const data = await apiRequest(PATIENT_API);

    patients = extractList(data);

    const select = document.getElementById("patientId");

    select.innerHTML = '<option value="">Select Patient</option>';

    patients.forEach(patient => {

        const option = document.createElement("option");

        option.value = patient.id;

        option.textContent =
            patient.name ||
            patient.fullName ||
            patient.email ||
            "Patient " + patient.id;

        select.appendChild(option);
    });
}

// -------------------- LOAD DOCTORS --------------------

async function loadDoctors() {

    const data = await apiRequest(DOCTOR_API);

    doctors = extractList(data);

    const select = document.getElementById("doctorId");

    select.innerHTML = '<option value="">Select Doctor</option>';

    doctors.forEach(doctor => {

        const option = document.createElement("option");

        option.value = doctor.id;

        option.textContent =
            doctor.name ||
            doctor.fullName ||
            doctor.email ||
            "Doctor " + doctor.id;

        select.appendChild(option);
    });
}

// -------------------- LOAD PRESCRIPTIONS --------------------

async function loadPrescriptions() {

    try {

        showMessage("");

        tableBody.innerHTML =
            '<tr><td colspan="9">Loading prescriptions...</td></tr>';

        const data = await apiRequest(API_URL);

        prescriptions = extractList(data);

        renderPrescriptions();

    } catch (error) {

        console.error("Loading prescriptions error:", error);

        tableBody.innerHTML =
            '<tr><td colspan="9">Unable to load prescriptions.</td></tr>';

        showMessage(error.message);
    }
}

// -------------------- DISPLAY PRESCRIPTIONS --------------------

function renderPrescriptions() {

    const searchText =
        document.getElementById("searchInput").value.toLowerCase();

    const filtered = prescriptions.filter(prescription => {

        const values = [
            prescription.id,
            getPatientName(prescription),
            getDoctorName(prescription),
            prescription.medicineName,
            prescription.dosage,
            prescription.frequency,
            prescription.duration,
            prescription.prescriptionDate
        ];

        return values.some(value =>
            String(value ?? "").toLowerCase().includes(searchText)
        );
    });

    document.getElementById("totalPrescriptions").textContent =
        prescriptions.length;

    tableBody.innerHTML = "";

    if (filtered.length === 0) {

        tableBody.innerHTML =
            '<tr><td colspan="9">No prescriptions found.</td></tr>';

        return;
    }

    filtered.forEach(prescription => {

        const row = document.createElement("tr");

        const values = [
            prescription.id,
            getPatientName(prescription),
            getDoctorName(prescription),
            prescription.medicineName,
            prescription.dosage,
            prescription.frequency,
            prescription.duration,
            prescription.prescriptionDate
        ];

        values.forEach(value => {

            const cell = document.createElement("td");

            cell.textContent = value ?? "N/A";

            row.appendChild(cell);
        });

        const actions = document.createElement("td");

        if (isAdmin()) {

            const editButton = document.createElement("button");

            editButton.textContent = "Edit";
            editButton.className = "edit-btn";

            editButton.addEventListener("click", () => {
                editPrescription(prescription);
            });

            const deleteButton = document.createElement("button");

            deleteButton.textContent = "Delete";
            deleteButton.className = "delete-btn";

            deleteButton.addEventListener("click", () => {
                deletePrescription(prescription.id);
            });

            actions.appendChild(editButton);
            actions.appendChild(deleteButton);
        }

        row.appendChild(actions);

        tableBody.appendChild(row);
    });
}

// -------------------- ADD PRESCRIPTION --------------------

document.getElementById("addPrescriptionBtn")
    .addEventListener("click", () => {

        prescriptionForm.reset();

        document.getElementById("prescriptionId").value = "";

        document.getElementById("formTitle").textContent =
            "Add Prescription";

        showMessage("");

        showForm();
    });

// -------------------- EDIT PRESCRIPTION --------------------

function editPrescription(prescription) {

    document.getElementById("formTitle").textContent =
        "Edit Prescription";

    document.getElementById("prescriptionId").value =
        prescription.id;

    document.getElementById("patientId").value =
        prescription.patient?.id || "";

    document.getElementById("doctorId").value =
        prescription.doctor?.id || "";

    document.getElementById("medicineName").value =
        prescription.medicineName || "";

    document.getElementById("dosage").value =
        prescription.dosage || "";

    document.getElementById("frequency").value =
        prescription.frequency || "";

    document.getElementById("duration").value =
        prescription.duration || "";

    document.getElementById("prescriptionDate").value =
        prescription.prescriptionDate || "";

    showMessage("");

    showForm();
}

// -------------------- SAVE PRESCRIPTION --------------------

prescriptionForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const id = document.getElementById("prescriptionId").value;

    const prescriptionData = {

        patientId: Number(
            document.getElementById("patientId").value
        ),

        doctorId: Number(
            document.getElementById("doctorId").value
        ),

        medicineName:
            document.getElementById("medicineName").value.trim(),

        dosage:
            document.getElementById("dosage").value.trim(),

        frequency:
            document.getElementById("frequency").value.trim(),

        duration:
            document.getElementById("duration").value.trim(),

        prescriptionDate:
            document.getElementById("prescriptionDate").value
    };

    try {

        const result = await apiRequest(
            id ? `${API_URL}/${id}` : API_URL,
            {
                method: id ? "PUT" : "POST",
                body: JSON.stringify(prescriptionData)
            }
        );

        hideForm();

        showMessage(
            id
                ? "Prescription updated successfully."
                : "Prescription created successfully.",
            true
        );

        await loadPrescriptions();

    } catch (error) {

        console.error("Save prescription error:", error);

        showMessage(error.message);
    }
});

// -------------------- DELETE PRESCRIPTION --------------------

async function deletePrescription(id) {

    const confirmed = confirm(
        "Are you sure you want to delete this prescription?"
    );

    if (!confirmed) return;

    try {

        await apiRequest(`${API_URL}/${id}`, {
            method: "DELETE"
        });

        showMessage(
            "Prescription deleted successfully.",
            true
        );

        await loadPrescriptions();

    } catch (error) {

        console.error("Delete prescription error:", error);

        showMessage(error.message);
    }
}

// -------------------- CANCEL FORM --------------------

document.getElementById("cancelBtn")
    .addEventListener("click", () => {

        hideForm();

        showMessage("");
    });

// -------------------- SEARCH --------------------

document.getElementById("searchInput")
    .addEventListener("input", renderPrescriptions);

// -------------------- LOGOUT --------------------

document.getElementById("logoutBtn")
    .addEventListener("click", () => {

        sessionStorage.removeItem("hospitalToken");

        window.location.href = "/login";
    });

// -------------------- INITIALIZE PAGE --------------------

async function initializePage() {

    if (!token) {

        window.location.href = "/login";

        return;
    }

    if (!isAdmin()) {

        document.querySelector("main").innerHTML = `
            <h2>Access Denied</h2>
            <p>This management page is available only to administrators.</p>
        `;

        return;
    }

    try {

        await Promise.all([
            loadPatients(),
            loadDoctors()
        ]);

        await loadPrescriptions();

    } catch (error) {

        console.error("Page initialization error:", error);

        showMessage(error.message);
    }
}

initializePage();
