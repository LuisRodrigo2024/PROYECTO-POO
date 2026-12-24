(function (window) {
    window.ColegioPages = window.ColegioPages || {};

    function formatIsoToDdMmYyyy(isoDate) {
        const [year, month, day] = isoDate.split('-');
        return `${day}/${month}/${year}`;
    }

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text == null ? '' : String(text);
        return div.innerHTML;
    }

    window.ColegioPages.initPagos = function () {
        const form = document.getElementById('form-consulta');
        const tbody = document.querySelector('#tabla-pagos tbody');
        if (!form || !tbody) return;

        form.addEventListener('submit', async (e) => {
            e.preventDefault();

            const aluId = Number(document.getElementById('alu_id').value.trim());
            const fechaIso = document.getElementById('fecha').value;
            if (!aluId || !fechaIso) {
                window.Alerts.showWarning('Datos requeridos', 'Ingresa el código del alumno y la fecha.');
                return;
            }

            const fechaFormateada = formatIsoToDdMmYyyy(fechaIso);
            window.Alerts.showLoading('Buscando...', 'Consultando el cronograma de pagos...');

            try {
                const rows = await window.ApiClient.get(
                    `/pago/detallado?fecha=${encodeURIComponent(fechaFormateada)}&alu_id=${encodeURIComponent(aluId)}`
                );
                window.Alerts.closeLoading();
                tbody.innerHTML = '';

                if (!Array.isArray(rows) || rows.length === 0) {
                    await window.Alerts.showWarning(
                        'Sin Resultados',
                        'No se encontraron pagos para este alumno y fecha.'
                    );
                    return;
                }

                for (const row of rows) {
                    const isPaid = row.estado === 'PAGADO';
                    const tr = document.createElement('tr');
                    tr.id = `row-${row.cro_id}`;
                    if (isPaid) tr.classList.add('table-success');

                    tr.innerHTML = `
                        <td>${escapeHtml(row.concepto)}</td>
                        <td>S/ ${Number(row.monto_base).toFixed(2)}</td>
                        <td>S/ ${Number(row.mora).toFixed(2)}</td>
                        <td>S/ ${Number(row.monto_total).toFixed(2)}</td>
                        <td>${escapeHtml(row.estado)}</td>
                        <td>${escapeHtml(row.fecha_limite)}</td>
                        <td>
                            ${isPaid
                                ? '<span class="badge badge-success bg-success">Pago Exitoso</span>'
                                : `<button type="button" class="btn btn-warning btn-sm pagar-btn"
                                      data-cro-id="${row.cro_id}" data-monto-total="${row.monto_total}">
                                      <i class="fas fa-money-bill"></i> Pagar
                                   </button>`}
                        </td>
                    `;
                    tbody.appendChild(tr);
                }
            } catch (error) {
                window.Alerts.closeLoading();
                tbody.innerHTML = '';
                await window.Alerts.showError('Error al consultar', error.message);
            }
        });

        tbody.addEventListener('click', async (e) => {
            const btn = e.target.closest('.pagar-btn');
            if (!btn) return;

            const croId = Number(btn.getAttribute('data-cro-id'));
            const montoSugerido = Number(btn.getAttribute('data-monto-total'));
            const rowEl = btn.closest('tr');

            const { isConfirmed, value } = await Swal.fire(Object.assign({
                title: 'Confirmar Pago',
                html: `<input type="number" step="0.01" id="monto-${croId}" class="form-control" value="${montoSugerido.toFixed(2)}" placeholder="Ingrese monto" />`,
                confirmButtonText: 'Pagar',
                cancelButtonText: 'Cancelar',
                showCancelButton: true,
                preConfirm: () => {
                    const input = document.getElementById(`monto-${croId}`);
                    return input ? input.value : null;
                }
            }, window.Alerts.HARVARD_ERROR));

            if (!isConfirmed) return;

            const fechaPagoIso = document.getElementById('fecha').value;
            const user = window.AuthService.getUser();

            try {
                await window.ApiClient.post('/pago', {
                    cro_id: croId,
                    emp_id: user ? user.codigo : 0,
                    pag_importe: Number(value),
                    pag_fecha: formatIsoToDdMmYyyy(fechaPagoIso)
                });

                await window.Alerts.showSuccess('Pago Registrado', 'El pago se ha registrado exitosamente.');
                rowEl.children[4].textContent = 'PAGADO';
                rowEl.children[6].innerHTML = '<span class="badge badge-success bg-success">Pago Exitoso</span>';
                rowEl.classList.add('table-success');
            } catch (error) {
                await window.Alerts.showError('Error en pago', error.message);
            }
        });
    };
})(window);
