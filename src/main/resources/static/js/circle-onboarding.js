/* =============================================================================
 * circle-onboarding.js
 * Tutorial corto de primera visita para Circle (estilo minimalista y cálido):
 *  - Se muestra automáticamente la primera vez que el usuario entra a /contacts
 *  - 4 pasos breves: qué es Circle, búsqueda + brújula A-Z, Mapa interactivo y
 *    acciones rápidas (llamar, WhatsApp, correo y gestión)
 *  - Se puede volver a abrir en cualquier momento desde el botón "?" en el banner
 * ============================================================================= */

(() => {
  const STORAGE_KEY = 'circle_onboarding_seen_v1';

  const STEPS = [
    {
      badge: 'Bienvenido',
      title: 'Esto es Circle',
      body: 'Tu agenda personal multiusuario. Cada persona tiene su propio espacio privado para guardar contactos, apodos y todos sus medios en orden.',
      accent: '#22c55e',
      art: `
        <svg class="onb-art" viewBox="0 0 220 140" fill="none" aria-hidden="true">
          <circle cx="110" cy="70" r="52" fill="#f1f5f9"/>
          <circle class="onb-float-slow" cx="54" cy="46" r="14" fill="#dcfce7" stroke="#22c55e" stroke-width="2"/>
          <circle class="onb-float-mid" cx="168" cy="48" r="12" fill="#dbeafe" stroke="#3b82f6" stroke-width="2"/>
          <circle class="onb-float-fast" cx="162" cy="102" r="11" fill="#ffedd5" stroke="#f97316" stroke-width="2"/>
          <circle class="onb-float-mid" cx="58" cy="100" r="10" fill="#ede9fe" stroke="#8b5cf6" stroke-width="2"/>
          <line x1="68" y1="52" x2="90" y2="62" stroke="#cbd5e1" stroke-width="2" stroke-dasharray="3 3"/>
          <line x1="156" y1="53" x2="132" y2="63" stroke="#cbd5e1" stroke-width="2" stroke-dasharray="3 3"/>
          <line x1="152" y1="96" x2="130" y2="82" stroke="#cbd5e1" stroke-width="2" stroke-dasharray="3 3"/>
          <line x1="68" y1="95" x2="90" y2="82" stroke="#cbd5e1" stroke-width="2" stroke-dasharray="3 3"/>
          <circle cx="110" cy="70" r="26" fill="#17171c"/>
          <image href="/img/logo.png" x="94" y="54" width="32" height="32"/>
        </svg>
      `
    },
    {
      badge: 'Rápido y fluido',
      title: 'Encuentra a cualquiera',
      body: 'Escribe aunque tengas un error de dedo, filtra por tipo de medio o desliza por la barra A–Z a la derecha para saltar directo a cualquier letra.',
      accent: '#3b82f6',
      art: `
        <svg class="onb-art" viewBox="0 0 220 140" fill="none" aria-hidden="true">
          <rect x="26" y="24" width="142" height="28" rx="14" fill="#eef2ff" stroke="#6366f1" stroke-width="2"/>
          <circle cx="44" cy="38" r="6" stroke="#4f46e5" stroke-width="2"/>
          <path d="M49 43l4 4" stroke="#4f46e5" stroke-width="2" stroke-linecap="round"/>
          <rect x="60" y="34" width="76" height="8" rx="4" fill="#c7d2fe"/>
          <rect x="26" y="64" width="142" height="24" rx="10" fill="#ffffff" stroke="#e2e8f0" stroke-width="1.8"/>
          <circle cx="42" cy="76" r="7" fill="#17171c"/>
          <rect x="56" y="72" width="68" height="7" rx="3.5" fill="#334155"/>
          <rect x="26" y="96" width="142" height="24" rx="10" fill="#ffffff" stroke="#e2e8f0" stroke-width="1.8"/>
          <circle cx="42" cy="108" r="7" fill="#94a3b8"/>
          <rect x="56" y="104" width="54" height="7" rx="3.5" fill="#94a3b8"/>
          <rect x="180" y="22" width="18" height="98" rx="9" fill="#f8fafc" stroke="#e2e8f0" stroke-width="1.5"/>
          <text x="189" y="40" text-anchor="middle" font-size="8" font-weight="700" fill="#64748b">A</text>
          <circle class="onb-pulse" cx="189" cy="64" r="7" fill="#17171c"/>
          <text x="189" y="67" text-anchor="middle" font-size="8" font-weight="700" fill="#ffffff">M</text>
          <text x="189" y="90" text-anchor="middle" font-size="8" font-weight="700" fill="#64748b">S</text>
          <text x="189" y="110" text-anchor="middle" font-size="8" font-weight="700" fill="#64748b">Z</text>
        </svg>
      `
    },
    {
      badge: 'Mapa interactivo',
      title: 'Explora tu red en el mapa',
      body: 'Abre la pestaña Mapa para ver dónde viven tus contactos con su foto como pin. Cambia entre 4 estilos (Claro, Natural, Noche y Fiord) y toca un pin para volar hacia él.',
      accent: '#f97316',
      art: `
        <svg class="onb-art" viewBox="0 0 220 140" fill="none" aria-hidden="true">
          <rect x="22" y="18" width="176" height="104" rx="18" fill="#f8fafc" stroke="#e2e8f0" stroke-width="2"/>
          <path d="M22 68 C62 56, 98 92, 140 72 C164 60, 182 64, 198 54" stroke="#cbd5e1" stroke-width="4" stroke-linecap="round"/>
          <path d="M68 18 C72 52, 86 86, 78 122" stroke="#e2e8f0" stroke-width="4" stroke-linecap="round"/>
          <path d="M138 18 C132 54, 148 82, 152 122" stroke="#e2e8f0" stroke-width="4" stroke-linecap="round"/>
          <g class="onb-float-slow">
            <circle cx="72" cy="56" r="14" fill="#17171c" stroke="#ffffff" stroke-width="3"/>
            <text x="72" y="60" text-anchor="middle" font-size="9" font-weight="700" fill="#ffffff">AT</text>
          </g>
          <g class="onb-float-mid">
            <circle cx="144" cy="48" r="14" fill="#f97316" stroke="#ffffff" stroke-width="3"/>
            <text x="144" y="52" text-anchor="middle" font-size="9" font-weight="700" fill="#ffffff">MG</text>
          </g>
          <g class="onb-float-fast">
            <circle cx="114" cy="92" r="14" fill="#22c55e" stroke="#ffffff" stroke-width="3"/>
            <text x="114" y="96" text-anchor="middle" font-size="9" font-weight="700" fill="#ffffff">QL</text>
          </g>
        </svg>
      `
    },
    {
      badge: 'Listo para usar',
      title: 'Conecta en un toque',
      body: 'Dentro de cada perfil puedes llamar, abrir WhatsApp, enviar correo o abrir su ubicación en el mapa. Usa la barra flotante abajo para moverte entre Contactos, Mapa y Nuevo.',
      accent: '#17171c',
      art: `
        <svg class="onb-art" viewBox="0 0 220 140" fill="none" aria-hidden="true">
          <rect x="34" y="20" width="152" height="100" rx="18" fill="#ffffff" stroke="#e2e8f0" stroke-width="2"/>
          <circle cx="70" cy="54" r="18" fill="#17171c"/>
          <text x="70" y="59" text-anchor="middle" font-size="11" font-weight="700" fill="#ffffff">CR</text>
          <rect x="98" y="42" width="66" height="9" rx="4.5" fill="#0f172a"/>
          <rect x="98" y="57" width="42" height="7" rx="3.5" fill="#94a3b8"/>
          <rect class="onb-float-slow" x="48" y="84" width="38" height="22" rx="11" fill="#dbeafe"/>
          <rect class="onb-float-mid" x="92" y="84" width="44" height="22" rx="11" fill="#dcfce7"/>
          <rect class="onb-float-fast" x="142" y="84" width="32" height="22" rx="11" fill="#ede9fe"/>
          <circle cx="67" cy="95" r="4" fill="#0a84ff"/>
          <circle cx="114" cy="95" r="4" fill="#25d366"/>
          <circle cx="158" cy="95" r="4" fill="#4f46e5"/>
        </svg>
      `
    }
  ];

  function createModal() {
    const backdrop = document.createElement('div');
    backdrop.id = 'circleOnboardingModal';
    backdrop.className = 'onb-backdrop';
    backdrop.setAttribute('role', 'dialog');
    backdrop.setAttribute('aria-modal', 'true');
    backdrop.setAttribute('aria-labelledby', 'onbTitle');

    backdrop.innerHTML = `
      <div class="onb-card">
        <div class="onb-top">
          <div class="onb-progress-track" aria-hidden="true">
            <div class="onb-progress-fill" id="onbProgressFill"></div>
          </div>
          <button type="button" class="onb-skip-btn" id="onbSkipBtn">Saltar</button>
        </div>

        <div class="onb-body" id="onbBody">
          <div class="onb-art-stage" id="onbArtStage"></div>
          <span class="onb-badge" id="onbBadge"></span>
          <h2 class="onb-title" id="onbTitle"></h2>
          <p class="onb-text" id="onbText"></p>
        </div>

        <div class="onb-dots" id="onbDots" aria-hidden="true"></div>

        <div class="onb-footer">
          <button type="button" class="onb-btn-back" id="onbBackBtn">Atrás</button>
          <button type="button" class="onb-btn-next" id="onbNextBtn">Continuar</button>
        </div>
      </div>
    `;

    document.body.appendChild(backdrop);
    return backdrop;
  }

  function initCircleOnboarding() {
    const reopenBtn = document.getElementById('btnOpenOnboarding');
    let modal = null;
    let currentStep = 0;

    function markSeen() {
      try {
        localStorage.setItem(STORAGE_KEY, '1');
      } catch (e) {
        // ignorar si localStorage no está disponible
      }
    }

    function hasSeen() {
      try {
        return localStorage.getItem(STORAGE_KEY) === '1';
      } catch (e) {
        return true;
      }
    }

    function renderStep() {
      if (!modal) return;
      const step = STEPS[currentStep];
      const pct = ((currentStep + 1) / STEPS.length) * 100;

      const fill = modal.querySelector('#onbProgressFill');
      const artStage = modal.querySelector('#onbArtStage');
      const badge = modal.querySelector('#onbBadge');
      const title = modal.querySelector('#onbTitle');
      const text = modal.querySelector('#onbText');
      const dots = modal.querySelector('#onbDots');
      const backBtn = modal.querySelector('#onbBackBtn');
      const nextBtn = modal.querySelector('#onbNextBtn');
      const body = modal.querySelector('#onbBody');

      if (fill) {
        fill.style.width = `${pct}%`;
        fill.style.backgroundColor = step.accent;
      }
      if (artStage) artStage.innerHTML = step.art;
      if (badge) {
        badge.textContent = step.badge;
        badge.style.color = step.accent;
      }
      if (title) title.textContent = step.title;
      if (text) text.textContent = step.body;

      if (dots) {
        dots.innerHTML = STEPS.map((_, idx) =>
          `<span class="onb-dot${idx === currentStep ? ' is-active' : ''}"></span>`
        ).join('');
      }

      if (backBtn) {
        backBtn.classList.toggle('is-hidden', currentStep === 0);
      }

      if (nextBtn) {
        nextBtn.textContent = currentStep === STEPS.length - 1 ? '¡Empezar!' : 'Continuar';
      }

      if (body) {
        body.classList.remove('onb-step-anim');
        void body.offsetWidth;
        body.classList.add('onb-step-anim');
      }
    }

    function closeModal() {
      if (!modal) return;
      markSeen();
      modal.classList.remove('is-open');
      document.body.classList.remove('onb-lock-scroll');
    }

    function openModal(startIndex) {
      if (!modal) {
        modal = createModal();
        modal.querySelector('#onbSkipBtn').addEventListener('click', closeModal);
        modal.querySelector('#onbBackBtn').addEventListener('click', () => {
          if (currentStep > 0) {
            currentStep -= 1;
            renderStep();
          }
        });
        modal.querySelector('#onbNextBtn').addEventListener('click', () => {
          if (currentStep < STEPS.length - 1) {
            currentStep += 1;
            renderStep();
          } else {
            closeModal();
          }
        });
        modal.addEventListener('click', (e) => {
          if (e.target === modal) closeModal();
        });
        window.addEventListener('keydown', (e) => {
          if (!modal || !modal.classList.contains('is-open')) return;
          if (e.key === 'Escape') closeModal();
          if (e.key === 'ArrowRight' || e.key === 'Enter') {
            if (currentStep < STEPS.length - 1) {
              currentStep += 1;
              renderStep();
            } else {
              closeModal();
            }
          }
          if (e.key === 'ArrowLeft' && currentStep > 0) {
            currentStep -= 1;
            renderStep();
          }
        });
      }

      currentStep = startIndex || 0;
      renderStep();
      document.body.classList.add('onb-lock-scroll');
      requestAnimationFrame(() => modal.classList.add('is-open'));
    }

    if (reopenBtn) {
      reopenBtn.addEventListener('click', () => openModal(0));
    }

    // Mostrar automáticamente solo la primera vez
    if (!hasSeen()) {
      setTimeout(() => openModal(0), 420);
    }
  }

  document.addEventListener('DOMContentLoaded', initCircleOnboarding);
})();
