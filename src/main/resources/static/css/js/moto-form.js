(function () {
  const form = document.getElementById('registroForm');
  if (!form) return;
  const valor = document.getElementById('valor');
  const cantidad = document.getElementById('cantidad');
  const ingreso = document.getElementById('fechaIngreso');
  const total = document.getElementById('resTotal');
  const hasta = document.getElementById('resHasta');

  function actualizar() {
    const v = parseFloat(valor.value) || 0;
    const n = Math.max(1, parseInt(cantidad.value, 10) || 1);
    const plan = form.querySelector('input[name="tipo"]:checked');
    total.textContent = Parq.moneda(v * n);
    hasta.textContent = (plan && ingreso.value)
      ? Parq.fecha(Parq.sumar(ingreso.value, plan.value, n)) : '—';
  }

  form.addEventListener('input', actualizar);
  form.addEventListener('change', actualizar);
  actualizar();
})();