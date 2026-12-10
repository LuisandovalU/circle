/* =============================================================================
 * Icons.js
 * Set de íconos SVG animados en estilo "Doodle Black" (trazo orgánico hecho a
 * mano, esquinas redondeadas y micro-animaciones por pieza en css/icons.css),
 * armonizado con el logo de My Circle. HTML/CSS/JS sin frameworks de UI extra.
 * ============================================================================= */

class Icons {
  static _svg(extraClass, inner, sizeClass = '') {
    return `<svg class="doodle-icon ${sizeClass} ${extraClass}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.25" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${inner}</svg>`;
  }

  static users(sizeClass = '') {
    return Icons._svg(
      'icon-users',
      '<path d="M9.5 11.2c2.1.1 3.7-1.6 3.6-3.7-.1-2-1.7-3.4-3.7-3.3-2 .1-3.5 1.7-3.4 3.7.1 1.9 1.6 3.3 3.5 3.3Z"/><path d="M3.2 20.2c.3-3.5 2.9-5.7 6.3-5.6 3.3.1 5.7 2.2 6 5.6"/><path class="doodle-secondary" d="M15.8 5.2c1.6-.2 3.1 1 3.2 2.7.1 1.5-1 2.8-2.6 2.9"/><path class="doodle-secondary" d="M17.2 14.3c2.1.4 3.5 2 3.8 4.9"/>',
      sizeClass
    );
  }

  static userPlus(sizeClass = '') {
    return Icons._svg(
      'icon-user',
      '<path d="M9.6 11.3c2.2 0 3.7-1.6 3.6-3.7-.1-2-1.7-3.5-3.7-3.4-2 .1-3.5 1.7-3.4 3.7.1 1.9 1.6 3.4 3.5 3.4Z"/><path d="M3.3 20.2c.4-3.5 2.9-5.6 6.3-5.5 3.2.1 5.6 2.1 6 5.5"/><g class="doodle-plus-mini"><path d="M19.2 7.2c-.1 2-.1 4.1 0 6.1"/><path d="M16.2 10.2c2-.1 4-.1 6 0"/></g>',
      sizeClass
    );
  }

  static user(sizeClass = '') {
    return Icons._svg(
      'icon-user',
      '<path d="M12.1 11.5c2.4-.1 4.1-1.9 3.9-4.1-.2-2.2-2-3.7-4.2-3.6-2.2.1-3.8 1.9-3.7 4 .1 2.1 1.8 3.8 4 3.7Z"/><path d="M4.6 20.4c.5-3.9 3.5-6 7.5-5.9 3.9.1 6.7 2.3 7.3 5.9"/>',
      sizeClass
    );
  }

  static eye(sizeClass = '') {
    return Icons._svg(
      'icon-eye',
      '<path d="M2.4 12.2c2.1-3.7 5.5-5.8 9.7-5.7 4.1.1 7.4 2.1 9.5 5.6-2.1 3.6-5.5 5.7-9.6 5.6-4.1-.1-7.4-2-9.6-5.5Z"/><path class="eye-pupil" d="M12.1 14.8c1.5 0 2.7-1.2 2.6-2.8-.1-1.5-1.3-2.6-2.8-2.5-1.5.1-2.6 1.3-2.5 2.8.1 1.4 1.2 2.5 2.7 2.5Z"/>',
      sizeClass
    );
  }

  static pencil(sizeClass = '') {
    return Icons._svg(
      'icon-pencil',
      '<g class="pencil-body"><path d="M15.8 4.4c1.1-1.1 2.7-1.1 3.7 0 1 1 1 2.6-.1 3.7L9.1 18.4c-.5.5-1.1.8-1.8.9l-3.4.7.8-3.4c.1-.7.5-1.3 1-1.8L15.8 4.4Z"/><path d="M13.7 6.6c1.2 1.1 2.4 2.3 3.5 3.5"/></g><path class="pencil-scribble" d="M12.5 20.5c1.5-.8 2.9.6 4.4-.2 1.1-.6 2.1.3 3.1-.1"/>',
      sizeClass
    );
  }

  static trash(sizeClass = '') {
    return Icons._svg(
      'icon-trash',
      '<g class="trash-lid"><path d="M3.6 6.8c5.5-.5 11.2-.5 16.8 0"/><path d="M8.8 6.4c.1-1.6.9-2.6 2.4-2.7h1.6c1.5.1 2.3 1.1 2.4 2.7"/></g><path d="M5.6 7.2c.4 4.3.9 8.7 1.3 12.1.2 1.2 1 1.9 2.2 1.9h5.8c1.2 0 2-.7 2.2-1.9.4-3.4.9-7.8 1.3-12.1"/><path d="M10.1 11.2c.1 2 .2 4.1.2 6"/><path d="M13.9 11.2c-.1 2-.2 4.1-.2 6"/>',
      sizeClass
    );
  }

  static plus(sizeClass = '') {
    return Icons._svg(
      'icon-plus',
      '<path d="M12.1 4.6c-.2 4.9-.1 9.9 0 14.8"/><path d="M4.6 12.1c4.9-.2 9.9-.1 14.8 0"/>',
      sizeClass
    );
  }

  static arrowLeft(sizeClass = '') {
    return Icons._svg(
      'icon-arrow-left',
      '<g class="arrow-part"><path d="M10.8 5.8C8.6 7.9 6.5 10 4.5 12.1c2.1 2.1 4.2 4.1 6.4 6.1"/><path d="M5.2 12.1c4.8-.2 9.6-.2 14.3.1"/></g>',
      sizeClass
    );
  }

  static logOut(sizeClass = '') {
    return Icons._svg(
      'icon-logout',
      '<path d="M9.6 20.5H6.1c-1.4-.1-2.3-1-2.4-2.4-.1-4.1-.1-8.2 0-12.2.1-1.4 1-2.3 2.4-2.4h3.5"/><g class="logout-arrow"><path d="M15.4 7.3c1.8 1.6 3.5 3.2 5.1 4.8-1.6 1.6-3.3 3.2-5.1 4.7"/><path d="M20 12.1c-3.5-.1-7-.1-10.5.1"/></g>',
      sizeClass
    );
  }

  static settings(sizeClass = '') {
    return Icons._svg(
      'icon-settings',
      '<path class="gear-body" d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z"/><circle class="gear-hub" cx="12" cy="12" r="3"/>',
      sizeClass
    );
  }

  static search(sizeClass = '') {
    return Icons._svg(
      'icon-search',
      '<path d="M10.8 17.8c3.9.1 7-3.1 6.9-7-.1-3.9-3.2-6.9-7.1-6.8-3.8.1-6.8 3.2-6.7 7 .1 3.8 3.1 6.7 6.9 6.8Z"/><path d="M16.1 16.2c1.5 1.4 3.1 2.9 4.5 4.4"/>',
      sizeClass
    );
  }

  static x(sizeClass = '') {
    return Icons._svg(
      'icon-x',
      '<path d="M5.6 5.8c4.2 4.1 8.5 8.3 12.7 12.6"/><path d="M18.4 5.7C14.1 9.9 9.9 14.2 5.7 18.4"/>',
      sizeClass
    );
  }

  static check(sizeClass = '') {
    return Icons._svg(
      'icon-check',
      '<path class="check-stroke" d="M4.5 12.8c1.9 1.7 3.7 3.6 5.2 5.4 3.1-4.2 6.4-8.4 10-12.2"/>',
      sizeClass
    );
  }

  static copy(sizeClass = '') {
    return Icons._svg(
      'icon-copy',
      '<path d="M5.2 15.6c-1.1-.1-1.8-.8-1.9-1.9-.1-2.8-.1-5.8 0-8.6.1-1.1.9-1.8 2-1.9 2.7-.1 5.5-.1 8.3 0 1 .1 1.7.8 1.8 1.8"/><path class="copy-front" d="M10.4 8.4c2.8-.1 5.7-.1 8.5 0 1.1.1 1.8.8 1.9 1.9.1 2.8.1 5.7 0 8.5-.1 1.1-.8 1.8-1.9 1.9-2.8.1-5.7.1-8.5 0-1.1-.1-1.8-.8-1.9-1.9-.1-2.8-.1-5.7 0-8.5.1-1.1.8-1.8 1.9-1.9Z"/>',
      sizeClass
    );
  }

  static phone(sizeClass = '') {
    return Icons._svg(
      'icon-phone',
      '<path d="M6.4 3.8c1.2-.2 2.2.4 2.7 1.5l1 2.4c.4.9.1 2-.7 2.6l-1.1.8c1.1 2.1 2.7 3.7 4.8 4.8l.9-1.1c.6-.8 1.7-1.1 2.6-.7l2.3 1c1.1.5 1.7 1.5 1.5 2.7-.3 1.8-1.8 3-3.6 2.8-6.9-.7-12.4-6.2-13.1-13.1-.2-1.8 1-3.4 2.7-3.7Z"/><path class="phone-wave" d="M14.8 4.5c2.2.5 3.9 2.2 4.5 4.4"/><path class="phone-wave" d="M14.4 7.7c1 .3 1.7 1 2 2"/>',
      sizeClass
    );
  }

  static mail(sizeClass = '') {
    return Icons._svg(
      'icon-mail',
      '<path d="M4.2 5.4c5.2-.2 10.4-.2 15.6 0 1.2.1 2 .9 2.1 2.1.2 3 .2 6 0 9-.1 1.2-.9 2-2.1 2.1-5.2.2-10.4.2-15.6 0-1.2-.1-2-.9-2.1-2.1-.2-3-.2-6 0-9 .1-1.2.9-2 2.1-2.1Z"/><path class="mail-flap" d="M3.4 7.2c2.8 2.1 5.6 4.1 8.6 5.9 3-1.8 5.8-3.8 8.6-5.9"/>',
      sizeClass
    );
  }

  static message(sizeClass = '') {
    return Icons._svg(
      'icon-message',
      '<path d="M12.2 3.8c4.8.1 8.5 3.5 8.4 7.9-.1 4.4-3.9 7.8-8.7 7.7-1.3 0-2.6-.3-3.7-.8l-4.4 1.5 1.3-3.9c-1-1.3-1.6-2.9-1.5-4.6.1-4.3 3.9-7.9 8.6-7.8Z"/><circle class="msg-dot msg-dot-1" cx="9" cy="11.6" r="0.9" fill="currentColor"/><circle class="msg-dot msg-dot-2" cx="12.2" cy="11.6" r="0.9" fill="currentColor"/><circle class="msg-dot msg-dot-3" cx="15.4" cy="11.6" r="0.9" fill="currentColor"/>',
      sizeClass
    );
  }

  static mapPin(sizeClass = '') {
    return Icons._svg(
      'icon-pin',
      '<g class="pin-drop"><path d="M12.1 3.3c3.9.1 6.7 3 6.6 6.7-.1 3.8-3.4 7.6-6.6 10.4-3.3-2.9-6.6-6.6-6.7-10.4-.1-3.7 2.8-6.8 6.7-6.7Z"/><path d="M12.1 12.2c1.4 0 2.5-1.1 2.4-2.5-.1-1.3-1.2-2.4-2.5-2.3-1.4.1-2.4 1.2-2.3 2.5.1 1.3 1.1 2.3 2.4 2.3Z"/></g><path class="pin-shadow" d="M8.5 21.4c2.3.3 4.8.3 7.1 0"/>',
      sizeClass
    );
  }

  /** Inspirado en lordicon doodle-black-54-image-mountain para subir foto de perfil */
  static imageMountain(sizeClass = '') {
    return Icons._svg(
      'icon-mountain',
      '<path d="M4.6 4.4c4.9-.2 9.9-.2 14.8 0 1.2.1 2 .9 2.1 2.1.2 3.7.2 7.4 0 11.1-.1 1.2-.9 2-2.1 2.1-4.9.2-9.9.2-14.8 0-1.2-.1-2-.9-2.1-2.1-.2-3.7-.2-7.4 0-11.1.1-1.2.9-2 2.1-2.1Z"/><circle class="mountain-sun" cx="8.6" cy="9.1" r="1.6"/><path class="mountain-peaks" d="M4.3 17.6c1.9-2.5 3.6-4.7 5.2-6.2 1.6 1.5 3 3.2 4.2 4.6 1-1.2 2-2.2 3-3 1.1 1.1 2.2 2.6 3.2 4.6"/>',
      sizeClass
    );
  }

  static forMediaType(tipoNombre, sizeClass = 'doodle-icon-sm') {
    const t = String(tipoNombre || '').toLowerCase();
    if (t.includes('correo')) return Icons.mail(sizeClass);
    if (t.includes('whatsapp')) return Icons.message(sizeClass);
    if (t.includes('teléfono') || t.includes('telefono')) return Icons.phone(sizeClass);
    if (t.includes('dirección') || t.includes('direccion')) return Icons.mapPin(sizeClass);
    return Icons.message(sizeClass);
  }
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { Icons };
}
