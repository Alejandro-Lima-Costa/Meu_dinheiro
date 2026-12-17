// Visualizar/ocultar senha nos formulários de autenticação
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.toggle-password').forEach(function (button) {
        button.addEventListener('click', function () {
            const target = document.getElementById(button.dataset.target);
            if (!target) return;
            target.type = target.type === 'password' ? 'text' : 'password';
            button.textContent = target.type === 'password' ? '👁' : '🙈';
        });
    });
});
