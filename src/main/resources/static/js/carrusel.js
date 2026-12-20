(function () {
    var hero = document.querySelector('.hero');
    if (!hero) { return; }

    var slides = hero.querySelectorAll('.slide');
    if (slides.length < 2) { return; }

    var puntos = hero.querySelectorAll('.punto');
    var btnPrev = hero.querySelector('.prev');
    var btnNext = hero.querySelector('.next');
    var btnPausa = hero.querySelector('.hero-pausa');

    var actual = 0;
    var temporizador = null;
    var pausado = false;

    function mostrar(indice) {
        actual = (indice + slides.length) % slides.length;
        slides.forEach(function (s, n) { s.classList.toggle('activa', n === actual); });
        puntos.forEach(function (p, n) { p.classList.toggle('activo', n === actual); });
    }

    function detener() {
        if (temporizador) { clearInterval(temporizador); temporizador = null; }
    }

    function iniciar() {
        detener();
        if (!pausado) {
            temporizador = setInterval(function () { mostrar(actual + 1); }, 5000);
        }
    }

    if (btnPrev) {
        btnPrev.addEventListener('click', function () { mostrar(actual - 1); iniciar(); });
    }
    if (btnNext) {
        btnNext.addEventListener('click', function () { mostrar(actual + 1); iniciar(); });
    }
    puntos.forEach(function (p, n) {
        p.addEventListener('click', function () { mostrar(n); iniciar(); });
    });

    if (btnPausa) {
        btnPausa.addEventListener('click', function () {
            pausado = !pausado;
            btnPausa.querySelector('i').className = pausado ? 'bi bi-play-fill' : 'bi bi-pause-fill';
            btnPausa.setAttribute('aria-label', pausado ? 'Reanudar el carrusel' : 'Pausar el carrusel');
            iniciar();
        });
    }

    // No avanzar mientras la pestaña está oculta
    document.addEventListener('visibilitychange', function () {
        if (document.hidden) { detener(); } else { iniciar(); }
    });

    mostrar(0);
    iniciar();
})();