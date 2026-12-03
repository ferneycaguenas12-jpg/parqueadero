(function () {
  const form = document.getElementById('pagoForm');
  if (!form) return;
  const valor = parseFloat(form.dataset.valor) || 0;
  const vence = form.dataset.vence;
  const tipo = form.dataset.tipo;
  const cantidad = document.getElementById('cantidad');
  const total = document.getElementById('resTotal');
  const nuevo = document.getElementById('resNuevo');
  const aviso = document.getElementById('resAviso');

  function actualizar() {
    const n = Math.max(1, parseInt(cantidad.value, 10) || 1);
    const d = Parq.sumar(vence, tipo, n);
    const hoy = new Date();
    hoy.setHours(0, 0, 0, 0);
    total.textContent = Parq.moneda(valor * n);
    nuevo.textContent = Parq.fecha(d);
    aviso.hidden = !(d < hoy);
  }

  cantidad.addEventListener('input', actualizar);
  actualizar();
})();