(function (window) {
    window.ColegioPages = window.ColegioPages || {};

    function formatIsoToDdMmYyyy(isoDate) {
        const [year, month, day] = isoDate.split('-');
        return `${day}/${month}/${year}`;
    }

    window.ColegioPages.initMatricula = function () {
        const form = document.getElementById('formMatricula');
        if (!form) return;

        form.addEventListener('submit', async (e) => {
            e.preventDefault();

            const aluId = Number(document.getElementById('alu_id').value.trim());
            const grado = Number(document.getElementById('grado').value);
            const seccion = document.getElementById('sec_id').value;
            const matTipo = document.getElementById('mat_tipo').value;
            const rawDate = document.getElementById('mat_fecha').value;

            if (!aluId || !grado || !seccion || !matTipo || !rawDate) {
                window.Alerts.showWarning('Campos incompletos', 'Completa todos los campos del formulario.');
                return;
            }

            const formattedDate = formatIsoToDdMmYyyy(rawDate);
            const user = window.AuthService.getUser();

            window.Alerts.showLoading('Registrando...', 'Validando sección y generando cronograma...');
            try {
                const secciones = await window.ApiClient.get(
                    `/seccion?nombre=${encodeURIComponent(seccion)}&grado=${encodeURIComponent(grado)}&fecha=${encodeURIComponent(formattedDate)}`
                );

                if (!Array.isArray(secciones) || secciones.length === 0) {
                    throw new Error('No se encontró una sección para el grado y año indicados.');
                }

                const payload = {
                    alu_id: aluId,
                    sec_id: secciones[0].sec_id,
                    emp_id: user ? user.codigo : 0,
                    mat_tipo: matTipo,
                    mat_fecha: formattedDate
                };

                await window.ApiClient.post('/matricula', payload);
                window.Alerts.closeLoading();
                await window.Alerts.showSuccess(
                    '¡Matrícula Registrada!',
                    'La matrícula y su cronograma de pagos se registraron exitosamente.'
                );
                form.reset();
            } catch (error) {
                window.Alerts.closeLoading();
                await window.Alerts.showError('Error en matrícula', error.message);
            }
        });
    };
})(window);
