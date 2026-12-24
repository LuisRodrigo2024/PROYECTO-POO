document.addEventListener('DOMContentLoaded', () => {
    const dniEmailForm = document.getElementById('dniEmailForm');
    const changePasswordForm = document.getElementById('changePasswordForm');
    const togglePasswordBtn = document.getElementById('togglePassword');
    const dniInput = document.getElementById('dni');
    const emailInput = document.getElementById('email');
    const newPasswordInput = document.getElementById('newPassword');
    const confirmPasswordInput = document.getElementById('confirmPassword');

    let currentResetToken = null;

    if (togglePasswordBtn) {
        togglePasswordBtn.addEventListener('click', () => {
            const isVisible = newPasswordInput.getAttribute('type') === 'text';
            const nextType = isVisible ? 'password' : 'text';
            newPasswordInput.setAttribute('type', nextType);
            confirmPasswordInput.setAttribute('type', nextType);
            togglePasswordBtn.innerHTML = isVisible
                ? '<i class="fa fa-eye"></i> Mostrar Contraseña'
                : '<i class="fa fa-eye-slash"></i> Ocultar Contraseña';
        });
    }

    if (dniEmailForm) {
        dniEmailForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const dni = dniInput.value.trim();
            const email = emailInput.value.trim();

            document.getElementById('dniError').style.display = dni ? 'none' : 'block';
            document.getElementById('emailError').style.display = email ? 'none' : 'block';
            if (!dni || !email) return;

            try {
                const res = await window.ApiClient.post('/validar/datos', { dni, email }, { auth: false });
                currentResetToken = res && res.resetToken ? res.resetToken : null;
                if (!currentResetToken) {
                    throw new Error('No se recibió el token de verificación.');
                }

                await window.Alerts.showSuccess(
                    'Verificado',
                    'Usuario verificado correctamente. Ingresa tu nueva contraseña.'
                );
                dniEmailForm.style.display = 'none';
                changePasswordForm.style.display = 'block';
                window.scrollTo(0, 0);
            } catch (error) {
                currentResetToken = null;
                await window.Alerts.showError('Error de verificación', error.message);
                dniInput.value = '';
                emailInput.value = '';
            }
        });
    }

    if (changePasswordForm) {
        changePasswordForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const nuevaContrasena = newPasswordInput.value.trim();
            const confirmar = confirmPasswordInput.value.trim();

            document.getElementById('newPasswordError').style.display = nuevaContrasena ? 'none' : 'block';
            document.getElementById('confirmPasswordError').style.display = confirmar ? 'none' : 'block';
            if (!nuevaContrasena || !confirmar) return;

            if (!currentResetToken) {
                await window.Alerts.showError('Sesión expirada', 'Vuelve a validar tu DNI y correo.');
                changePasswordForm.style.display = 'none';
                dniEmailForm.style.display = 'block';
                return;
            }

            if (nuevaContrasena !== confirmar) {
                await window.Alerts.showError('Error', 'Las contraseñas no coinciden.');
                newPasswordInput.value = '';
                confirmPasswordInput.value = '';
                return;
            }

            try {
                await window.ApiClient.post(
                    '/cambiar/contrasena',
                    { resetToken: currentResetToken, nuevaContrasena },
                    { auth: false }
                );
                currentResetToken = null;
                await window.Alerts.showSuccess('Éxito', 'Contraseña cambiada con éxito.');
                window.location.href = 'index.html';
            } catch (error) {
                await window.Alerts.showError('Error al cambiar contraseña', error.message);
                newPasswordInput.value = '';
                confirmPasswordInput.value = '';
            }
        });
    }
});
