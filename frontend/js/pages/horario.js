(function (window) {
    window.ColegioPages = window.ColegioPages || {};

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text == null ? '' : String(text);
        return div.innerHTML;
    }

    window.ColegioPages.initHorario = function () {
        const form = document.getElementById('formHorario');
        const inputSecId = document.getElementById('sec_id');
        const tablaHorario = document.querySelector('#horarioTabla tbody');
        const tablaProf = document.querySelector('#profTabla tbody');
        const btnDownload = document.getElementById('btnDownload');

        if (!form || !inputSecId || !tablaHorario || !tablaProf || !btnDownload) return;
        btnDownload.style.display = 'none';

        function limpiarHorario() {
            tablaHorario.innerHTML = '';
            tablaProf.innerHTML = '';
            btnDownload.style.display = 'none';
        }

        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const secId = inputSecId.value.trim();

            if (!secId || !/^\d+$/.test(secId)) {
                await window.Alerts.showWarning('ID Inválido', 'Por favor, ingresa un ID numérico válido.');
                limpiarHorario();
                return;
            }

            window.Alerts.showLoading('Buscando...', 'Consultando el horario de la sección...');
            try {
                const [horarioData, profesoresData] = await Promise.all([
                    window.ApiClient.get(`/horariojson?sec_id=${encodeURIComponent(secId)}`),
                    window.ApiClient.get(`/datosprofesor?sec_id=${encodeURIComponent(secId)}`)
                ]);

                window.Alerts.closeLoading();

                if (!Array.isArray(horarioData) || horarioData.length === 0) {
                    limpiarHorario();
                    await window.Alerts.showError(
                        'Horario No Encontrado',
                        'No se encontró un horario para la sección ingresada.'
                    );
                    return;
                }

                tablaHorario.innerHTML = horarioData.map((item) => `
                    <tr>
                        <td>${escapeHtml(item.inicio || 'N/A')}</td>
                        <td>${escapeHtml(item.fin || 'N/A')}</td>
                        <td>${escapeHtml(item.lunes || 'VACIO')}</td>
                        <td>${escapeHtml(item.martes || 'VACIO')}</td>
                        <td>${escapeHtml(item.miercoles || 'VACIO')}</td>
                        <td>${escapeHtml(item.jueves || 'VACIO')}</td>
                        <td>${escapeHtml(item.viernes || 'VACIO')}</td>
                    </tr>
                `).join('');

                tablaProf.innerHTML = (profesoresData || []).map((item) => `
                    <tr>
                        <td>${escapeHtml(item.curso || 'N/A')}</td>
                        <td>${escapeHtml(item.profesor || 'N/A')}</td>
                    </tr>
                `).join('');

                btnDownload.style.display = 'inline-block';
                await window.Alerts.showSuccess('Horario Cargado', 'El horario se ha cargado exitosamente.');
            } catch (error) {
                window.Alerts.closeLoading();
                limpiarHorario();
                await window.Alerts.showError('Error', error.message || 'No se pudo obtener el horario.');
            }
        });

        btnDownload.addEventListener('click', () => {
            const { jsPDF } = window.jspdf;
            const doc = new jsPDF();
            doc.text('Horario de Sección', 105, 10, { align: 'center' });
            doc.autoTable({ html: '#horarioTabla', startY: 20, theme: 'grid' });
            const finalY = doc.lastAutoTable.finalY + 10;
            doc.text('Curso / Profesor', 105, finalY, { align: 'center' });
            doc.autoTable({ html: '#profTabla', startY: finalY + 8, theme: 'grid' });
            doc.save('Horario_Seccion.pdf');
        });
    };
})(window);
