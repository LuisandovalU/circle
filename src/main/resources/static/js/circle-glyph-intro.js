/* =============================================================================
 * circle-glyph-intro.js
 * Animación generativa en Canvas 2D (0 dependencias) que dibuja el logo de Circle
 * combinando estelas orbitales, matriz de signos/glifos raros y arcos vectoriales.
 * Muestrea dinámicamente /img/logo.png para construir la silueta real del logo.
 * ============================================================================= */

(() => {
  const GLYPHS = ['·', '∘', '+', '×', '▫', '▪', '◇', '◆', '◈', '■', '●', '✦', '⊹', '⌘', '⌁', '≡', '⬡', '░', '▒', '▓'];
  const PALETTE = [
    '#f97316', // naranja cálido
    '#fb923c', // ámbar brillante
    '#f59e0b', // dorado
    '#22c55e', // verde esmeralda
    '#38bdf8', // cian eléctrico
    '#6366f1', // índigo
    '#ec4899', // magenta suave
    '#f8fafc'  // blanco puro
  ];

  function loadLogoField(src, gridSize) {
    return new Promise((resolve) => {
      const img = new Image();
      img.crossOrigin = 'anonymous';
      img.onload = () => {
        const off = document.createElement('canvas');
        off.width = gridSize;
        off.height = gridSize;
        const octx = off.getContext('2d', { willReadFrequently: true });
        octx.clearRect(0, 0, gridSize, gridSize);

        // Centrar el logo con margen limpio
        const pad = gridSize * 0.1;
        const avail = gridSize - pad * 2;
        const scale = Math.min(avail / img.width, avail / img.height);
        const w = img.width * scale;
        const h = img.height * scale;
        octx.drawImage(img, (gridSize - w) / 2, (gridSize - h) / 2, w, h);

        const data = octx.getImageData(0, 0, gridSize, gridSize).data;
        const field = new Float32Array(gridSize * gridSize);
        for (let i = 0; i < gridSize * gridSize; i++) {
          const r = data[i * 4];
          const g = data[i * 4 + 1];
          const b = data[i * 4 + 2];
          const a = data[i * 4 + 3] / 255;
          const lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
          field[i] = a * Math.max(lum, 0.35);
        }
        resolve(field);
      };
      img.onerror = () => {
        // Respaldo matemático si la imagen no estuviera disponible
        const field = new Float32Array(gridSize * gridSize);
        const cx = gridSize / 2;
        const cy = gridSize / 2;
        for (let y = 0; y < gridSize; y++) {
          for (let x = 0; x < gridSize; x++) {
            const dx = (x - cx) / (gridSize * 0.42);
            const dy = (y - cy) / (gridSize * 0.42);
            const d = Math.hypot(dx, dy);
            const ring = Math.exp(-Math.pow((d - 0.65) * 6, 2));
            const head1 = Math.exp(-Math.pow((Math.hypot(dx, dy + 0.42) - 0.16) * 9, 2));
            const head2 = Math.exp(-Math.pow((Math.hypot(dx + 0.42, dy + 0.15) - 0.14) * 9, 2));
            const head3 = Math.exp(-Math.pow((Math.hypot(dx - 0.44, dy + 0.15) - 0.13) * 9, 2));
            field[y * gridSize + x] = Math.min(1, ring + head1 + head2 + head3);
          }
        }
        resolve(field);
      };
      img.src = src;
    });
  }

  function mountGlyphCanvas(canvas) {
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const logoSrc = canvas.getAttribute('data-logo-src') || '/img/logo.png';
    const mode = canvas.getAttribute('data-glyph-mode') || 'hero'; // 'hero' o 'banner'
    const reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    const gridSize = mode === 'banner' ? 40 : 48;

    let width = 0;
    let height = 0;
    let dpr = Math.min(window.devicePixelRatio || 1, 2);
    let field = null;
    let rafId = null;
    let pointer = { x: -9999, y: -9999, active: false };

    // Partículas/estelas orbitales para la fase de convergencia
    const orbitCount = mode === 'banner' ? 68 : 115;
    const orbits = Array.from({ length: orbitCount }, (_, i) => ({
      angle: (i / orbitCount) * Math.PI * 2 + Math.random() * 0.6,
      radiusNorm: 0.22 + (i % 19) * 0.042 + Math.random() * 0.04,
      speed: (0.42 + Math.random() * 0.75) * (i % 2 === 0 ? 1 : -1),
      arcLen: 0.24 + Math.random() * 0.48,
      color: PALETTE[i % PALETTE.length],
      width: 1 + Math.random() * 1.4
    }));

    function resize() {
      const rect = canvas.getBoundingClientRect();
      width = Math.max(200, rect.width);
      height = Math.max(140, rect.height);
      dpr = Math.min(window.devicePixelRatio || 1, 2);
      canvas.width = Math.round(width * dpr);
      canvas.height = Math.round(height * dpr);
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    }

    resize();
    window.addEventListener('resize', resize, { passive: true });

    canvas.addEventListener('pointermove', (e) => {
      const rect = canvas.getBoundingClientRect();
      pointer = { x: e.clientX - rect.left, y: e.clientY - rect.top, active: true };
    });
    canvas.addEventListener('pointerleave', () => {
      pointer.active = false;
    });

    const startTime = performance.now();

    function drawFrame(now) {
      const elapsed = (now - startTime) * 0.001;
      // Ciclo de 11s: 0..2.4s converge, 2.4..8.6s logo vivo de signos, 8.6..11s dispersa y repite
      const cycle = reduceMotion ? 4.5 : (elapsed % 11.0);
      let assemble = 1;
      let orbitAlpha = 0.22;

      if (cycle < 2.2) {
        const t = cycle / 2.2;
        assemble = t * t * (3 - 2 * t);
        orbitAlpha = 0.92 - assemble * 0.68;
      } else if (cycle > 8.8) {
        const t = (cycle - 8.8) / 2.2;
        assemble = 1 - t * t * (3 - 2 * t);
        orbitAlpha = 0.24 + (1 - assemble) * 0.7;
      }

      // Fondo grafito profundo
      ctx.fillStyle = '#141417';
      ctx.fillRect(0, 0, width, height);

      // Centro del dibujo (en modo banner se recarga a la derecha en escritorio)
      const cx = (mode === 'banner' && width > 640) ? width * 0.77 : width * 0.5;
      const cy = height * 0.5;
      const boxSize = Math.min(width * (mode === 'banner' ? 0.55 : 0.88), height * 0.9);

      // 1. Estelas orbitales concéntricas (convergencia / dispersión)
      ctx.save();
      ctx.lineCap = 'round';
      for (const orb of orbits) {
        const r = boxSize * orb.radiusNorm * (1.28 - assemble * 0.34);
        const a0 = orb.angle + elapsed * orb.speed;
        const a1 = a0 + orb.arcLen * (1.15 - assemble * 0.45);
        ctx.beginPath();
        ctx.strokeStyle = orb.color;
        ctx.globalAlpha = orbitAlpha * 0.68;
        ctx.lineWidth = orb.width;
        ctx.arc(cx, cy, Math.max(8, r), a0, a1);
        ctx.stroke();
      }
      ctx.restore();

      // 2. Rejilla de glifos / signos raros que materializan el logo de Circle
      if (field) {
        const cell = boxSize / gridSize;
        const startX = cx - boxSize / 2;
        const startY = cy - boxSize / 2;
        const fontSize = Math.max(8, Math.round(cell * 0.96));

        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.font = `700 ${fontSize}px ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace`;

        const tick = Math.floor(elapsed * 7);

        for (let gy = 0; gy < gridSize; gy++) {
          for (let gx = 0; gx < gridSize; gx++) {
            const val = field[gy * gridSize + gx];
            const px = startX + (gx + 0.5) * cell;
            const py = startY + (gy + 0.5) * cell;

            // Distancia normalizada desde el centro para onda de aparición
            const nx = (gx / (gridSize - 1)) * 2 - 1;
            const ny = (gy / (gridSize - 1)) * 2 - 1;
            const dist = Math.hypot(nx, ny);

            // Campo de interferencia radial sutil fuera del logo (estética neural/vectorial)
            const wave = 0.5 + 0.5 * Math.sin(dist * 11 - elapsed * 2.4 + Math.atan2(ny, nx) * 3);
            const halo = val < 0.08 ? Math.max(0, (1 - dist * 0.92) * wave * 0.24) : 0;

            const intensity = Math.max(val, halo);
            if (intensity < 0.09) continue;

            // Revelado progresivo desde el centro
            const reveal = Math.max(0, Math.min(1, (assemble * 1.45) - dist * 0.48));
            if (reveal <= 0.04) continue;

            // Reacción magnética al cursor
            let boost = 0;
            if (pointer.active) {
              const pd = Math.hypot(px - pointer.x, py - pointer.y);
              if (pd < 80) boost = (1 - pd / 80) * 0.65;
            }

            const energy = Math.min(1, intensity * reveal + boost);
            const hash = (gx * 37 + gy * 17 + (val > 0.2 ? Math.floor(tick * 0.45) : tick)) & 255;

            let glyphIdx;
            if (val > 0.35) {
              // Núcleo del logo: signos densos y geométricos
              glyphIdx = 6 + (hash % (GLYPHS.length - 6));
            } else {
              // Halo periférico: signos finos
              glyphIdx = hash % 7;
            }

            // Color dinámico por ángulo + energía (blanco brillante en el núcleo del logo)
            let color;
            if (val > 0.62 && (hash % 5 === 0 || boost > 0.25)) {
              color = '#ffffff';
            } else {
              const angleBucket = Math.floor(((Math.atan2(ny, nx) + Math.PI) / (Math.PI * 2)) * PALETTE.length);
              const colorIdx = (angleBucket + Math.floor(dist * 3) + (hash % 2)) % PALETTE.length;
              color = PALETTE[colorIdx];
            }

            ctx.fillStyle = color;
            ctx.globalAlpha = Math.min(1, val > 0.2 ? (0.45 + energy * 0.55) : (energy * 0.55));
            ctx.fillText(GLYPHS[glyphIdx], px, py);
          }
        }
      }

      // 3. Arcos vectoriales finos cruzando los nodos del logo (como en el video)
      ctx.save();
      ctx.globalAlpha = assemble * 0.68;
      ctx.lineWidth = 1.35;
      const arcColors = ['#38bdf8', '#f97316', '#f8fafc', '#22c55e'];
      for (let i = 0; i < arcColors.length; i++) {
        const offset = (i - 1.5) * (boxSize * 0.14);
        const lift = Math.sin(elapsed * 1.4 + i * 1.2) * (boxSize * 0.06);
        ctx.beginPath();
        ctx.strokeStyle = arcColors[i];
        ctx.moveTo(cx - boxSize * 0.46, cy + offset + boxSize * 0.12);
        ctx.quadraticCurveTo(cx + offset * 0.4, cy - boxSize * 0.26 + lift, cx + boxSize * 0.46, cy - offset * 0.6 + boxSize * 0.12);
        ctx.stroke();
      }
      ctx.restore();

      ctx.globalAlpha = 1;
      if (!reduceMotion) {
        rafId = requestAnimationFrame(drawFrame);
      }
    }

    loadLogoField(logoSrc, gridSize).then((loadedField) => {
      field = loadedField;
      drawFrame(performance.now());
    });

    // Pausar cuando la pestaña no está visible para ahorrar batería/CPU
    document.addEventListener('visibilitychange', () => {
      if (document.hidden && rafId) {
        cancelAnimationFrame(rafId);
        rafId = null;
      } else if (!document.hidden && !reduceMotion && !rafId && field) {
        rafId = requestAnimationFrame(drawFrame);
      }
    });
  }

  document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('canvas[data-circle-glyph-intro]').forEach(mountGlyphCanvas);
  });
})();
