 function togglePassword() {
        const pwd = document.getElementById("password");
        const confirmPwd = document.getElementById("confirmPassword");
        const type = pwd.type === "password" ? "text" : "password";
        pwd.type = type;
        confirmPwd.type = type;
    }

    function validatePasswords() {
        const pwd = document.getElementById("password").value;
        const confirmPwd = document.getElementById("confirmPassword").value;
        if (pwd !== confirmPwd) {
            alert("Passwords do not match!");
            return false;
        }
        return true;
    }