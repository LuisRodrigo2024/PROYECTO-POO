(function (window) {
    window.ColegioPages = window.ColegioPages || {};

    function initDashboard(requiredPosition) {
        const user = window.AuthService.requireAuth([requiredPosition]);
        if (!user) return;

        const userNameEl = document.getElementById('userName');
        if (userNameEl) {
            userNameEl.textContent = `${user.nombre} ${user.apellido || ''}`.trim();
        }

        const logoutBtn = document.getElementById('btnLogout');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', () => window.AuthService.logout('home.html'));
        }

        document.querySelectorAll('[data-module]').forEach((link) => {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                document.querySelectorAll('[data-module]').forEach((item) => item.classList.remove('active'));
                link.classList.add('active');
                loadModule(link.getAttribute('data-module'));
            });
        });
    }

    async function loadModule(moduleName) {
        const content = document.getElementById('content');
        if (!content) return;

        content.innerHTML = `
            <div class="text-center my-5">
                <div class="spinner-border" role="status">
                    <span class="sr-only">Cargando...</span>
                </div>
                <p class="mt-2">Cargando módulo, por favor espera...</p>
            </div>
        `;

        try {
            const response = await fetch(`pages/${moduleName}.html`);
            if (!response.ok) {
                throw new Error('No se pudo cargar el módulo solicitado.');
            }
            content.innerHTML = await response.text();

            const initializers = {
                matricula: 'initMatricula',
                pagos: 'initPagos',
                horario: 'initHorario',
                'horario-profesor': 'initHorarioProfesor'
            };

            const initFn = initializers[moduleName];
            if (initFn && typeof window.ColegioPages[initFn] === 'function') {
                window.ColegioPages[initFn]();
            }
        } catch (error) {
            content.innerHTML = `
                <div class="alert alert-danger m-3" role="alert">
                    ${error.message}
                </div>
            `;
        }
    }

    window.Dashboard = {
        initDashboard,
        loadModule
    };
})(window);
