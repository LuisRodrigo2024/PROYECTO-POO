(function (window) {
    const TOKEN_KEY = 'colegio_jwt_token';
    const USER_KEY = 'colegio_user';

    function saveSession(loginResponse) {
        localStorage.setItem(TOKEN_KEY, loginResponse.token);
        const user = {
            codigo: loginResponse.codigo,
            nombre: loginResponse.nombre,
            apellido: loginResponse.apellido,
            posicion: loginResponse.posicion,
            rol: loginResponse.rol
        };
        localStorage.setItem(USER_KEY, JSON.stringify(user));
        localStorage.setItem('userEmpCodigo', String(loginResponse.codigo));
        localStorage.setItem('userEmpNombre', loginResponse.nombre);
    }

    function getToken() {
        return localStorage.getItem(TOKEN_KEY);
    }

    function getUser() {
        const raw = localStorage.getItem(USER_KEY);
        if (!raw) return null;
        try {
            return JSON.parse(raw);
        } catch {
            return null;
        }
    }

    function clearSession() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
        localStorage.removeItem('userEmpCodigo');
        localStorage.removeItem('userEmpNombre');
    }

    function requireAuth(allowedPositions, redirectTo = 'index.html') {
        const token = getToken();
        const user = getUser();
        if (!token || !user) {
            clearSession();
            window.location.replace(redirectTo);
            return null;
        }
        if (Array.isArray(allowedPositions) && !allowedPositions.includes(user.posicion)) {
            window.location.replace(user.posicion === 2 ? 'profesor.html' : 'main.html');
            return null;
        }
        return user;
    }

    function logout(redirectTo = 'home.html') {
        clearSession();
        window.location.href = redirectTo;
    }

    window.AuthService = {
        saveSession,
        getToken,
        getUser,
        clearSession,
        requireAuth,
        logout
    };
})(window);
