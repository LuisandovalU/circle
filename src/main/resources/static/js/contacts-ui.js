/* =============================================================================
 * contacts-ui.js
 * Interacción del directorio Circle para templates/contacts/index.html:
 *  - Buscador tolerante a errores tipográficos (Levenshtein DP de Algoritmos.js)
 *  - Filtro por tipo de contacto activo
 *  - Circle Compass: barra alfabética A-Z fija a la derecha con onda magnética,
 *    arrastre fluido, puntero flotante que sigue la altura de la letra y scroll-spy
 *  - Carga de fotos de perfil locales opcionales por id_contacto
 * ============================================================================= */

function initCircleDirectory() {
  const inputSearch = document.getElementById('inputSearchContacts');
  const selectType = document.getElementById('selectTypeFilter');
  const filterChips = Array.from(document.querySelectorAll('#typeFilterChips .circle-filter-chip'));
  const btnClear = document.getElementById('btnClearSearch');
  const hintBox = document.getElementById('searchApproxHint');
  const emptyFiltered = document.getElementById('emptyFilteredState');
  const compass = document.getElementById('circleCompass');
  const beacon = document.getElementById('compassBeacon');
  const beaconGlyph = beacon ? beacon.querySelector('.compass-beacon-glyph') : null;
  const sections = Array.from(document.querySelectorAll('.directory-section'));
  const rows = Array.from(document.querySelectorAll('.directory-row'));

  // Hidratar fotos de perfil (personalizadas en localStorage o pool determinista con fallback offline)
  if (typeof CircleAvatars !== 'undefined') {
    CircleAvatars.hydrateAll();
  }

  let beaconTimer = null;
  let compassKeys = [];
  let lastJumpedLetter = null;

  function showBeacon(letter, anchorBtn) {
    if (!beacon) return;
    if (beaconGlyph) {
      beaconGlyph.textContent = letter;
    } else {
      beacon.textContent = letter;
    }
    if (anchorBtn) {
      const rect = anchorBtn.getBoundingClientRect();
      const clampedY = Math.max(76, Math.min(window.innerHeight - 44, rect.top + rect.height / 2));
      beacon.style.top = `${clampedY}px`;
    }
    beacon.classList.add('is-visible');
    clearTimeout(beaconTimer);
    beaconTimer = setTimeout(() => beacon.classList.remove('is-visible'), 580);
  }

  function setActiveCompassKey(letter) {
    if (!compass) return;
    compassKeys.forEach((btn) => {
      btn.classList.toggle('is-active', btn.getAttribute('data-letter') === letter);
    });
  }

  function clearWave() {
    compassKeys.forEach((btn) => {
      btn.classList.remove('wave-focus', 'wave-near');
    });
  }

  function applyWaveAtIndex(focusIdx) {
    compassKeys.forEach((btn, idx) => {
      const dist = Math.abs(idx - focusIdx);
      btn.classList.toggle('wave-focus', dist === 0);
      btn.classList.toggle('wave-near', dist === 1);
    });
  }

  function jumpToLetter(letter, anchorBtn, instant) {
    const targetSection = document.getElementById(`letter-group-${letter}`);
    if (!targetSection || targetSection.classList.contains('d-none')) {
      return;
    }
    showBeacon(letter, anchorBtn);
    setActiveCompassKey(letter);
    targetSection.scrollIntoView({ behavior: instant ? 'auto' : 'smooth', block: 'start' });

    const header = targetSection.querySelector('.directory-letter-bar');
    if (header) {
      header.classList.remove('letter-jump-pulse');
      void header.offsetWidth;
      header.classList.add('letter-jump-pulse');
      setTimeout(() => header.classList.remove('letter-jump-pulse'), 550);
    }
  }

  function refreshCompassAvailability() {
    if (!compass) return;
    const visibleLetters = new Set(
      sections
        .filter((s) => !s.classList.contains('d-none'))
        .map((s) => s.getAttribute('data-letter'))
    );
    compassKeys.forEach((btn) => {
      const letter = btn.getAttribute('data-letter');
      btn.classList.toggle('has-items', visibleLetters.has(letter));
    });
  }

  function findClosestKeyAtY(clientY) {
    if (!compassKeys.length) return { btn: null, idx: -1 };
    let bestIdx = -1;
    let bestDist = Infinity;
    compassKeys.forEach((btn, idx) => {
      const rect = btn.getBoundingClientRect();
      const centerY = rect.top + rect.height / 2;
      const d = Math.abs(clientY - centerY);
      if (d < bestDist) {
        bestDist = d;
        bestIdx = idx;
      }
    });
    return { btn: compassKeys[bestIdx] || null, idx: bestIdx };
  }

  // Construir teclas A-Z + # en la brújula lateral
  if (compass) {
    const alphabet = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ#'.split('');
    compass.innerHTML = alphabet
      .map(
        (l) =>
          `<button type="button" class="compass-key" data-letter="${l}" aria-label="Ir a la letra ${l}">${l}</button>`
      )
      .join('');
    compassKeys = Array.from(compass.querySelectorAll('.compass-key'));

    let scrubbing = false;

    const interactAtY = (clientY, instant) => {
      const { btn, idx } = findClosestKeyAtY(clientY);
      if (!btn || idx < 0) return;
      applyWaveAtIndex(idx);
      if (!btn.classList.contains('has-items')) return;

      const letter = btn.getAttribute('data-letter');
      if (instant && letter === lastJumpedLetter) {
        showBeacon(letter, btn);
        return;
      }
      lastJumpedLetter = letter;
      jumpToLetter(letter, btn, instant);
    };

    compass.addEventListener('pointerdown', (e) => {
      e.preventDefault();
      scrubbing = true;
      lastJumpedLetter = null;
      compass.classList.add('is-scrubbing');
      interactAtY(e.clientY, false);
    });

    compass.addEventListener('pointermove', (e) => {
      if (scrubbing) return;
      const { idx } = findClosestKeyAtY(e.clientY);
      if (idx >= 0) applyWaveAtIndex(idx);
    });

    compass.addEventListener('pointerleave', () => {
      if (!scrubbing) clearWave();
    });

    window.addEventListener('pointermove', (e) => {
      if (!scrubbing) return;
      interactAtY(e.clientY, true);
    });

    const stopScrubbing = () => {
      if (!scrubbing) return;
      scrubbing = false;
      lastJumpedLetter = null;
      compass.classList.remove('is-scrubbing');
      clearWave();
    };

    window.addEventListener('pointerup', stopScrubbing);
    window.addEventListener('pointercancel', stopScrubbing);

    refreshCompassAvailability();
  }

  // Scroll-spy para resaltar la letra visible al hacer scroll normal
  const updateActiveOnScroll = () => {
    let current = null;
    for (const s of sections) {
      if (s.classList.contains('d-none')) continue;
      const rect = s.getBoundingClientRect();
      if (rect.top <= 48) {
        current = s.getAttribute('data-letter');
      }
    }
    if (!current) {
      const firstVisible = sections.find((s) => !s.classList.contains('d-none'));
      if (firstVisible) current = firstVisible.getAttribute('data-letter');
    }
    if (current) setActiveCompassKey(current);
  };

  window.addEventListener('scroll', updateActiveOnScroll, { passive: true });
  updateActiveOnScroll();

  // Filtrado en vivo + tolerancia a errores con Algoritmos.distanciaLevenshtein
  function applyFilters() {
    const query = (inputSearch ? inputSearch.value : '').trim();
    const typeFilter = selectType ? selectType.value : '-1';

    const matchesByRow = rows.map((row) => {
      const name = row.getAttribute('data-search-name') || '';
      const nick = row.getAttribute('data-search-nick') || '';
      const mediaText = row.getAttribute('data-search-media') || '';
      const typeIds = (row.getAttribute('data-type-ids') || '').split(',').filter(Boolean);

      const passType = typeFilter === '-1' || typeIds.includes(typeFilter);
      if (!passType) return { row, exact: false, approx: false };

      if (!query) return { row, exact: true, approx: false };

      const qNorm = Algoritmos.normalizar(query);
      const haystack = Algoritmos.normalizar(`${name} ${nick} ${mediaText}`);
      if (haystack.includes(qNorm)) {
        return { row, exact: true, approx: false };
      }

      if (qNorm.length >= 3) {
        const tokens = Algoritmos.normalizar(`${name} ${nick}`).split(/\s+/).filter(Boolean);
        let minDist = Infinity;
        let maxSim = 0;
        for (const t of tokens) {
          const d = Algoritmos.distanciaLevenshtein(qNorm, t);
          const s = Algoritmos.similitudTexto(qNorm, t);
          if (d < minDist) {
            minDist = d;
            maxSim = s;
          }
        }
        const limit = qNorm.length <= 4 ? 1 : qNorm.length <= 8 ? 2 : 3;
        if (minDist <= limit && maxSim >= 0.55) {
          return { row, exact: false, approx: true };
        }
      }
      return { row, exact: false, approx: false };
    });

    const hasExact = matchesByRow.some((m) => m.exact);
    let visibleCount = 0;

    matchesByRow.forEach(({ row, exact, approx }) => {
      const show = hasExact ? exact : approx;
      row.classList.toggle('d-none', !show);
      if (show) visibleCount += 1;
    });

    sections.forEach((section) => {
      const anyVisible = section.querySelector('.directory-row:not(.d-none)') !== null;
      section.classList.toggle('d-none', !anyVisible);
    });

    if (hintBox) {
      if (query && !hasExact && visibleCount > 0) {
        hintBox.innerHTML = `<div class="alert alert-info py-2 px-3 small mb-3">No hubo coincidencia exacta para <strong>"${query.replace(/</g, '&lt;')}"</strong>. Mostrando resultados parecidos.</div>`;
      } else {
        hintBox.innerHTML = '';
      }
    }

    if (emptyFiltered) {
      emptyFiltered.classList.toggle('d-none', visibleCount > 0 || rows.length === 0);
    }

    refreshCompassAvailability();
    updateActiveOnScroll();
  }

  function updateClearButton() {
    if (!btnClear) return;
    const hasQuery = inputSearch && inputSearch.value.trim().length > 0;
    const hasFilter = selectType && selectType.value !== '-1';
    btnClear.classList.toggle('d-none', !hasQuery && !hasFilter);
  }

  if (inputSearch) {
    inputSearch.addEventListener('input', () => {
      updateClearButton();
      applyFilters();
    });
  }

  if (selectType) selectType.addEventListener('change', applyFilters);

  filterChips.forEach((chip) => {
    chip.addEventListener('click', () => {
      const typeId = chip.getAttribute('data-type-id') || '-1';
      if (selectType) selectType.value = typeId;
      filterChips.forEach((c) => c.classList.toggle('is-active', c === chip));
      updateClearButton();
      applyFilters();
    });
  });

  if (btnClear) {
    btnClear.addEventListener('click', () => {
      if (inputSearch) {
        inputSearch.value = '';
        inputSearch.focus();
      }
      if (selectType) selectType.value = '-1';
      filterChips.forEach((c) => c.classList.toggle('is-active', c.getAttribute('data-type-id') === '-1'));
      updateClearButton();
      applyFilters();
    });
  }

  updateClearButton();
}

document.addEventListener('DOMContentLoaded', initCircleDirectory);
