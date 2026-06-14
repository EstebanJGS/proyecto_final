/* ====================================================================
 * Mantenimiento de aspirantes con DataTable + AJAX (pagina 4)
 *  a) Listado            b) Correo masivo
 *  c) Correo individual  d) Ver datos        e) Constancia PDF
 * ==================================================================== */
$(function () {
    $(document).ajaxError(function (e, xhr) {
        if (xhr.status === 401) { window.location.href = '/login'; }
    });

    const modalMasivo = new bootstrap.Modal('#modalCorreoMasivo');
    const modalIndividual = new bootstrap.Modal('#modalCorreoIndividual');
    const modalVer = new bootstrap.Modal('#modalVerAspirante');
    const modalConstancia = new bootstrap.Modal('#modalConstancia');

    const formMasivo = document.getElementById('formCorreoMasivo');
    const formIndividual = document.getElementById('formCorreoIndividual');

    // ---- DataTable ----
    const tabla = $('#tablaAspirantes').DataTable({
        ajax: { url: '/api/aspirantes', dataSrc: '' },
        language: DT_ES,
        buttons: ['copy', 'csv', 'excel'],
        layout: { topStart: 'buttons', topEnd: 'search' },
        columns: [
            { data: 'nombre' },
            { data: 'email' },
            {
                data: null,
                orderable: false,
                searchable: false,
                className: 'text-center',
                render: function (row) {
                    const nombre = escapar(row.nombre);
                    return '' +
                        '<button class="btn btn-sm btn-success accion-btn btn-correo" title="Enviar correo" ' +
                        'data-id="' + row.id + '" data-nombre="' + nombre + '"><i class="bx bx-envelope"></i></button>' +
                        '<button class="btn btn-sm btn-warning accion-btn btn-ver" title="Ver datos" ' +
                        'data-id="' + row.id + '"><i class="bx bx-show"></i></button>' +
                        '<button class="btn btn-sm btn-secondary accion-btn btn-constancia" title="Constancia PDF" ' +
                        'data-id="' + row.id + '" data-nombre="' + nombre + '"><i class="bx bx-printer"></i></button>';
                }
            }
        ]
    });

    // ===== b) Correo masivo =====
    document.getElementById('btnCorreoMasivo').addEventListener('click', function () {
        formMasivo.reset();
        formMasivo.classList.remove('was-validated');
        modalMasivo.show();
    });

    formMasivo.addEventListener('submit', function (e) {
        e.preventDefault();
        if (!formMasivo.checkValidity()) {
            formMasivo.classList.add('was-validated');
            return;
        }
        const datos = {
            asunto: document.getElementById('asuntoMasivo').value.trim(),
            mensaje: document.getElementById('mensajeMasivo').value.trim()
        };
        $.ajax({
            url: '/api/aspirantes/correo-masivo',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(datos),
            success: function (resp) {
                modalMasivo.hide();
                mostrarToast(resp.message || 'Correo masivo enviado', 'success');
            },
            error: function (xhr) {
                const msg = (xhr.responseJSON && xhr.responseJSON.message) || 'No se pudo enviar el correo';
                mostrarToast(msg, 'danger');
            }
        });
    });

    // ===== c) Correo individual =====
    $('#tablaAspirantes tbody').on('click', '.btn-correo', function () {
        formIndividual.reset();
        formIndividual.classList.remove('was-validated');
        document.getElementById('aspiranteIdCorreo').value = this.dataset.id;
        document.getElementById('correoDestinatario').textContent = this.dataset.nombre;
        modalIndividual.show();
    });

    formIndividual.addEventListener('submit', function (e) {
        e.preventDefault();
        if (!formIndividual.checkValidity()) {
            formIndividual.classList.add('was-validated');
            return;
        }
        const id = document.getElementById('aspiranteIdCorreo').value;
        const datos = {
            asunto: document.getElementById('asuntoIndividual').value.trim(),
            mensaje: document.getElementById('mensajeIndividual').value.trim()
        };
        $.ajax({
            url: '/api/aspirantes/' + id + '/correo',
            method: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(datos),
            success: function (resp) {
                modalIndividual.hide();
                mostrarToast(resp.message || 'Correo enviado', 'success');
            },
            error: function (xhr) {
                const msg = (xhr.responseJSON && xhr.responseJSON.message) || 'No se pudo enviar el correo';
                mostrarToast(msg, 'danger');
            }
        });
    });

    // ===== d) Ver datos =====
    $('#tablaAspirantes tbody').on('click', '.btn-ver', function () {
        const id = this.dataset.id;
        $.getJSON('/api/aspirantes/' + id, function (a) {
            document.getElementById('verNombreTitulo').textContent = a.nombre;
            document.getElementById('verNombre').value = a.nombre;
            document.getElementById('verTelefono').value = a.telefono;
            document.getElementById('verEmail').value = a.email;
            document.getElementById('verCarrera').value = a.carrera ? a.carrera.nombre : 'Sin asignar';
            document.getElementById('verMatricula').value = a.matricula || 'N/D';
            modalVer.show();
        });
    });

    // ===== e) Constancia PDF =====
    $('#tablaAspirantes tbody').on('click', '.btn-constancia', function () {
        const id = this.dataset.id;
        const url = '/api/aspirantes/' + id + '/constancia';
        document.getElementById('constanciaNombre').textContent = this.dataset.nombre;
        document.getElementById('constanciaFrame').src = url;
        document.getElementById('constanciaDescargar').href = url;
        modalConstancia.show();
    });

    // Liberar el iframe al cerrar el modal de constancia
    document.getElementById('modalConstancia').addEventListener('hidden.bs.modal', function () {
        document.getElementById('constanciaFrame').src = '';
    });
});
