/* =============================================================================
 * contact-detail.js
 * Mejoras progresivas para la ficha de detalle de Circle (detail.html):
 *  - Carga foto de perfil local opcional si existe para el contacto
 *  - Convierte medios de contacto en acciones directas sin API keys:
 *      * Correo electrónico -> mailto:
 *      * Teléfono móvil / fijo -> tel:
 *      * WhatsApp -> https://wa.me/<digitos>
 *      * Dirección -> mini mapa embebido + Ciudad / Municipio / Estado / País
 *        usando OpenStreetMap Nominatim con respaldo automático si falla
 * ============================================================================= */

function initContactDetail() {
  // 1. Hidratar foto de perfil (personalizada en localStorage o pool determinista con fallback offline)
  if (typeof CircleAvatars !== 'undefined') {
    CircleAvatars.hydrateAll();
  }

  // 2. Enriquecer cada medio de contacto según su tipo
  const cells = document.querySelectorAll('[data-method-type][data-method-value]');
  cells.forEach((cell) => {
    const typeName = (cell.getAttribute('data-method-type') || '').toLowerCase();
    const rawValue = (cell.getAttribute('data-method-value') || '').trim();
    if (!rawValue) return;

    if (typeName.includes('correo') || typeName.includes('email') || typeName.includes('mail')) {
      renderMailMethod(cell, rawValue);
    } else if (typeName.includes('whatsapp')) {
      renderWhatsAppMethod(cell, rawValue);
    } else if (typeName.includes('teléfono') || typeName.includes('telefono') || typeName.includes('móvil') || typeName.includes('movil') || typeName.includes('fijo')) {
      renderPhoneMethod(cell, rawValue);
    } else if (typeName.includes('dirección') || typeName.includes('direccion')) {
      renderAddressMethod(cell, rawValue);
    }
  });
}

function escapeHtml(text) {
  return String(text)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

const BRAND_ICONS = {
  whatsapp: '<svg class="pill-brand-icon" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M12.04 2C6.58 2 2.13 6.45 2.13 11.91c0 1.75.46 3.45 1.32 4.95L2.05 22l5.25-1.38a9.86 9.86 0 0 0 4.74 1.2h.01c5.46 0 9.91-4.45 9.91-9.91 0-2.65-1.03-5.14-2.9-7.01A9.82 9.82 0 0 0 12.04 2Zm5.76 14.07c-.24.68-1.41 1.3-1.95 1.38-.5.08-1.13.11-1.82-.11-.42-.13-.96-.31-1.65-.61-2.9-1.25-4.79-4.18-4.93-4.37-.14-.2-1.18-1.57-1.18-2.99 0-1.42.74-2.12 1.01-2.41.26-.29.58-.36.77-.36.19 0 .39 0 .56.01.18.01.42-.07.66.5.24.58.83 2.02.9 2.16.07.14.12.31.02.5-.1.2-.14.31-.29.48-.14.17-.3.38-.43.51-.14.14-.29.3-.13.59.17.29.74 1.22 1.59 1.98 1.09.97 2.01 1.28 2.3 1.42.29.14.46.12.63-.07.17-.2.72-.84.91-1.13.19-.29.39-.24.65-.14.26.1 1.68.79 1.97.94.29.14.48.22.55.34.07.12.07.7-.17 1.38Z"/></svg>',
  phone: '<svg class="pill-brand-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.12.96.36 1.9.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.91.34 1.85.58 2.81.7A2 2 0 0 1 22 16.92Z"/></svg>',
  mail: '<svg class="pill-brand-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="2" y="4" width="20" height="16" rx="2"/><path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7"/></svg>',
  map: '<svg class="pill-brand-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/><circle cx="12" cy="10" r="3"/></svg>'
};

function renderMailMethod(cell, email) {
  const safe = escapeHtml(email);
  cell.innerHTML = `
    <div class="method-action-row">
      <a class="method-action-link" href="mailto:${encodeURIComponent(email)}">${safe}</a>
      <a class="method-action-pill pill-mail" href="mailto:${encodeURIComponent(email)}" title="Enviar correo">
        ${BRAND_ICONS.mail}<span>Correo</span>
      </a>
    </div>
  `;
}

function renderPhoneMethod(cell, phone) {
  const safe = escapeHtml(phone);
  const dial = phone.replace(/[^\d+]/g, '');
  cell.innerHTML = `
    <div class="method-action-row">
      <a class="method-action-link" href="tel:${escapeHtml(dial)}">${safe}</a>
      <a class="method-action-pill pill-call" href="tel:${escapeHtml(dial)}" title="Llamar">
        ${BRAND_ICONS.phone}<span>Llamar</span>
      </a>
    </div>
  `;
}

function renderWhatsAppMethod(cell, phone) {
  const safe = escapeHtml(phone);
  const digits = phone.replace(/\D+/g, '');
  const waUrl = `https://wa.me/${digits}`;
  cell.innerHTML = `
    <div class="method-action-row">
      <a class="method-action-link" href="${waUrl}" target="_blank" rel="noopener noreferrer">${safe}</a>
      <a class="method-action-pill pill-wa" href="${waUrl}" target="_blank" rel="noopener noreferrer" title="Abrir chat en WhatsApp">
        ${BRAND_ICONS.whatsapp}<span>WhatsApp</span>
      </a>
    </div>
  `;
}

function parseFallbackLocation(address) {
  // Extrae una vista limpia de ciudad / país a partir de formatos como "Calle #123, Ciudad (PAIS)"
  const parts = address.split(',').map((p) => p.trim()).filter(Boolean);
  if (parts.length >= 2) {
    return parts.slice(1).join(' · ');
  }
  return address;
}

function renderAddressMethod(cell, address) {
  const safeAddress = escapeHtml(address);
  const fallbackLoc = escapeHtml(parseFallbackLocation(address));
  const encodedFull = encodeURIComponent(address);
  const mapsExternalUrl = `https://www.openstreetmap.org/search?query=${encodedFull}`;
  const fallbackEmbedUrl = `https://maps.google.com/maps?q=${encodedFull}&z=14&output=embed`;

  cell.innerHTML = `
    <div class="contact-map-card">
      <div class="contact-map-frame">
        <iframe
          src="${fallbackEmbedUrl}"
          aria-label="Mapa de ${safeAddress}"
          loading="lazy"
          referrerpolicy="no-referrer-when-downgrade"
          allowfullscreen>
        </iframe>
      </div>
      <div class="contact-map-footer">
        <div class="contact-map-meta">
          <div class="contact-map-place">${fallbackLoc}</div>
          <div class="contact-map-street">${safeAddress}</div>
        </div>
        <a class="method-action-pill pill-map" href="${mapsExternalUrl}" target="_blank" rel="noopener noreferrer">
          ${BRAND_ICONS.map}<span>Mapa</span>
        </a>
      </div>
    </div>
  `;

  // Enriquecer subtítulo (Ciudad · Municipio/Estado · País) con OpenStreetMap Nominatim (sin API key)
  enrichLocationWithNominatim(cell, address);
}

async function enrichLocationWithNominatim(cell, address) {
  const placeEl = cell.querySelector('.contact-map-place');
  const linkEl = cell.querySelector('.contact-map-footer a');
  if (!placeEl) return;

  // Para direcciones con ciudad y código de país, probamos primero dirección completa y luego solo ciudad/país
  const parts = address.split(',').map((p) => p.trim()).filter(Boolean);
  const candidates = [address];
  if (parts.length >= 2) {
    candidates.push(parts.slice(1).join(', ').replace(/[()]/g, ' ').trim());
  }

  for (const query of candidates) {
    try {
      const url = `https://nominatim.openstreetmap.org/search?format=json&addressdetails=1&limit=1&q=${encodeURIComponent(query)}`;
      const res = await fetch(url, {
        headers: { 'Accept-Language': 'es' }
      });
      if (!res.ok) continue;
      const data = await res.json();
      if (!Array.isArray(data) || data.length === 0) continue;

      const hit = data[0];
      const addr = hit.address || {};
      const city = addr.city || addr.town || addr.village || addr.municipality || addr.suburb || '';
      const state = addr.state || addr.county || addr.region || '';
      const country = addr.country || '';

      const pieces = [];
      if (city) pieces.push(city);
      if (state && state.toLowerCase() !== city.toLowerCase()) pieces.push(state);
      if (country) pieces.push(country);

      if (pieces.length > 0) {
        placeEl.textContent = pieces.join(' · ');
      }
      if (linkEl && hit.lat && hit.lon) {
        linkEl.href = `https://www.openstreetmap.org/?mlat=${encodeURIComponent(hit.lat)}&mlon=${encodeURIComponent(hit.lon)}#map=15/${encodeURIComponent(hit.lat)}/${encodeURIComponent(hit.lon)}`;
      }
      return;
    } catch (e) {
      // Sin conexión o bloqueado: mantenemos el respaldo limpio sin errores
      return;
    }
  }
}

document.addEventListener('DOMContentLoaded', initContactDetail);
