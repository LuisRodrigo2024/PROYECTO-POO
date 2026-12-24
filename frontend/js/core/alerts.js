(function (window) {
    const HARVARD_SUCCESS = {
        background: '#A51C30',
        color: '#FFC72C',
        confirmButtonColor: '#FFC72C',
        iconColor: '#FFC72C'
    };

    const HARVARD_ERROR = {
        background: '#FDF5E6',
        color: '#A51C30',
        confirmButtonColor: '#FFC72C',
        iconColor: '#A51C30'
    };

    function showSuccess(title, text) {
        return Swal.fire(Object.assign({
            icon: 'success',
            title,
            text,
            confirmButtonText: 'Aceptar'
        }, HARVARD_SUCCESS));
    }

    function showError(title, text) {
        return Swal.fire(Object.assign({
            icon: 'error',
            title,
            text,
            confirmButtonText: 'Aceptar'
        }, HARVARD_ERROR));
    }

    function showWarning(title, text) {
        return Swal.fire(Object.assign({
            icon: 'warning',
            title,
            text,
            confirmButtonText: 'Aceptar'
        }, HARVARD_ERROR));
    }

    function showLoading(title, text) {
        Swal.fire({
            title,
            text,
            allowOutsideClick: false,
            didOpen: () => Swal.showLoading()
        });
    }

    function closeLoading() {
        Swal.close();
    }

    window.Alerts = {
        showSuccess,
        showError,
        showWarning,
        showLoading,
        closeLoading,
        HARVARD_SUCCESS,
        HARVARD_ERROR
    };
})(window);
