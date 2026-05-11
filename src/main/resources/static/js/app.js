document.addEventListener("DOMContentLoaded", function () {
    const alerts = document.querySelectorAll(".alert");
    alerts.forEach((el) => {
        setTimeout(() => {
            el.classList.add("fade");
        }, 2800);
    });

    const roleButtons = document.querySelectorAll(".role-btn");
    const usernameInput = document.getElementById("usernameInput");
    const passwordInput = document.getElementById("passwordInput");

    const presets = {
        admin: { username: "admin", password: "123456" },
        lecturer: { username: "lecturer1", password: "123456" },
        student: { username: "", password: "" }
    };

    roleButtons.forEach((button) => {
        button.addEventListener("click", () => {
            roleButtons.forEach((b) => b.classList.remove("active"));
            button.classList.add("active");

            const role = button.dataset.role;
            const preset = presets[role] || presets.student;
            if (usernameInput) usernameInput.value = preset.username;
            if (passwordInput) passwordInput.value = preset.password;
        });
    });
});
