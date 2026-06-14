/* ====================================================================
 * Registro publico de aspirantes (pagina 1)
 *  - Carga de carreras por AJAX
 *  - Validacion de email no repetido por AJAX
 *  - Alta por AJAX
 * ==================================================================== */
document.addEventListener('DOMContentLoaded', function () {
    const form = document.getElementById('formRegistro');
    const alertBox = document.getElementById('registroAlert');
    const selectCarrera = document.getElementById('carreraId');
    const emailInput = document.getElementById('email');
    const emailFeedback = document.getElementById('emailFeedback');
    let emailDuplicado = false;

    // ---- Cargar carreras en el combo ----
    $.getJSON('/api/registro/carreras')
        .done(function (carreras) {
            selectCarrera.innerHTML = '<option value="">Selecciona una carrera</option>';
            carreras.forEach(function (c) {
                const opt = document.createElement('option');
                opt.value = c.id;
                opt.textContent = c.nombre;
                selectCarrera.appendChild(opt);
            });
        })
        .fail(function () {
            selectCarrera.innerHTML = '<option value="">No se pudieron cargar las carreras</option>';
        });

    // ---- Validar email no repetido (AJAX) ----
    emailInput.addEventListener('blur', function () {
        const email = emailInput.value.trim();
        if (!email || !emailInput.checkValidity()) {
            return;
        }
        $.getJSON('/api/registro/check-email', { email: email })
            .done(function (resp) {
                if (resp.existe) {
                    emailDuplicado = true;
                    emailInput.setCustomValidity('duplicado');
                    emailInput.classList.add('is-invalid');
                    emailFeedback.textContent = 'Este correo ya esta registrado.';
                } else {
                    emailDuplicado = false;
                    emailInput.setCustomValidity('');
                    emailInput.classList.remove('is-invalid');
                    emailInput.classList.add('is-valid');
                }
            });
    });

    emailInput.addEventListener('input', function () {
        emailDuplicado = false;
        emailInput.setCustomValidity('');
        emailInput.classList.remove('is-invalid', 'is-valid');
        emailFeedback.textContent = 'Ingresa un correo valido.';
    });

    // ---- Envio del formulario ----
    form.addEventListener('submit', function (e) {
        e.preventDefault();
        alertBox.classList.add('d-none');

        if (emailDuplicado) {
            emailInput.classList.add('is-invalid');
            emailFeedback.textContent = 'Este correo ya esta registrado.';
            form.classList.add('was-validated');
            return;
        }

        if (!form.checkValidity()) {
            form.classList.add('was-validated');
            return;
        }

        const datos = {
            nombre: document.getElementById('nombre').value.trim(),
            telefono: document.getElementById('telefono').value.trim(),
            email: emailInput.value.trim(),
            carreraId: parseInt(selectCarrera.value, 10)
        };

        $.ajax({
            url: '/api/registro',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(datos),
            success: function (resp) {
                alertBox.className = 'alert alert-success';
                alertBox.textContent = resp.message || 'Registro exitoso.';
                form.reset();
                form.classList.remove('was-validated');
                emailInput.classList.remove('is-valid');
                selectCarrera.value = '';
            },
            error: function (xhr) {
                let msg = 'No se pudo completar el registro.';
                if (xhr.responseJSON && xhr.responseJSON.message) {
                    msg = xhr.responseJSON.message;
                }
                alertBox.className = 'alert alert-danger';
                alertBox.textContent = msg;
                if (xhr.status === 409) {
                    emailDuplicado = true;
                    emailInput.classList.add('is-invalid');
                    emailFeedback.textContent = msg;
                }
            }
        });
    });
});
