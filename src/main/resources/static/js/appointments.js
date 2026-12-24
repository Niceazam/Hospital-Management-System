
// ============================================
// APPOINTMENT MANAGEMENT
// ADMIN / DOCTOR / PATIENT
// ============================================

// 1. AUTHENTICATION

const token = sessionStorage.getItem("hospitalToken");

if (!token) {
    window.location.replace("/login");
}

function getUserRole() {
    try {
        if (!token) return "";

        const parts = token.split(".");
        if (parts.length !== 3) return "";

        const base64 = parts[1]
            .replace(/-/g, "+")
            .replace(/_/g, "/")
            .padEnd(Math.ceil(parts[1].length / 4) * 4, "=");

        const payload = JSON.parse(atob(base64));

        let role = payload.role || "";

        if (!role && Array.isArray(payload.authorities)) {
            role = payload.authorities[0]?.authority || "";
        }

        return String(role)
            .replace("ROLE_", "")
            .toUpperCase();

    } catch (error) {
        console.error("JWT role error:", error);
        return "";
    }
}

const userRole = getUserRole();

const adminMode = userRole === "ADMIN";
const doctorMode = userRole === "DOCTOR";
const patientMode = userRole === "PATIENT";

const API_URL = "/api/appointments";
const DOCTOR_URL = "/api/doctors";
const PAGE_SIZE = 5;

let currentPage = 0;
let currentAppointments = [];
let allLoadedAppointments = [];

// 2. HTML ELEMENTS

const tableBody = document.getElementById("appointmentTableBody");
const message = document.getElementById("message");

function element(id) {
    return document.getElementById(id);
}

function setText(id, value) {
    const el = element(id);
    if (el) el.textContent = value;
}

function setHidden(id, hidden) {
    const el = element(id);
    if (el) el.classList.toggle("hidden", hidden);
}

// 3. API REQUEST

async function apiRequest(url, options = {}) {

    const headers = {
        Authorization: `Bearer ${token}`,
        ...(options.headers || {})
    };

    if (options.body && !headers["Content-Type"]) {
        headers["Content-Type"] = "application/json";
    }

    const response = await fetch(url, {
        ...options,
        headers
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

        throw new Error("Session expired. Please log in again.");
    }

    if (!response.ok) {
        throw new Error(
            typeof data === "string"
                ? data
                : data?.message ||
                  data?.error ||
                  `Request failed with status ${response.status}`
        );
    }

    return data;
}

// 4. MESSAGES

function showMessage(text, type = "success") {

    if (!message) {
        alert(text);
        return;
    }

    message.textContent = text;
    message.className = `message ${type}`;
}

function clearMessage() {

    if (!message) return;

    message.textContent = "";
    message.className = "message";
}

// 5. TABLE HELPERS

function addCell(row, value) {

    const cell = document.createElement("td");

    cell.textContent =
        value === null || value === undefined || value === ""
            ? "-"
            : value;

    row.appendChild(cell);

    return cell;
}

// 6. DISPLAY APPOINTMENTS

function displayAppointments(appointments) {

    if (!tableBody) {
        console.error("appointmentTableBody not found in HTML");
        return;
    }

    tableBody.replaceChildren();

    currentAppointments = Array.isArray(appointments)
        ? appointments
        : [];

    if (currentAppointments.length === 0) {

        const row = document.createElement("tr");
        const cell = document.createElement("td");

        cell.colSpan = 8;
        cell.textContent = "No appointments found.";

        row.appendChild(cell);
        tableBody.appendChild(row);

        return;
    }

    currentAppointments.forEach(appointment => {

        const row = document.createElement("tr");

        addCell(row, appointment.id);
        addCell(row, appointment.patient?.name);
        addCell(row, appointment.doctor?.name);
        addCell(row, appointment.appointmentDate);
        addCell(row, appointment.appointmentTime);
        addCell(row, appointment.reason);
        addCell(row, appointment.status);

        const actionCell = document.createElement("td");

        // ADMIN ACTIONS

        if (adminMode) {

            const actions = document.createElement("div");
            actions.className = "action-buttons";

            const editButton = document.createElement("button");

            editButton.type = "button";
            editButton.textContent = "Edit";
            editButton.className = "edit-btn";

            editButton.addEventListener("click", () => {
                openEditForm(appointment);
            });

            const deleteButton = document.createElement("button");

            deleteButton.type = "button";
            deleteButton.textContent = "Delete";
            deleteButton.className = "delete-btn";

            deleteButton.addEventListener("click", () => {
                deleteAppointment(appointment.id);
            });

            actions.append(editButton, deleteButton);
            actionCell.appendChild(actions);
        }

        // PATIENT CANCELLATION

        else if (
            patientMode &&
            String(appointment.status).toUpperCase() === "BOOKED"
        ) {

            const cancelButton = document.createElement("button");

            cancelButton.type = "button";
            cancelButton.textContent = "Cancel";
            cancelButton.className = "delete-btn";

            cancelButton.addEventListener("click", () => {
                cancelPatientAppointment(appointment.id);
            });

            actionCell.appendChild(cancelButton);
        }

        // DOCTOR AND OTHER STATUSES

        else {
            actionCell.textContent = "—";
        }

        row.appendChild(actionCell);
        tableBody.appendChild(row);
    });
}

// 7. LOAD DOCTORS

async function loadDoctors() {

    try {

        const doctors = await apiRequest(DOCTOR_URL);

        const selects = [
            element("doctorId"),
            element("editDoctorId")
        ].filter(Boolean);

        selects.forEach(select => {

            select.replaceChildren();

            const placeholder = document.createElement("option");

            placeholder.value = "";
            placeholder.textContent = "Select a doctor";

            select.appendChild(placeholder);

            (Array.isArray(doctors) ? doctors : []).forEach(doctor => {

                const option = document.createElement("option");

                option.value = doctor.id;
                option.textContent =
                    `${doctor.name} - ${doctor.specialization || ""}`;

                select.appendChild(option);
            });
        });

    } catch (error) {

        showMessage("Could not load doctors: " + error.message, "error");
    }
}

// 8. LOAD APPOINTMENTS

async function loadAppointments() {

    clearMessage();

    setHidden("bookingSection", true);
    setHidden("editSection", true);

    if (tableBody) {

        tableBody.replaceChildren();

        const row = document.createElement("tr");
        const cell = document.createElement("td");

        cell.colSpan = 8;
        cell.textContent = "Loading appointments...";

        row.appendChild(cell);
        tableBody.appendChild(row);
    }

    try {

        let appointments = [];

        // ADMIN

        if (adminMode) {

            const data = await apiRequest(
                `${API_URL}/page?page=${currentPage}&size=${PAGE_SIZE}&sortBy=id`
            );

            appointments = Array.isArray(data?.content)
                ? data.content
                : [];

            allLoadedAppointments = appointments;

            setHidden("bookBtn", true);
            setHidden("statusSearch", false);
            setHidden("searchInput", false);
            setHidden("searchBtn", false);
            setHidden("resetBtn", false);
            setHidden("prevBtn", false);
            setHidden("nextBtn", false);

            setText(
                "appointmentCount",
                `Total Appointments: ${data.totalElements ?? appointments.length}`
            );

            setText(
                "pageInfo",
                `Page ${
                    data.totalPages === 0
                        ? 0
                        : (data.number ?? 0) + 1
                } of ${data.totalPages ?? 0}`
            );

            const prev = element("prevBtn");
            const next = element("nextBtn");

            if (prev) {
                prev.disabled = Boolean(data.first) || data.totalPages === 0;
            }

            if (next) {
                next.disabled = Boolean(data.last) || data.totalPages === 0;
            }
        }

        // DOCTOR

        else if (doctorMode) {

            appointments = await apiRequest(
                `${API_URL}/my-doctor-appointments`
            );

            if (!Array.isArray(appointments)) {
                appointments = [];
            }

            allLoadedAppointments = appointments;

            setHidden("bookBtn", true);
            setHidden("statusSearch", false);
            setHidden("searchInput", false);
            setHidden("searchBtn", false);
            setHidden("resetBtn", false);
            setHidden("prevBtn", true);
            setHidden("nextBtn", true);

            setText(
                "appointmentCount",
                `My Appointments: ${appointments.length}`
            );

            setText("pageInfo", "Your appointments");
        }

        // PATIENT: AMIT

        else if (patientMode) {

            // IMPORTANT:
            // Patient must use my-appointments endpoint.
            // Never call the Admin pagination endpoint here.

            appointments = await apiRequest(
                `${API_URL}/my-appointments`
            );

            if (!Array.isArray(appointments)) {
                appointments = [];
            }

            allLoadedAppointments = appointments;

            setHidden("bookBtn", false);
            setHidden("statusSearch", true);
            setHidden("searchInput", true);
            setHidden("searchBtn", true);
            setHidden("resetBtn", true);
            setHidden("prevBtn", true);
            setHidden("nextBtn", true);

            setText(
                "appointmentCount",
                `My Appointments: ${appointments.length}`
            );

            setText("pageInfo", "Your appointments");
        }

        else {

            throw new Error(
                "Account role could not be identified. Please log in again."
            );
        }

        displayAppointments(appointments);

    } catch (error) {

        if (tableBody) {
            tableBody.replaceChildren();
        }

        showMessage(
            "Could not load appointments: " + error.message,
            "error"
        );

        setText("appointmentCount", "Appointments unavailable");
        setText("pageInfo", "");
    }
}

// 9. SEARCH

async function searchAppointments() {

    if (patientMode) return;

    const status = element("statusSearch")?.value || "";

    const searchText = (
        element("searchInput")?.value || ""
    ).trim().toLowerCase();

    clearMessage();

    if (!status && !searchText) {

        currentPage = 0;
        await loadAppointments();

        return;
    }

    try {

        const source = adminMode
            ? await apiRequest(API_URL)
            : allLoadedAppointments;

        const filtered = (
            Array.isArray(source) ? source : []
        ).filter(appointment => {

            const patientName =
                appointment.patient?.name || "";

            const patientEmail =
                appointment.patient?.email || "";

            const doctorName =
                appointment.doctor?.name || "";

            const reason =
                appointment.reason || "";

            const matchesText =
                !searchText ||
                patientName.toLowerCase().includes(searchText) ||
                patientEmail.toLowerCase().includes(searchText) ||
                doctorName.toLowerCase().includes(searchText) ||
                reason.toLowerCase().includes(searchText);

            const matchesStatus =
                !status ||
                String(appointment.status).toUpperCase() ===
                status.toUpperCase();

            return matchesText && matchesStatus;
        });

        displayAppointments(filtered);

        setText(
            "appointmentCount",
            `Search Results: ${filtered.length}`
        );

        setText("pageInfo", "Search results");

        if (element("prevBtn")) {
            element("prevBtn").disabled = true;
        }

        if (element("nextBtn")) {
            element("nextBtn").disabled = true;
        }

        if (filtered.length === 0) {
            showMessage("No matching appointments found.", "error");
        }

    } catch (error) {

        showMessage("Search failed: " + error.message, "error");
    }
}

// 10. PATIENT BOOKING FORM

function openBookingForm() {

    if (!patientMode) {
        showMessage("Only patients can book appointments.", "error");
        return;
    }

    clearMessage();

    element("bookingForm")?.reset();

    setHidden("bookingSection", false);

    element("bookingSection")?.scrollIntoView({
        behavior: "smooth"
    });
}

async function bookAppointment(event) {

    event.preventDefault();

    if (!patientMode) {
        showMessage("Only patients can book appointments.", "error");
        return;
    }

    clearMessage();

    const doctorId = Number(element("doctorId")?.value);

    const appointmentDate =
        element("appointmentDate")?.value;

    const appointmentTime =
        element("appointmentTime")?.value;

    const reason =
        (element("reason")?.value || "").trim();

    if (
        !doctorId ||
        !appointmentDate ||
        !appointmentTime ||
        !reason
    ) {

        showMessage(
            "Please complete all appointment fields.",
            "error"
        );

        return;
    }

    const request = {
        doctorId,
        appointmentDate,
        appointmentTime,
        reason
    };

    try {

        await apiRequest(API_URL, {
            method: "POST",
            body: JSON.stringify(request)
        });

        element("bookingForm")?.reset();

        setHidden("bookingSection", true);

        showMessage("Appointment booked successfully!");

        await loadAppointments();

    } catch (error) {

        showMessage(error.message, "error");
    }
}

// 11. ADMIN EDIT

function openEditForm(appointment) {

    if (!adminMode) {
        showMessage("You are not authorized to edit appointments.", "error");
        return;
    }

    clearMessage();

    const fields = {
        editId: appointment.id,
        editDoctorId: appointment.doctor?.id || "",
        editDate: appointment.appointmentDate || "",
        editTime: appointment.appointmentTime || "",
        editReason: appointment.reason || "",
        editStatus: appointment.status || "BOOKED"
    };

    Object.entries(fields).forEach(([id, value]) => {

        const field = element(id);

        if (field) {
            field.value = value;
        }
    });

    setHidden("editSection", false);

    element("editSection")?.scrollIntoView({
        behavior: "smooth"
    });
}

async function updateAppointment(event) {

    event.preventDefault();

    if (!adminMode) {
        showMessage("You are not authorized to update appointments.", "error");
        return;
    }

    clearMessage();

    const id = element("editId")?.value;

    const existing = currentAppointments.find(
        item => String(item.id) === String(id)
    );

    if (!existing) {
        showMessage("Appointment not found. Reload the page.", "error");
        return;
    }

    const doctorId = Number(element("editDoctorId")?.value);

    const appointmentDate = element("editDate")?.value;
    const appointmentTime = element("editTime")?.value;

    const reason =
        (element("editReason")?.value || "").trim();

    const status = element("editStatus")?.value;

    if (
        !doctorId ||
        !appointmentDate ||
        !appointmentTime ||
        !reason ||
        !status
    ) {

        showMessage(
            "Please complete all appointment fields.",
            "error"
        );

        return;
    }

    const updatedAppointment = {
        id: Number(id),
        appointmentDate,
        appointmentTime,
        reason,
        status,
        reminderSent: existing.reminderSent,
        patient: existing.patient
            ? { id: existing.patient.id }
            : null,
        doctor: { id: doctorId }
    };

    try {

        await apiRequest(`${API_URL}/${id}`, {
            method: "PUT",
            body: JSON.stringify(updatedAppointment)
        });

        setHidden("editSection", true);

        showMessage("Appointment updated successfully!");

        await loadAppointments();

    } catch (error) {

        showMessage(error.message, "error");
    }
}

// 12. ADMIN DELETE

async function deleteAppointment(id) {

    if (!adminMode) {
        showMessage("You are not authorized to delete appointments.", "error");
        return;
    }

    if (!confirm(`Are you sure you want to delete appointment ID ${id}?`)) {
        return;
    }

    clearMessage();

    try {

        await apiRequest(`${API_URL}/${id}`, {
            method: "DELETE"
        });

        showMessage("Appointment deleted successfully!");

        await loadAppointments();

    } catch (error) {

        showMessage(error.message, "error");
    }
}

// 13. PATIENT CANCEL

async function cancelPatientAppointment(id) {

    if (!patientMode) {
        showMessage(
            "Only patients can cancel their own appointments.",
            "error"
        );

        return;
    }

    if (!confirm(`Are you sure you want to cancel appointment ID ${id}?`)) {
        return;
    }

    clearMessage();

    try {

        await apiRequest(`${API_URL}/${id}/cancel`, {
            method: "PUT"
        });

        showMessage("Appointment cancelled successfully!");

        await loadAppointments();

    } catch (error) {

        showMessage(
            "Could not cancel appointment: " + error.message,
            "error"
        );
    }
}

// 14. EVENT LISTENERS

element("bookingForm")?.addEventListener(
    "submit",
    bookAppointment
);

element("editForm")?.addEventListener(
    "submit",
    updateAppointment
);

element("bookBtn")?.addEventListener(
    "click",
    openBookingForm
);

element("cancelBookingBtn")?.addEventListener("click", () => {

    setHidden("bookingSection", true);

    element("bookingForm")?.reset();

    clearMessage();
});

element("cancelEditBtn")?.addEventListener("click", () => {

    if (!adminMode) return;

    setHidden("editSection", true);

    clearMessage();
});

element("searchBtn")?.addEventListener(
    "click",
    searchAppointments
);

element("searchInput")?.addEventListener("keydown", event => {

    if (event.key === "Enter") {

        event.preventDefault();

        searchAppointments();
    }
});

element("resetBtn")?.addEventListener("click", async () => {

    if (element("statusSearch")) {
        element("statusSearch").value = "";
    }

    if (element("searchInput")) {
        element("searchInput").value = "";
    }

    currentPage = 0;

    await loadAppointments();
});

element("prevBtn")?.addEventListener("click", async () => {

    if (adminMode && currentPage > 0) {

        currentPage--;

        await loadAppointments();
    }
});

element("nextBtn")?.addEventListener("click", async () => {

    if (adminMode) {

        currentPage++;

        await loadAppointments();
    }
});

element("logoutBtn")?.addEventListener("click", () => {

    sessionStorage.removeItem("hospitalToken");

    window.location.replace("/login");
});

// 15. INITIALIZE PAGE

async function initializePage() {

    if (!token) return;

    if (!userRole) {

        showMessage(
            "Unable to identify your account role. Please log in again.",
            "error"
        );

        return;
    }

    console.log("Logged-in role:", userRole);

    // Patient needs doctors for booking.
    // Admin needs doctors for editing.

    if (patientMode || adminMode) {
        await loadDoctors();
    }

    await loadAppointments();
}

initializePage();
