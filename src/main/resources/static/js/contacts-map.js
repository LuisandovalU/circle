/* =============================================================================
 * contacts-map.js
 * Mapa interactivo de Circle usando:
 *  - MapLibre GL JS (github.com/maplibre/maplibre-gl-js) — WebGL 60fps
 *  - OpenFreeMap (github.com/hyperknot/openfreemap) — vector tiles sin API key
 *  - OpenStreetMap Nominatim — geocodificación bajo demanda con caché local
 * ============================================================================= */

(() => {
  const MAP_STYLES = {
    positron: 'https://tiles.openfreemap.org/styles/positron',
    liberty: 'https://tiles.openfreemap.org/styles/liberty',
    dark: 'https://tiles.openfreemap.org/styles/dark',
    fiord: 'https://tiles.openfreemap.org/styles/fiord'
  };

  const GEO_CACHE_KEY = 'circle_geo_cache_v1';

  // Coordenadas base de ciudades frecuentes (carga instantánea sin saturar APIs)
  const CITY_COORDS = {
    'cdmx': [19.4326, -99.1332],
    'ciudad de mexico': [19.4326, -99.1332],
    'guadalajara': [20.6597, -103.3496],
    'monterrey': [25.6866, -100.3161],
    'puebla': [19.0414, -98.2063],
    'queretaro': [20.5888, -100.3899],
    'merida': [20.9674, -89.5926],
    'madrid': [40.4168, -3.7038],
    'barcelona': [41.3874, 2.1686],
    'valencia': [39.4699, -0.3763],
    'sevilla': [37.3891, -5.9845],
    'bilbao': [43.2630, -2.9350],
    'buenos aires': [-34.6037, -58.3816],
    'cordoba': [-31.4201, -64.1888],
    'rosario': [-32.9442, -60.6505],
    'mendoza': [-32.8895, -68.8458],
    'bogota': [4.7110, -74.0721],
    'medellin': [6.2442, -75.5812],
    'cali': [3.4516, -76.5320],
    'cartagena': [10.3910, -75.4794],
    'santiago': [-33.4489, -70.6693],
    'valparaiso': [-33.0472, -71.6127],
    'concepcion': [-36.8201, -73.0444],
    'lima': [-12.0464, -77.0428],
    'arequipa': [-16.4090, -71.5375],
    'cusco': [-13.5319, -71.9675],
    'sao paulo': [-23.5505, -46.6333],
    'rio de janeiro': [-22.9068, -43.1729],
    'curitiba': [-25.4284, -49.2733],
    'belo horizonte': [-19.9167, -43.9345],
    'new york': [40.7128, -74.0060],
    'austin': [30.2672, -97.7431],
    'san francisco': [37.7749, -122.4194],
    'chicago': [41.8781, -87.6298],
    'seattle': [47.6062, -122.3321],
    'toronto': [43.6532, -79.3832],
    'montreal': [45.5017, -73.5673],
    'vancouver': [49.2827, -123.1207],
    'london': [51.5072, -0.1276],
    'manchester': [53.4808, -2.2426],
    'edinburgh': [55.9533, -3.1883],
    'paris': [48.8566, 2.3522],
    'lyon': [45.7640, 4.8357],
    'marseille': [43.2965, 5.3698],
    'berlin': [52.5200, 13.4050],
    'munchen': [48.1351, 11.5820],
    'hamburg': [53.5511, 9.9937],
    'roma': [41.9028, 12.4964],
    'milano': [45.4642, 9.1900],
    'firenze': [43.7696, 11.2558],
    'napoli': [40.8518, 14.2681],
    'tokyo': [35.6762, 139.6503],
    'osaka': [34.6937, 135.5023],
    'kyoto': [35.0116, 135.7681],
    'yokohama': [35.4437, 139.6380],
    'seoul': [37.5665, 126.9780],
    'busan': [35.1796, 129.0756],
    'incheon': [37.4563, 126.7052],
    'bengaluru': [12.9716, 77.5946],
    'mumbai': [19.0760, 72.8777],
    'new delhi': [28.6139, 77.2090],
    'hyderabad': [17.3850, 78.4867],
    'sydney': [-33.8688, 151.2093],
    'melbourne': [-37.8136, 144.9631],
    'brisbane': [-27.4705, 153.0260],
    'amsterdam': [52.3676, 4.9041],
    'rotterdam': [51.9244, 4.4777],
    'utrecht': [52.0907, 5.1214],
    'stockholm': [59.3293, 18.0686],
    'goteborg': [57.7089, 11.9746],
    'lisboa': [38.7223, -9.1393],
    'porto': [41.1579, -8.6291],
    'dublin': [53.3498, -6.2603],
    'cork': [51.8985, -8.4756],
    'zurich': [47.3769, 8.5417],
    'geneve': [46.2044, 6.1432],
    'oslo': [59.9139, 10.7522],
    'bergen': [60.3913, 5.3221],
    'athens': [37.9838, 23.7275],
    'thessaloniki': [40.6401, 22.9444],
    'warszawa': [52.2297, 21.0122],
    'krakow': [50.0647, 19.9450],
    'praha': [50.0755, 14.4378],
    'brno': [49.1951, 16.6068],
    'sofia': [42.6977, 23.3219],
    'plovdiv': [42.1354, 24.7453],
    'taipei': [25.0330, 121.5654],
    'taichung': [24.1477, 120.6736],
    'montevideo': [-34.9011, -56.1645],
    'punta del este': [-34.9667, -54.9500],
    'san jose': [9.9281, -84.0907],
    'heredia': [9.9988, -84.1170],
    'quito': [-0.1807, -78.4678],
    'guayaquil': [-2.1710, -79.9224],
    'caracas': [10.4806, -66.9036],
    'casablanca': [33.5731, -7.5898],
    'rabat': [34.0209, -6.8416],
    'dubai': [25.2048, 55.2708],
    'abu dhabi': [24.4539, 54.3773],
    'cairo': [30.0444, 31.2357],
    'alexandria': [31.2001, 29.9187],
    'beirut': [33.8938, 35.5018],
    'byblos': [34.1230, 35.6519],
    'lahore': [31.5204, 74.3587],
    'karachi': [24.8607, 67.0011],
    'islamabad': [33.6844, 73.0479],
    'amman': [31.9454, 35.9284],
    'aqaba': [29.5321, 35.0063],
    'tel aviv': [32.0853, 34.7818],
    'haifa': [32.7940, 34.9896]
  };

  function normalizeText(str) {
    return (str || '')
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim();
  }

  function deterministicJitter(id) {
    const n = Number(id) || 1;
    const angle = ((n * 137.508) % 360) * (Math.PI / 180);
    const radius = 0.008 + ((n % 7) * 0.0035);
    return [Math.sin(angle) * radius, Math.cos(angle) * radius];
  }

  function loadGeoCache() {
    try {
      return JSON.parse(localStorage.getItem(GEO_CACHE_KEY) || '{}');
    } catch (e) {
      return {};
    }
  }

  function saveGeoCache(cache) {
    try {
      localStorage.setItem(GEO_CACHE_KEY, JSON.stringify(cache));
    } catch (e) {
      // ignorar si localStorage no está disponible
    }
  }

  function lookupKnownCity(address, contactId) {
    const norm = normalizeText(address);
    for (const [city, coords] of Object.entries(CITY_COORDS)) {
      if (norm.includes(city)) {
        const [dLat, dLng] = deterministicJitter(contactId);
        return [coords[1] + dLng, coords[0] + dLat]; // [lng, lat] para MapLibre
      }
    }
    return null;
  }

  async function geocodeNominatim(address, cache) {
    const key = normalizeText(address);
    if (cache[key]) return cache[key];
    try {
      const url = `https://nominatim.openstreetmap.org/search?format=json&limit=1&q=${encodeURIComponent(address)}`;
      const res = await fetch(url, { headers: { 'Accept-Language': 'es' } });
      if (!res.ok) return null;
      const data = await res.json();
      if (Array.isArray(data) && data.length > 0) {
        const lngLat = [parseFloat(data[0].lon), parseFloat(data[0].lat)];
        cache[key] = lngLat;
        saveGeoCache(cache);
        return lngLat;
      }
    } catch (e) {
      return null;
    }
    return null;
  }

  function readContactsFromDom() {
    const nodes = document.querySelectorAll('#mapContactsData .map-contact-source');
    const items = [];
    nodes.forEach((node) => {
      const methods = Array.from(node.querySelectorAll('.map-method-source')).map((m) => ({
        type: (m.getAttribute('data-type') || '').toLowerCase(),
        value: (m.getAttribute('data-value') || '').trim()
      }));

      const addressMethod = methods.find((m) => m.type.includes('dirección') || m.type.includes('direccion'));
      if (!addressMethod || !addressMethod.value) return;

      const phoneMethod = methods.find((m) => m.type.includes('teléfono') || m.type.includes('telefono') || m.type.includes('móvil') || m.type.includes('fijo'));
      const waMethod = methods.find((m) => m.type.includes('whatsapp'));
      const emailMethod = methods.find((m) => m.type.includes('correo') || m.type.includes('email'));

      items.push({
        id: node.getAttribute('data-id'),
        slug: node.getAttribute('data-slug'),
        name: node.getAttribute('data-name') || '',
        nick: node.getAttribute('data-nick') || '',
        initials: node.getAttribute('data-initials') || 'C',
        address: addressMethod.value,
        phone: phoneMethod ? phoneMethod.value : '',
        whatsapp: waMethod ? waMethod.value : '',
        email: emailMethod ? emailMethod.value : ''
      });
    });
    return items;
  }

  function loadCustomPhotos() {
    try {
      return JSON.parse(localStorage.getItem('agenda_web_5cm52_fotos_v1') || '{}');
    } catch (e) {
      return {};
    }
  }

  function getContactPhotoUrl(contact, customPhotos) {
    if (customPhotos[contact.id]) return customPhotos[contact.id];
    if (typeof CircleAvatars !== 'undefined') {
      return CircleAvatars.resolveAvatarUrl(contact.id, contact.name);
    }
    return null;
  }

  function buildPinElement(contact, photoUrl) {
    const wrapper = document.createElement('button');
    wrapper.type = 'button';
    wrapper.className = 'circle-map-pin';
    wrapper.setAttribute('aria-label', `${contact.name} (${contact.address})`);

    const avatar = document.createElement('span');
    avatar.className = `circle-map-pin-avatar pin-tone-${Number(contact.id) % 6}`;
    if (photoUrl) {
      const img = document.createElement('img');
      img.src = photoUrl;
      img.alt = contact.name;
      img.loading = 'lazy';
      img.referrerPolicy = 'no-referrer';
      img.addEventListener('error', () => {
        avatar.textContent = contact.initials;
      });
      avatar.appendChild(img);
    } else {
      avatar.textContent = contact.initials;
    }

    const label = document.createElement('span');
    label.className = 'circle-map-pin-label';
    label.textContent = contact.nick || contact.name;

    wrapper.appendChild(avatar);
    wrapper.appendChild(label);
    return wrapper;
  }

  function buildClusterElement(clusterItems, customPhotos) {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'circle-map-cluster';
    btn.setAttribute('aria-label', `${clusterItems.length} contactos en esta zona`);

    // Mostrar hasta 2 mini avatares + contador claro
    const first = clusterItems[0].contact;
    const photoUrl = getContactPhotoUrl(first, customPhotos);

    const bubble = document.createElement('span');
    bubble.className = 'circle-cluster-bubble';

    if (photoUrl) {
      const img = document.createElement('img');
      img.src = photoUrl;
      img.alt = '';
      img.className = 'circle-cluster-bg';
      img.referrerPolicy = 'no-referrer';
      img.addEventListener('error', () => img.remove());
      bubble.appendChild(img);
    }

    const count = document.createElement('span');
    count.className = 'circle-cluster-count';
    count.textContent = String(clusterItems.length);
    bubble.appendChild(count);

    const tag = document.createElement('span');
    tag.className = 'circle-cluster-tag';
    tag.textContent = `${clusterItems.length} aquí`;

    btn.appendChild(bubble);
    btn.appendChild(tag);
    return btn;
  }

  function initCircleMap() {
    const container = document.getElementById('circleMapCanvas');
    if (!container || typeof maplibregl === 'undefined') return;

    const contacts = readContactsFromDom();
    const emptyState = document.getElementById('mapEmptyState');
    const counterBadge = document.getElementById('mapCounterBadge');
    const searchInput = document.getElementById('mapSearchInput');
    const sheet = document.getElementById('mapContactSheet');
    const btnCloseSheet = document.getElementById('btnCloseMapSheet');
    const btnFitAll = document.getElementById('btnMapFitAll');
    const styleButtons = Array.from(document.querySelectorAll('[data-map-style]'));

    if (counterBadge) counterBadge.textContent = String(contacts.length);
    if (contacts.length === 0) {
      if (emptyState) emptyState.classList.remove('d-none');
    }

    const map = new maplibregl.Map({
      container: 'circleMapCanvas',
      style: MAP_STYLES.positron,
      center: [-99.1332, 19.4326],
      zoom: 2.2,
      attributionControl: true
    });

    map.addControl(new maplibregl.NavigationControl({ showCompass: false }), 'top-right');

    const customPhotos = loadCustomPhotos();
    const geoCache = loadGeoCache();
    const entries = []; // { contact, lngLat, visible }
    let activeMarkers = [];
    let selectedContactId = null;
    let selectedEl = null;

    function openSheet(contact, photoUrl) {
      if (!sheet) return;
      const sheetAvatar = document.getElementById('sheetAvatar');
      const sheetName = document.getElementById('sheetName');
      const sheetNick = document.getElementById('sheetNick');
      const sheetAddress = document.getElementById('sheetAddress');
      const sheetQuickLinks = document.getElementById('sheetQuickLinks');
      const sheetDetailLink = document.getElementById('sheetDetailLink');

      if (sheetAvatar) {
        sheetAvatar.className = `contact-avatar map-sheet-avatar avatar-tone-${Number(contact.id) % 6}`;
        sheetAvatar.textContent = '';
        if (photoUrl) {
          const img = document.createElement('img');
          img.src = photoUrl;
          img.alt = contact.name;
          img.referrerPolicy = 'no-referrer';
          img.addEventListener('error', () => {
            sheetAvatar.textContent = contact.initials;
          });
          sheetAvatar.appendChild(img);
        } else {
          sheetAvatar.textContent = contact.initials;
        }
      }
      if (sheetName) sheetName.textContent = contact.name;
      if (sheetNick) sheetNick.textContent = contact.nick;
      if (sheetAddress) sheetAddress.textContent = contact.address;
      if (sheetDetailLink) sheetDetailLink.href = `/contacts/${contact.slug}`;

      if (sheetQuickLinks) {
        const iconPhone = '<svg class="pill-brand-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.12.96.36 1.9.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.91.34 1.85.58 2.81.7A2 2 0 0 1 22 16.92Z"/></svg>';
        const iconWa = '<svg class="pill-brand-icon" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M12.04 2C6.58 2 2.13 6.45 2.13 11.91c0 1.75.46 3.45 1.32 4.95L2.05 22l5.25-1.38a9.86 9.86 0 0 0 4.74 1.2h.01c5.46 0 9.91-4.45 9.91-9.91 0-2.65-1.03-5.14-2.9-7.01A9.82 9.82 0 0 0 12.04 2Zm5.76 14.07c-.24.68-1.41 1.3-1.95 1.38-.5.08-1.13.11-1.82-.11-.42-.13-.96-.31-1.65-.61-2.9-1.25-4.79-4.18-4.93-4.37-.14-.2-1.18-1.57-1.18-2.99 0-1.42.74-2.12 1.01-2.41.26-.29.58-.36.77-.36.19 0 .39 0 .56.01.18.01.42-.07.66.5.24.58.83 2.02.9 2.16.07.14.12.31.02.5-.1.2-.14.31-.29.48-.14.17-.3.38-.43.51-.14.14-.29.3-.13.59.17.29.74 1.22 1.59 1.98 1.09.97 2.01 1.28 2.3 1.42.29.14.46.12.63-.07.17-.2.72-.84.91-1.13.19-.29.39-.24.65-.14.26.1 1.68.79 1.97.94.29.14.48.22.55.34.07.12.07.7-.17 1.38Z"/></svg>';
        const iconMail = '<svg class="pill-brand-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="2" y="4" width="20" height="16" rx="2"/><path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7"/></svg>';
        const links = [];
        if (contact.phone) {
          const dial = contact.phone.replace(/[^\d+]/g, '');
          links.push(`<a class="method-action-pill pill-call" href="tel:${dial}">${iconPhone}<span>Llamar</span></a>`);
        }
        if (contact.whatsapp) {
          const digits = contact.whatsapp.replace(/\D+/g, '');
          links.push(`<a class="method-action-pill pill-wa" href="https://wa.me/${digits}" target="_blank" rel="noopener noreferrer">${iconWa}<span>WhatsApp</span></a>`);
        }
        if (contact.email) {
          links.push(`<a class="method-action-pill pill-mail" href="mailto:${encodeURIComponent(contact.email)}">${iconMail}<span>Correo</span></a>`);
        }
        sheetQuickLinks.innerHTML = links.join('');
      }

      sheet.classList.add('is-open');
    }

    function closeSheet() {
      if (sheet) sheet.classList.remove('is-open');
      selectedContactId = null;
      if (selectedEl) {
        selectedEl.classList.remove('is-selected');
        selectedEl = null;
      }
    }

    if (btnCloseSheet) btnCloseSheet.addEventListener('click', closeSheet);
    map.on('click', (e) => {
      if (e.originalEvent && e.originalEvent.target.closest('.circle-map-pin, .circle-map-cluster')) return;
      closeSheet();
    });

    function clearRenderedMarkers() {
      activeMarkers.forEach((m) => m.remove());
      activeMarkers = [];
      selectedEl = null;
    }

    function renderClusteredMarkers() {
      clearRenderedMarkers();
      const visible = entries.filter((item) => item.visible);
      if (visible.length === 0) return;

      const zoom = map.getZoom();
      const clusterRadiusPx = zoom >= 12.5 ? 0 : (zoom >= 9 ? 36 : 52);

      // Proyectar a píxeles de pantalla y agrupar contactos demasiado cercanos
      const projected = visible.map((item) => ({
        item,
        pt: map.project(item.lngLat),
        used: false
      }));

      const clusters = [];
      for (let i = 0; i < projected.length; i++) {
        if (projected[i].used) continue;
        projected[i].used = true;
        const group = [projected[i].item];
        let sumLng = projected[i].item.lngLat[0];
        let sumLat = projected[i].item.lngLat[1];

        if (clusterRadiusPx > 0) {
          for (let j = i + 1; j < projected.length; j++) {
            if (projected[j].used) continue;
            const dx = projected[i].pt.x - projected[j].pt.x;
            const dy = projected[i].pt.y - projected[j].pt.y;
            if (Math.hypot(dx, dy) <= clusterRadiusPx) {
              projected[j].used = true;
              group.push(projected[j].item);
              sumLng += projected[j].item.lngLat[0];
              sumLat += projected[j].item.lngLat[1];
            }
          }
        }
        clusters.push({
          items: group,
          center: [sumLng / group.length, sumLat / group.length]
        });
      }

      clusters.forEach((cluster) => {
        if (cluster.items.length === 1) {
          const entry = cluster.items[0];
          const photoUrl = getContactPhotoUrl(entry.contact, customPhotos);
          const el = buildPinElement(entry.contact, photoUrl);
          if (selectedContactId === entry.contact.id) {
            el.classList.add('is-selected');
            selectedEl = el;
          }
          el.addEventListener('click', (ev) => {
            ev.stopPropagation();
            if (selectedEl) selectedEl.classList.remove('is-selected');
            el.classList.add('is-selected');
            selectedEl = el;
            selectedContactId = entry.contact.id;
            map.flyTo({
              center: entry.lngLat,
              zoom: Math.max(map.getZoom(), 11.8),
              speed: 1.35,
              curve: 1.35,
              essential: true
            });
            openSheet(entry.contact, photoUrl);
          });
          const marker = new maplibregl.Marker({ element: el, anchor: 'bottom' })
            .setLngLat(entry.lngLat)
            .addTo(map);
          activeMarkers.push(marker);
        } else {
          const el = buildClusterElement(cluster.items, customPhotos);
          el.addEventListener('click', (ev) => {
            ev.stopPropagation();
            closeSheet();
            const bounds = new maplibregl.LngLatBounds();
            cluster.items.forEach((it) => bounds.extend(it.lngLat));
            map.fitBounds(bounds, {
              padding: { top: 110, bottom: 120, left: 64, right: 64 },
              maxZoom: Math.min(14, Math.max(map.getZoom() + 3, 11)),
              duration: 750
            });
          });
          const marker = new maplibregl.Marker({ element: el, anchor: 'bottom' })
            .setLngLat(cluster.center)
            .addTo(map);
          activeMarkers.push(marker);
        }
      });
    }

    function addMarkerForContact(contact, lngLat) {
      entries.push({ contact, lngLat, visible: true });
    }

    function fitAllVisible() {
      const visible = entries.filter((item) => item.visible);
      if (visible.length === 0) return;
      if (visible.length === 1) {
        map.flyTo({ center: visible[0].lngLat, zoom: 11.5, speed: 1.3 });
        return;
      }
      const bounds = new maplibregl.LngLatBounds();
      visible.forEach((item) => bounds.extend(item.lngLat));
      map.fitBounds(bounds, { padding: { top: 96, bottom: 110, left: 48, right: 48 }, maxZoom: 12, duration: 850 });
    }

    // Ubicar contactos conocidos al instante y geocodificar los nuevos en segundo plano
    const pendingGeocode = [];
    contacts.forEach((contact) => {
      const known = lookupKnownCity(contact.address, contact.id);
      if (known) {
        addMarkerForContact(contact, known);
      } else {
        pendingGeocode.push(contact);
      }
    });

    map.on('load', () => {
      fitAllVisible();
      renderClusteredMarkers();
      // Geocodificar direcciones nuevas no incluidas en el diccionario base
      (async () => {
        let addedAny = false;
        for (const contact of pendingGeocode) {
          const coords = await geocodeNominatim(contact.address, geoCache);
          if (coords) {
            addMarkerForContact(contact, coords);
            addedAny = true;
          }
        }
        if (addedAny) renderClusteredMarkers();
      })();
    });

    map.on('zoomend', renderClusteredMarkers);
    map.on('moveend', renderClusteredMarkers);

    // Cambio de tema visual del mapa en 1 clic (OpenFreeMap)
    styleButtons.forEach((btn) => {
      btn.addEventListener('click', () => {
        const key = btn.getAttribute('data-map-style');
        if (!MAP_STYLES[key]) return;
        styleButtons.forEach((b) => b.classList.toggle('is-active', b === btn));
        map.setStyle(MAP_STYLES[key]);
      });
    });

    if (btnFitAll) {
      btnFitAll.addEventListener('click', () => {
        closeSheet();
        fitAllVisible();
      });
    }

    // Búsqueda en vivo de contactos/ciudades en el mapa
    if (searchInput) {
      searchInput.addEventListener('input', () => {
        const q = normalizeText(searchInput.value);
        let visibleCount = 0;
        let singleMatch = null;

        entries.forEach((item) => {
          const hay = normalizeText(`${item.contact.name} ${item.contact.nick} ${item.contact.address}`);
          const match = !q || hay.includes(q);
          item.visible = match;
          if (match) {
            visibleCount += 1;
            singleMatch = item;
          }
        });

        if (counterBadge) counterBadge.textContent = String(visibleCount);
        renderClusteredMarkers();
        if (q && visibleCount === 1 && singleMatch) {
          map.flyTo({ center: singleMatch.lngLat, zoom: 11.8, speed: 1.35 });
        }
      });
    }
  }

  document.addEventListener('DOMContentLoaded', initCircleMap);
})();
