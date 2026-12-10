/* =============================================================================
 * avatar-resolver.js
 * Hidrata los avatares de Circle con fotos realistas y variadas ("de todo un poco"):
 *  1. Prioridad absoluta a la foto personalizada guardada por el usuario en localStorage
 *  2. Si no hay foto personalizada, asigna de forma determinista por id_contacto:
 *       ~50% retratos realistas (randomuser.me, sin API key)
 *       ~25% fotos casuales variadas: paisajes, mascotas, café, ciudad (picsum.photos)
 *       ~25% iniciales minimalistas (como en una agenda real de celular)
 *  3. Fallback automático (onerror): si no hay internet, restaura las iniciales
 *     limpiamente sin mostrar íconos de imagen rota.
 * ============================================================================= */

const CircleAvatars = (() => {
  const STORAGE_KEY = 'agenda_web_5cm52_fotos_v1';

  // Heurística ligera de primer nombre para que los retratos coincidan de forma natural
  const FEMALE_EXACT = new Set([
    'amelie', 'amina', 'beatriz', 'bianca', 'camila', 'chloe', 'chiara', 'daniela',
    'daria', 'elena', 'eun-ji', 'fernanda', 'freya', 'fatima', 'giulia', 'guadalupe',
    'grace', 'hannah', 'helena', 'isabel', 'ines', 'isabella', 'juliana', 'karina',
    'klara', 'kavya', 'lucia', 'lorena', 'linnea', 'maria', 'min-seo', 'monica',
    'natalia', 'nadia', 'natsuki', 'olivia', 'oriana', 'paula', 'priya', 'quetzalli',
    'renata', 'rafaela', 'sofia', 'sienna', 'tessa', 'tania', 'uma', 'ursula',
    'valentina', 'valerie', 'veronica', 'wendy', 'ximena', 'yuki', 'yael', 'yolanda',
    'zoe', 'laura', 'claire', 'mei'
  ]);

  function normalizeFirstName(name) {
    if (!name) return '';
    return name
      .trim()
      .split(/\s+/)[0]
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase();
  }

  function hashInt(n) {
    let x = ((Number(n) || 1) * 2654435761) >>> 0;
    x ^= x >>> 16;
    return x >>> 0;
  }

  function resolveAvatarUrl(contactId, fullName) {
    const h = hashInt(contactId);
    const bucket = h % 100;

    // ~25% conservan iniciales (como en cualquier agenda real)
    if (bucket < 25) {
      return null;
    }

    // ~25% fotos casuales variadas (paisajes, mascotas, viajes, objetos)
    if (bucket < 50) {
      return `https://picsum.photos/seed/circle-avatar-${contactId}/200/200`;
    }

    // ~50% retratos realistas
    const first = normalizeFirstName(fullName);
    const isFemale = FEMALE_EXACT.has(first) || (first.endsWith('a') && !['luca', 'joshua', 'nikola', 'sasha'].includes(first));
    const group = isFemale ? 'women' : 'men';
    const portraitIndex = (h % 94) + 1;
    return `https://randomuser.me/api/portraits/${group}/${portraitIndex}.jpg`;
  }

  function applyImageWithFallback(el, url, initials, altText) {
    const img = document.createElement('img');
    img.src = url;
    img.alt = altText || 'Foto de contacto';
    img.loading = 'lazy';
    img.decoding = 'async';
    img.referrerPolicy = 'no-referrer';
    img.addEventListener('error', () => {
      el.textContent = initials;
    });
    el.textContent = '';
    el.appendChild(img);
  }

  function hydrateAll() {
    let customPhotos = {};
    if (typeof localStorage !== 'undefined') {
      try {
        customPhotos = JSON.parse(localStorage.getItem(STORAGE_KEY) || '{}');
      } catch (e) {
        customPhotos = {};
      }
    }

    document.querySelectorAll('[data-avatar-contact-id]').forEach((el) => {
      const cid = el.getAttribute('data-avatar-contact-id');
      if (!cid) return;
      const initials = (el.textContent || '').trim() || '??';
      const fullName = el.getAttribute('data-avatar-name') || '';

      if (customPhotos[cid]) {
        applyImageWithFallback(el, customPhotos[cid], initials, fullName);
        return;
      }

      const url = resolveAvatarUrl(cid, fullName);
      if (url) {
        applyImageWithFallback(el, url, initials, fullName);
      }
    });
  }

  return { hydrateAll, resolveAvatarUrl };
})();
