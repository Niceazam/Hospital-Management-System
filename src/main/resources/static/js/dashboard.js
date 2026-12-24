
const token = sessionStorage.getItem("hospitalToken");

const loadingMessage = document.getElementById("loadingMessage");
const errorMessage = document.getElementById("errorMessage");
const logoutButton = document.getElementById("logoutButton");
const refreshButton = document.getElementById("refreshButton");
const statisticsSection = document.getElementById("statisticsSection");
const roleNotice = document.getElementById("roleNotice");

// Doctor dashboard elements
const doctorDashboard = document.getElementById("doctorDashboard");
const refreshDoctorAppointments = document.getElementById("refreshDoctorAppointments");
const doctorLoadingMessage = document.getElementById("doctorLoadingMessage");
const doctorErrorMessage = document.getElementById("doctorErrorMessage");
const doctorTotalAppointments = document.getElementById("doctorTotalAppointments");
const doctorBookedAppointments = document.getElementById("doctorBookedAppointments");
const doctorCancelledAppointments = document.getElementById("doctorCancelledAppointments");
const doctorAppointmentsBody = document.getElementById("doctorAppointmentsBody");

// Logout
function logout() {
    sessionStorage.removeItem("hospitalToken");
    window.location.replace("/login");
}

logoutButton.addEventListener("click", logout);

// Admin error message
function showError(message) {
    errorMessage.textContent = message;
    errorMessage.style.display = "block";
}

// Decode JWT token
function getTokenPayload(token) {
    const payload = token.split(".")[1];

    const base64 = payload
        .replace(/-/g, "+")
        .replace(/_/g, "/");

    const decoded = atob(base64);

    const jsonPayload = decodeURIComponent(
        Array.from(decoded)
            .map(char =>
                "%" + char.charCodeAt(0)
                    .toString(16)
                    .padStart(2, "0")
            )
            .join("")
    );

    return JSON.parse(jsonPayload);
}

// Load user profile
function loadUserProfile() {
    const payload = getTokenPayload(token);

    const name = payload.name || payload.sub || "User";
    const role = payload.role || "USER";

    const displayRole = role.replace("ROLE_", "");

    document.getElementById("profileName").textContent = name;

    document.getElementById("profileRole").textContent =
        displayRole.charAt(0) +
        displayRole.slice(1).toLowerCase() +
        " Panel";

    document.getElementById("profileInitial").textContent =
        name.charAt(0).toUpperCase();

    return displayRole;
}

// Number formatting
function formatNumber(value) {
    return Number(value ?? 0).toLocaleString("en-IN");
}

// Currency formatting
function formatCurrency(value) {
    return Number(value ?? 0).toLocaleString("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2
    });
}

// ADMIN dashboard
async function loadDashboard() {
    loadingMessage.style.display = "block";
    errorMessage.style.display = "none";

    try {
        const response = await fetch("/api/dashboard", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + token,
                "Content-Type": "application/json"
            }
        });

        if (response.status === 401) {
            logout();
            return;
        }

        if (response.status === 403) {
            throw new Error(
                "Access denied. Dashboard statistics require an ADMIN account."
            );
        }

        if (!response.ok) {
            throw new Error("Unable to load dashboard statistics.");
        }

        const data = await response.json();

        document.getElementById("totalPatients").textContent =
            formatNumber(data.totalPatients);

        document.getElementById("totalDoctors").textContent =
            formatNumber(data.totalDoctors);

        document.getElementById("totalAppointments").textContent =
            formatNumber(data.totalAppointments);

        document.getElementById("totalPrescriptions").textContent =
            formatNumber(data.totalPrescriptions);

        document.getElementById("totalMedicalRecords").textContent =
            formatNumber(data.totalMedicalRecords);

        document.getElementById("totalRevenue").textContent =
            formatCurrency(data.totalRevenue);

        document.getElementById("pendingBills").textContent =
            formatNumber(data.pendingBills);

    } catch (error) {
        showError(error.message);
    } finally {
        loadingMessage.style.display = "none";
    }
}

// Create safe table cell
function createCell(value) {
    const cell = document.createElement("td");
    cell.textContent = value ?? "-";
    return cell;
}

// Create appointment status cell
function createStatusCell(statusValue) {
    const cell = document.createElement("td");
    const statusLabel = document.createElement("span");

    const status = String(statusValue ?? "-").toUpperCase();

    statusLabel.textContent = status;

    if (status === "BOOKED") {
        statusLabel.classList.add("status-booked");
    } else if (status === "CANCELLED") {
        statusLabel.classList.add("status-cancelled");
    }

    cell.appendChild(statusLabel);

    return cell;
}

// DOCTOR dashboard
async function loadDoctorAppointments() {
    doctorLoadingMessage.style.display = "block";
    doctorErrorMessage.style.display = "none";
    doctorAppointmentsBody.innerHTML = "";

    try {
        const response = await fetch(
            "/api/appointments/my-doctor-appointments",
            {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token,
                    "Content-Type": "application/json"
                }
            }
        );

        if (response.status === 401) {
            logout();
            return;
        }

        if (response.status === 403) {
            throw new Error(
                "Access denied. Doctor account required."
            );
        }

        if (!response.ok) {
            throw new Error("Unable to load your appointments.");
        }

        const appointments = await response.json();

        const total = appointments.length;

        const booked = appointments.filter(
            appointment =>
                String(appointment.status).toUpperCase() === "BOOKED"
        ).length;

        const cancelled = appointments.filter(
            appointment =>
                String(appointment.status).toUpperCase() === "CANCELLED"
        ).length;

        // Update statistics
        doctorTotalAppointments.textContent = formatNumber(total);

        doctorBookedAppointments.textContent =
            formatNumber(booked);

        doctorCancelledAppointments.textContent =
            formatNumber(cancelled);

        // No appointments found
        if (total === 0) {
            const row = document.createElement("tr");
            const cell = document.createElement("td");

            cell.colSpan = 7;
            cell.textContent = "No appointments found.";

            row.appendChild(cell);
            doctorAppointmentsBody.appendChild(row);

            return;
        }

        // Display appointment records
        appointments.forEach(appointment => {
            const row = document.createElement("tr");

            row.appendChild(createCell(appointment.id));
            row.appendChild(createCell(appointment.patient?.name));
            row.appendChild(createCell(appointment.patient?.email));
            row.appendChild(createCell(appointment.appointmentDate));
            row.appendChild(createCell(appointment.appointmentTime));
            row.appendChild(createCell(appointment.reason));
            row.appendChild(createStatusCell(appointment.status));

            doctorAppointmentsBody.appendChild(row);
        });

    } catch (error) {
        doctorErrorMessage.textContent = error.message;
        doctorErrorMessage.style.display = "block";

    } finally {
        doctorLoadingMessage.style.display = "none";
    }
}

// Initialize dashboard based on user role
async function initializeDashboard() {
    if (!token) {
        logout();
        return;
    }

    try {
        const role = loadUserProfile();

        if (role === "ADMIN") {

            statisticsSection.style.display = "block";
            doctorDashboard.style.display = "none";
            roleNotice.style.display = "none";

            await loadDashboard();

        } else if (role === "DOCTOR") {

            statisticsSection.style.display = "none";
            doctorDashboard.style.display = "block";
            roleNotice.style.display = "none";

            await loadDoctorAppointments();

        } else {

            statisticsSection.style.display = "none";
            doctorDashboard.style.display = "none";
            loadingMessage.style.display = "none";

            roleNotice.textContent =
                "Welcome! Your patient dashboard is ready. " +
                "Use the menu to view your appointments and medical records.";

            roleNotice.style.display = "block";
        }

    } catch (error) {
        console.error("Dashboard initialization error:", error);
        logout();
    }
}

// Refresh buttons
refreshButton.addEventListener("click", loadDashboard);

refreshDoctorAppointments.addEventListener(
    "click",
    loadDoctorAppointments
);

// Start dashboard
initializeDashboard();
