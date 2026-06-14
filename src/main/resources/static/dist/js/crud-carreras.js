/* ====================================================================
 * CRUD de Carreras con DataTable + AJAX (pagina 3)
 * ==================================================================== */
$(function () {
    // Si la sesion expira, regresar al login
    $(document).ajaxError(function (e, xhr) {
        if (xhr.status === 401) { window.location.href = '/login'; }
    });

    const modalCarrera = new bootstrap.Modal('#modalCarrera');
    const modalEliminar = new bootstrap.Modal('#modalEliminarCarrera');
    const form = document.getElementById('formCarrera');

    // ---- DataTable ----
    const tabla = $('#tablaCarreras').DataTable({
        ajax: { url: '/api/carreras', dataSrc: '' },
        language: DT_ES,
        buttons: ['copy', 'csv', 'excel'],
        layout: { topStart: 'buttons', topEnd: 'search' },
        columns: [
            { data: 'nombre' },
            { data: 'semestres', className: 'text-center' },
            {
                data: null,
                orderable: false,
                searchable: false,
                className: 'text-center',
                render: function (row) {
                    return '' +
                        '<button class="btn btn-sm btn-primary accion-btn btn-editar" title="Editar" ' +
                        'data-id="' + row.id + '"><i class="bx bx-edit"></i></button>' +
                        '<button class="btn btn-sm btn-danger accion-btn btn-eliminar" title="Eliminar" ' +
                        'data-id="' + row.id + '" data-nombre="' + escapar(row.nombre) + '">' +
                        '<i class="bx bx-trash"></i></button>';
                }
            }
        ]
    });

    // ---- Nueva carrera ----
    document.getElementById('btnNuevaCarrera').addEventListener('click', function () {
        form.reset();
        form.classList.remove('was-validated');
        document.getElementById('carreraId').value = '';
        document.getElementById('modalCarreraTitulo').textContent = 'Agregar Carrera';
        modalCarrera.show();
    });

    // ---- Editar (delegacion sobre la tabla) ----
    $('#tablaCarreras tbody').on('click', '.btn-editar', function () {
        const row = tabla.row($(this).closest('tr')).data();
        form.classList.remove('was-validated');
        document.getElementById('carreraId').value = row.id;
        document.getElementById('nombre').value = row.nombre;
        document.getElementById('semestres').value = row.semestres;
        document.getElementById('observaciones').value = row.observaciones || '';
        document.getElementById('modalCarreraTitulo').textContent = 'Actualizar Carrera';
        modalCarrera.show();
    });

    // ---- Eliminar (abrir confirmacion) ----
    $('#tablaCarreras tbody').on('click', '.btn-eliminar', function () {
        document.getElementById('carreraIdEliminar').value = this.dataset.id;
        document.getElementById('nombreCarreraEliminar').textContent = this.dataset.nombre;
        modalEliminar.show();
    });

    // ---- Guardar (alta o edicion) ----
    form.addEventListener('submit', function (e) {
        e.preventDefault();
        if (!form.checkValidity()) {
            form.classList.add('was-validated');
            return;
        }

        const id = document.getElementById('carreraId').value;
        const datos = {
            nombre: document.getElementById('nombre').value.trim(),
            semestres: parseInt(document.getElementById('semestres').value, 10),
            observaciones: document.getElementById('observaciones').value.trim()
        };

        $.ajax({
            url: id ? '/api/carreras/' + id : '/api/carreras',
            method: id ? 'PUT' : 'POST',
            contentType: 'application/json',
            data: JSON.stringify(datos),
            success: function (resp) {
                modalCarrera.hide();
                tabla.ajax.reload(null, false);
                mostrarToast(resp.message || 'Operacion exitosa', 'success');
            },
            error: function (xhr) {
                const msg = (xhr.responseJSON && xhr.responseJSON.message) || 'No se pudo guardar la carrera';
                mostrarToast(msg, 'danger');
            }
        });
    });

    // ---- Confirmar eliminacion ----
    document.getElementById('btnConfirmarEliminarCarrera').addEventListener('click', function () {
        const id = document.getElementById('carreraIdEliminar').value;
        $.ajax({
            url: '/api/carreras/' + id,
            method: 'DELETE',
            success: function (resp) {
                modalEliminar.hide();
                tabla.ajax.reload(null, false);
                mostrarToast(resp.message || 'Carrera eliminada', 'success');
            },
            error: function (xhr) {
                modalEliminar.hide();
                const msg = (xhr.responseJSON && xhr.responseJSON.message) || 'No se pudo eliminar la carrera';
                mostrarToast(msg, 'danger');
            }
        });
    });
});
