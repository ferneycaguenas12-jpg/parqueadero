document.addEventListener('DOMContentLoaded', function () {
  var boton = document.getElementById('verClave');
  var campo = document.getElementById('password');
  if (!boton || !campo) return;

  boton.addEventListener('click', function () {
    var estabaOculta = campo.type === 'password';
    campo.type = estabaOculta ? 'text' : 'password';
    boton.querySelector('.txt').textContent = estabaOculta ? 'Ocultar' : 'Ver';
    var icono = boton.querySelector('i');
    if (icono) icono.className = estabaOculta ? 'bi bi-eye-slash' : 'bi bi-eye';
    campo.focus();
  });
});