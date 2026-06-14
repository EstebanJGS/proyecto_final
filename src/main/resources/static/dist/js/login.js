/* ====================================================================
 * Login del administrador (validacion por AJAX) - pagina 2
 * ==================================================================== */
document.addEventListener('DOMContentLoaded', function () {
    const form = document.getElementById('formLogin');
    const alertBox = document.getElementById('loginAlert');

    // Mostrar / ocultar contrasena
    document.querySelectorAll('.form-password-toggle .input-group-text').forEach(function (el) {
        el.addEventListener('click', function () {
            const input = el.parentElement.querySelector('input');
            const icon = el.querySelector('i');
            if (input.type === 'password') {
                input.type = 'text';
                icon.classList.replace('bx-hide', 'bx-show');
            } else {
                input.type = 'password';
                icon.classList.replace('bx-show', 'bx-hide');
            }
        });
    });

    form.addEventListener('submit', function (e) {
        e.preventDefault();
        alertBox.classList.add('d-none');

        if (!form.checkValidity()) {
            form.classList.add('was-validated');
            return;
        }

        const datos = {
            usuario: document.getElementById('usuario').value.trim(),
            password: document.getElementById('password').value
        };

        $.ajax({
            url: '/api/auth/login',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(datos),
            success: function () {
                // Credenciales correctas -> redirigir con javascript a la pagina de inicio
                window.location.href = '/inicio';
            },
            error: function (xhr) {
                let msg = 'Usuario o contrasena incorrectos';
                if (xhr.responseJSON && xhr.responseJSON.message) {
                    msg = xhr.responseJSON.message;
                }
                alertBox.textContent = msg;
                alertBox.classList.remove('d-none');
            }
        });
    });
});
