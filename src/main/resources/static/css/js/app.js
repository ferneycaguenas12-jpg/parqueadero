window.Parq = (function () {
  // Misma regla que plusMonths/plusWeeks/plusDays del servidor
  function sumar(iso, tipo, n) {
    const [y, m, d] = iso.split('-').map(Number);
    if (tipo === 'MENSUAL') {
      const t = new Date(y, m - 1 + n, 1);
      const ultimo = new Date(t.getFullYear(), t.getMonth() + 1, 0).getDate();
      t.setDate(Math.min(d, ultimo));
      return t;
    }
    const dt = new Date(y, m - 1, d);
    dt.setDate(dt.getDate() + (tipo === 'SEMANAL' ? 7 * n : n));
    return dt;
  }
  const fecha = d => d.toLocaleDateString('es-CO', { day: '2-digit', month: '2-digit', year: 'numeric' });
  const moneda = v => '$ ' + Math.round(v).toLocaleString('es-CO');
  return { sumar, fecha, moneda };
})();

document.addEventListener('DOMContentLoaded', () => {
  // Avisos que se cierran solos
    // Confirmaciones antes de pausar/reactivar
    document.querySelectorAll('form[data-confirm]').forEach(function (f) {
      f.addEventListener('submit', function (e) {
        if (!confirm(f.dataset.confirm)) e.preventDefault();
      });
    });
  document.querySelectorAll('[data-autodismiss]').forEach(el => {
    setTimeout(() => {
      el.style.transition = 'opacity .4s';
      el.style.opacity = '0';
      setTimeout(() => el.remove(), 400);
    }, 5000);
  });


  // Placas: mayúsculas y solo letras/números
  document.querySelectorAll('[data-placa]').forEach(i =>
    i.addEventListener('input', () => {
      i.value = i.value.toUpperCase().replace(/[^A-Z0-9]/g, '');
    }));

  // Botones − / +
  document.querySelectorAll('[data-step]').forEach(b =>
    b.addEventListener('click', () => {
      const t = document.getElementById(b.dataset.target);
      t.value = Math.max(1, (parseInt(t.value, 10) || 1) + parseInt(b.dataset.step, 10));
      t.dispatchEvent(new Event('input', { bubbles: true }));
    }));

  // Evitar doble envío (doble toque en el celular)
  document.querySelectorAll('form[data-once]').forEach(f =>
    f.addEventListener('submit', () => {
      const b = f.querySelector('[type=submit]');
      if (b) { b.disabled = true; b.textContent = 'Guardando…'; }
    }));
});