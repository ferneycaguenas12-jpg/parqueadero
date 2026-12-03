(function () {
  const f = document.getElementById('fechaHoy');
  if (f) {
    const t = new Date().toLocaleDateString('es-CO',
      { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
    f.textContent = t.charAt(0).toUpperCase() + t.slice(1);
  }

  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
  document.querySelectorAll('[data-count]').forEach(el => {
    const fin = parseInt(el.dataset.count, 10) || 0;
    if (fin === 0) return;
    const t0 = performance.now();
    const dur = 600;
    function paso(t) {
      const p = Math.min((t - t0) / dur, 1);
      el.textContent = Math.round(fin * (1 - Math.pow(1 - p, 3)));
      if (p < 1) requestAnimationFrame(paso);
    }
    requestAnimationFrame(paso);
  });
})();