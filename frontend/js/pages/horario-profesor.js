(function (window) {
    window.ColegioPages = window.ColegioPages || {};

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text == null ? '' : String(text);
        return div.innerHTML;
    }

    window.ColegioPages.initHorarioProfesor = function () {
        const form = document.getElementById('formHorarioProf');
        const tablaCuerpo = document.querySelector('#horarioProfTabla tbody');
        const btnDownload = document.getElementById('btnDownloadProf');

        if (!form || !tablaCuerpo || !btnDownload) return;
        btnDownload.style.display = 'none';

        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            const user = window.AuthService.getUser();
            const profId = user ? user.codigo : null;

            if (!profId) {
                await window.Alerts.showError('Sesión inválida', 'No se encontró el ID del profesor. Inicia sesión nuevamente.');
                return;
            }

            window.Alerts.showLoading('Buscando...', 'Consultando su carga horaria...');
            try {
                const data = await window.ApiClient.get(`/horariojsonprofesor?prof_id=${encodeURIComponent(profId)}`);
                window.Alerts.closeLoading();

                if (!Array.isArray(data) || data.length === 0) {
                    tablaCuerpo.innerHTML = '';
                    btnDownload.style.display = 'none';
                    await window.Alerts.showWarning('Sin horarios', 'No se encontraron horarios asignados para este docente.');
                    return;
                }

                tablaCuerpo.innerHTML = data.map((item) => `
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

                btnDownload.style.display = 'inline-block';
                await window.Alerts.showSuccess('Horario Cargado', 'La carga horaria se ha cargado exitosamente.');
            } catch (error) {
                window.Alerts.closeLoading();
                await window.Alerts.showError('Error', error.message || 'No se pudo obtener la carga horaria.');
            }
        });

        btnDownload.addEventListener('click', () => {
            const { jsPDF } = window.jspdf;
            const doc = new jsPDF();
            doc.text('Carga Horaria del Docente', 105, 10, { align: 'center' });
            doc.autoTable({ html: '#horarioProfTabla', startY: 20, theme: 'grid' });
            doc.save('Horario_Docente.pdf');
        });
    };
})(window);
