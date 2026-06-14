/* ====================================================================
 * Utilidades compartidas - SiReSe
 * ==================================================================== */

/** Muestra una notificacion tipo toast (Bootstrap). */
function mostrarToast(mensaje, tipo) {
    tipo = tipo || 'primary';
    let cont = document.getElementById('toastContainer');
    if (!cont) {
        cont = document.createElement('div');
        cont.id = 'toastContainer';
        cont.className = 'toast-container position-fixed top-0 end-0 p-3';
        document.body.appendChild(cont);
    }
    const el = document.createElement('div');
    el.className = 'toast align-items-center text-white bg-' + tipo + ' border-0';
    el.setAttribute('role', 'alert');
    el.innerHTML =
        '<div class="d-flex">' +
        '  <div class="toast-body">' + mensaje + '</div>' +
        '  <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>' +
        '</div>';
    cont.appendChild(el);
    const t = new bootstrap.Toast(el, { delay: 3500 });
    t.show();
    el.addEventListener('hidden.bs.toast', function () { el.remove(); });
}

/** Idioma espanol para DataTables. */
const DT_ES = {
    emptyTable: 'No hay datos disponibles en la tabla',
    info: 'Mostrando _START_ a _END_ de _TOTAL_ registros',
    infoEmpty: 'Mostrando 0 a 0 de 0 registros',
    infoFiltered: '(filtrado de _MAX_ registros totales)',
    lengthMenu: 'Mostrar _MENU_ registros',
    loadingRecords: 'Cargando...',
    processing: 'Procesando...',
    search: 'Buscar:',
    zeroRecords: 'No se encontraron resultados',
    paginate: { first: 'Primero', last: 'Ultimo', next: 'Siguiente', previous: 'Anterior' },
    buttons: { copy: 'Copiar', copyTitle: 'Copiado al portapapeles', csv: 'CSV', excel: 'Excel' }
};

/** Escapa texto para evitar inyeccion de HTML en las celdas. */
function escapar(texto) {
    if (texto === null || texto === undefined) return '';
    return String(texto)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}
