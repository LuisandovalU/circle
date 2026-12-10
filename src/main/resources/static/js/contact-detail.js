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

function renderMailMethod(cell, email) {
  const safe = escapeHtml(email);
  cell.innerHTML = `
    <div class="method-action-row">
      <a class="method-action-link" href="mailto:${encodeURIComponent(email)}">${safe}</a>
      <a class="method-action-pill" href="mailto:${encodeURIComponent(email)}" title="Enviar correo">
        Enviar correo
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
      <a class="method-action-pill" href="tel:${escapeHtml(dial)}" title="Llamar">
        Llamar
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
      <a class="method-action-pill method-action-pill-wa" href="${waUrl}" target="_blank" rel="noopener noreferrer" title="Abrir chat en WhatsApp">
        Abrir WhatsApp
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
          title="Mapa de ${safeAddress}"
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
        <a class="method-action-pill" href="${mapsExternalUrl}" target="_blank" rel="noopener noreferrer">
          Abrir mapa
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
