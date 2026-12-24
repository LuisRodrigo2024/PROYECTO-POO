(function (window) {
    async function apiRequest(endpoint, options = {}) {
        const {
            method = 'GET',
            body = null,
            auth = true,
            headers = {}
        } = options;

        const requestHeaders = Object.assign(
            {
                Accept: 'application/json'
            },
            headers
        );

        if (body !== null) {
            requestHeaders['Content-Type'] = 'application/json';
        }

        if (auth && window.AuthService) {
            const token = window.AuthService.getToken();
            if (token) {
                requestHeaders.Authorization = `Bearer ${token}`;
            }
        }

        const url = `${window.APP_CONFIG.API_BASE_URL}${endpoint}`;
        const response = await fetch(url, {
            method,
            headers: requestHeaders,
            body: body !== null ? JSON.stringify(body) : undefined
        });

        const contentType = response.headers.get('content-type') || '';
        const payload = contentType.includes('application/json')
            ? await response.json().catch(() => null)
            : await response.text().catch(() => '');

        if (!response.ok) {
            if (response.status === 401 && auth && window.AuthService) {
                window.AuthService.clearSession();
                window.location.replace('index.html');
            }

            let errorMessage = 'Ocurrió un error al procesar la solicitud.';
            if (payload && typeof payload === 'object') {
                errorMessage = payload.message || errorMessage;
                if (payload.fieldErrors) {
                    const details = Object.values(payload.fieldErrors).join('\n');
                    if (details) {
                        errorMessage = `${errorMessage}\n${details}`;
                    }
                }
            } else if (typeof payload === 'string' && payload.trim()) {
                errorMessage = payload;
            }

            const err = new Error(errorMessage);
            err.status = response.status;
            err.payload = payload;
            throw err;
        }

        return payload;
    }

    window.ApiClient = {
        get: (endpoint, options = {}) => apiRequest(endpoint, Object.assign({}, options, { method: 'GET' })),
        post: (endpoint, body, options = {}) => apiRequest(endpoint, Object.assign({}, options, { method: 'POST', body }))
    };
})(window);
