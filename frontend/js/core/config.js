(function (window) {
    const isStandardWebPort =
        window.location.port === '' ||
        window.location.port === '80' ||
        window.location.port === '443';

    const defaultApiBase = isStandardWebPort
        ? '/api/colegio'
        : 'http://localhost:8080/api/colegio';

    window.APP_CONFIG = Object.assign(
        {
            API_BASE_URL: defaultApiBase
        },
        window.APP_CONFIG || {}
    );
})(window);
