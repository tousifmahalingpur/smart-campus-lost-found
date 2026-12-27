document.addEventListener('DOMContentLoaded', function () {
    // Show loading spinner on form submissions that declare data-loading
    document.querySelectorAll('form[data-loading]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!form.checkValidity()) {
                return;
            }
            if (form.dataset.submitting === 'true') {
                event.preventDefault();
                return;
            }
            form.dataset.submitting = 'true';
            const submitBtn = event.submitter instanceof HTMLButtonElement
                ? event.submitter
                : form.querySelector('button[type="submit"]');
            if (submitBtn && !submitBtn.disabled) {
                if (submitBtn.name) {
                    const submittedValue = document.createElement('input');
                    submittedValue.type = 'hidden';
                    submittedValue.name = submitBtn.name;
                    submittedValue.value = submitBtn.value;
                    form.appendChild(submittedValue);
                }
                submitBtn.disabled = true;
                const originalHtml = submitBtn.innerHTML;
                submitBtn.dataset.originalHtml = originalHtml;
                submitBtn.innerHTML =
                    '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>Processing...';
            }
        });
    });

    // Toggle password visibility buttons
    document.querySelectorAll('[data-toggle-password]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const targetId = btn.getAttribute('data-toggle-password');
            const input = document.getElementById(targetId);
            if (!input) return;
            const isHidden = input.type === 'password';
            input.type = isHidden ? 'text' : 'password';
            const icon = btn.querySelector('i');
            if (icon) {
                icon.className = isHidden ? 'bi bi-eye-slash' : 'bi bi-eye';
            }
        });
    });

    // Live image upload preview + client-side size/extension pre-check
    document.querySelectorAll('input[type="file"][data-preview]').forEach(function (input) {
        input.addEventListener('change', function () {
            const previewEl = document.getElementById(input.getAttribute('data-preview'));
            const file = input.files && input.files[0];
            if (!file) {
                if (previewEl) previewEl.classList.add('d-none');
                return;
            }
            const maxBytes = 5 * 1024 * 1024;
            if (file.size > maxBytes) {
                alert('Selected image exceeds the 5 MB size limit. Please choose a smaller image.');
                input.value = '';
                if (previewEl) previewEl.classList.add('d-none');
                return;
            }
            if (previewEl) {
                const reader = new FileReader();
                reader.onload = function (e) {
                    previewEl.src = e.target.result;
                    previewEl.classList.remove('d-none');
                };
                reader.readAsDataURL(file);
            }
        });
    });

    // Password strength helper on registration/change-password forms
    const pwdInput = document.getElementById('passwordStrengthInput');
    const pwdMeter = document.getElementById('passwordStrengthText');
    if (pwdInput && pwdMeter) {
        pwdInput.addEventListener('input', function () {
            const v = pwdInput.value;
            let score = 0;
            if (v.length >= 8) score++;
            if (/[A-Z]/.test(v)) score++;
            if (/[a-z]/.test(v)) score++;
            if (/\d/.test(v)) score++;
            if (/[^A-Za-z0-9]/.test(v)) score++;

            if (!v) {
                pwdMeter.textContent = 'Minimum 8 characters with uppercase, lowercase, and a number.';
                pwdMeter.className = 'form-text text-muted';
            } else if (score < 4) {
                pwdMeter.textContent = 'Strength: Weak — include uppercase, lowercase, a digit, and 8+ chars.';
                pwdMeter.className = 'form-text text-danger';
            } else if (score === 4) {
                pwdMeter.textContent = 'Strength: Good — meets security requirements.';
                pwdMeter.className = 'form-text text-teal fw-semibold';
            } else {
                pwdMeter.textContent = 'Strength: Strong password.';
                pwdMeter.className = 'form-text text-success fw-semibold';
            }
        });
    }
});
