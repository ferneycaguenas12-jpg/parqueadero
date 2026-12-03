document.addEventListener('DOMContentLoaded', function () {
  var chips = document.querySelectorAll('[data-filtro]');
  var filas = Array.prototype.slice.call(document.querySelectorAll('tr[data-estado]'));
  var vacio = document.getElementById('sinResultados');
  var buscar = document.getElementById('buscar');
  var formBuscar = document.getElementById('formBuscar');
  var filtro = 'todos';

  // Minúsculas y sin tildes, para que "perez" encuentre "Pérez"
  function norm(t) {
    return (t || '').toString().toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
  }

  function cumpleEstado(estado) {
    return filtro === 'todos' ? estado !== 'paused' : estado === filtro;
  }

  // Contador dentro de cada chip
  chips.forEach(function (chip) {
    var f = chip.dataset.filtro;
    var n = filas.filter(function (r) {
      return f === 'todos' ? r.dataset.estado !== 'paused' : r.dataset.estado === f;
    }).length;
    var span = document.createElement('span');
    span.className = 'chip-n';
    span.textContent = ' ' + n;
    chip.appendChild(span);
  });

  function aplicar() {
    var q = norm(buscar ? buscar.value.trim() : '');
    var visibles = 0;
    filas.forEach(function (r) {
      var okTexto = !q || norm(r.dataset.buscar).indexOf(q) !== -1;
      var mostrar = cumpleEstado(r.dataset.estado) && okTexto;
      r.hidden = !mostrar;
      if (mostrar) visibles++;
    });
    if (vacio) vacio.hidden = filas.length === 0 || visibles !== 0;
  }

  chips.forEach(function (chip) {
    chip.addEventListener('click', function () {
      chips.forEach(function (c) { c.classList.remove('is-on'); });
      chip.classList.add('is-on');
      filtro = chip.dataset.filtro;
      aplicar();
    });
  });

  if (buscar) buscar.addEventListener('input', aplicar);
  if (formBuscar) formBuscar.addEventListener('submit', function (e) { e.preventDefault(); aplicar(); });

  aplicar(); // al cargar, oculta las pausadas hasta que se elija "Pausadas"
});