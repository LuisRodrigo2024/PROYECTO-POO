document.addEventListener('DOMContentLoaded', () => {
    const togglePasswordBtn = document.getElementById('togglePasswordBtn');
    const passwordInput = document.getElementById('password');
    const loginForm = document.getElementById('loginForm');
    const usuarioInput = document.getElementById('usuario');
    const usuarioError = document.getElementById('usuarioError');
    const passwordError = document.getElementById('passwordError');
    const loginButton = document.getElementById('loginButton');

    if (togglePasswordBtn && passwordInput) {
        togglePasswordBtn.addEventListener('click', () => {
            const isVisible = passwordInput.getAttribute('type') === 'text';
            passwordInput.setAttribute('type', isVisible ? 'password' : 'text');
            togglePasswordBtn.innerHTML = isVisible
                ? '<i class="fa fa-eye"></i> Mostrar Contraseña'
                : '<i class="fa fa-eye-slash"></i> Ocultar Contraseña';
        });
    }

    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();

            const usuario = usuarioInput.value.trim();
            const clave = passwordInput.value.trim();
            let valid = true;

            if (!usuario) {
                usuarioError.style.display = 'block';
                valid = false;
            } else {
                usuarioError.style.display = 'none';
            }

            if (!clave) {
                passwordError.style.display = 'block';
                valid = false;
            } else {
                passwordError.style.display = 'none';
            }

            if (!valid) return;

            loginButton.disabled = true;
            try {
                const response = await window.ApiClient.post(
                    '/login',
                    { usuario, clave },
                    { auth: false }
                );

                window.AuthService.saveSession(response);
                const roleLabel = response.rol || (response.posicion === 1 ? 'EMPLEADO' : 'PROFESOR');

                await window.Alerts.showSuccess(
                    'Éxito',
                    `Inicio de sesión exitoso como ${roleLabel}`
                );

                window.location.href = response.posicion === 2 ? 'profesor.html' : 'main.html';
            } catch (error) {
                await window.Alerts.showError(
                    'Error al autenticar',
                    error.message || 'Usuario o contraseña incorrectos.'
                );
                passwordInput.value = '';
            } finally {
                loginButton.disabled = false;
            }
        });
    }

    initBackgroundCanvas();
});

function initBackgroundCanvas() {
    const canvas = document.getElementById('backgroundCanvas');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');

    const imagePaths = [
        'assets/img/cuaderno.png',
        'assets/img/borrador.png',
        'assets/img/lapiz.png',
        'assets/img/triangular-ruler.png',
        'assets/img/ruler.png',
        'assets/img/pencil.png',
        'assets/img/open-book.png',
        'assets/img/books.png'
    ];

    const ITEM_SIZE = 120;
    const MIN_SPEED = 0.6;
    const MAX_SPEED = 1.1;

    const initialPositions = [
        { x: 50, y: 80 },
        { x: 260, y: 220 },
        { x: 860, y: 420 },
        { x: 1120, y: 360 },
        { x: 180, y: 420 },
        { x: 760, y: 90 },
        { x: 480, y: 460 },
        { x: 1200, y: 120 }
    ];

    function resizeCanvas() {
        canvas.width = window.innerWidth;
        canvas.height = window.innerHeight;
    }

    window.addEventListener('resize', resizeCanvas);
    resizeCanvas();

    const items = initialPositions.map((pos, idx) => {
        const img = new Image();
        img.src = imagePaths[idx % imagePaths.length];
        const sx = (Math.random() * (MAX_SPEED - MIN_SPEED) + MIN_SPEED) * (Math.random() > 0.5 ? 1 : -1);
        const sy = (Math.random() * (MAX_SPEED - MIN_SPEED) + MIN_SPEED) * (Math.random() > 0.5 ? 1 : -1);
        return { img, x: pos.x, y: pos.y, size: ITEM_SIZE, sx, sy };
    });

    function animate() {
        ctx.clearRect(0, 0, canvas.width, canvas.height);
        for (const item of items) {
            item.x += item.sx;
            item.y += item.sy;
            if (item.x <= 0 || item.x + item.size >= canvas.width) item.sx *= -1;
            if (item.y <= 0 || item.y + item.size >= canvas.height) item.sy *= -1;
            if (item.img.complete) {
                ctx.drawImage(item.img, item.x, item.y, item.size, item.size);
            }
        }
        requestAnimationFrame(animate);
    }

    animate();
}
