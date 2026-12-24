
const loginForm = document.getElementById("loginForm");
const loginButton = document.getElementById("loginButton");
const message = document.getElementById("message");

const togglePassword = document.getElementById("togglePassword");
const passwordInput = document.getElementById("password");

function showMessage(text, type) {
    message.textContent = text;
    message.className = "message " + type;
}

togglePassword.addEventListener("click", function () {
    if (passwordInput.type === "password") {
        passwordInput.type = "text";
        togglePassword.textContent = "Hide";
    } else {
        passwordInput.type = "password";
        togglePassword.textContent = "Show";
    }
});

loginForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const email = document.getElementById("email").value.trim();
    const password = passwordInput.value;

    if (!email || !password) {
        showMessage("Please enter email and password.", "error");
        return;
    }

    loginButton.disabled = true;
    loginButton.textContent = "Signing in...";
    message.className = "message";

    try {
        const response = await fetch("/api/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                email: email,
                password: password
            })
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(
                data.message || "Invalid email or password."
            );
        }

        if (!data.token) {
            throw new Error("Login response did not contain a token.");
        }

        sessionStorage.setItem("hospitalToken", data.token);

        showMessage("Login successful!", "success");

        loginButton.textContent = "Success";

        // Dashboard page will be added in our next step.
      window.location.href = "/dashboard";

    } catch (error) {
        showMessage(error.message, "error");
        loginButton.disabled = false;
        loginButton.textContent = "Sign In";
    }
});
