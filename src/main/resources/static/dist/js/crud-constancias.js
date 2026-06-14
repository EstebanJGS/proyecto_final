/* ====================================================================
 * Constancias de aspirantes (DataTable + AJAX) -> genera PDF
 * ==================================================================== */
$(function () {
    $(document).ajaxError(function (e, xhr) {
        if (xhr.status === 401) { window.location.href = '/login'; }
    });

    const modalConstancia = new bootstrap.Modal('#modalConstancia');

    const tabla = $('#tablaConstancias').DataTable({
        ajax: { url: '/api/aspirantes', dataSrc: '' },
        language: DT_ES,
        buttons: ['copy', 'csv', 'excel'],
        layout: { topStart: 'buttons', topEnd: 'search' },
        columns: [
            { data: 'nombre' },
            { data: 'matricula', defaultContent: 'N/D' },
            {
                data: 'carrera',
                render: function (carrera) { return carrera ? escapar(carrera.nombre) : 'Sin asignar'; }
            },
            {
                data: null,
                orderable: false,
                searchable: false,
                className: 'text-center',
                render: function (row) {
                    return '<button class="btn btn-sm btn-primary accion-btn btn-constancia" title="Ver constancia" ' +
                        'data-id="' + row.id + '" data-nombre="' + escapar(row.nombre) + '">' +
                        '<i class="bx bx-file me-1"></i> Ver constancia</button>';
                }
            }
        ]
    });

    $('#tablaConstancias tbody').on('click', '.btn-constancia', function () {
        const id = this.dataset.id;
        const url = '/api/aspirantes/' + id + '/constancia';
        document.getElementById('constanciaNombre').textContent = this.dataset.nombre;
        document.getElementById('constanciaFrame').src = url;
        document.getElementById('constanciaDescargar').href = url;
        modalConstancia.show();
    });

    document.getElementById('modalConstancia').addEventListener('hidden.bs.modal', function () {
        document.getElementById('constanciaFrame').src = '';
    });
});
