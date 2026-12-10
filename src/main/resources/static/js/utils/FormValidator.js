/* =============================================================================
 * FormValidator.js
 * Basado en los patrones de validación DOM de static/javascript/02-formulario.js
 * y static/javascript/04-formulario.js (.input-error, .error-message, .message-visible,
 * querySelector, querySelectorAll para checkboxes, radios y selects).
 * ============================================================================= */

class FormValidator {
  static marcarError(inputEl, errorEl, mensaje) {
    if (inputEl) {
      inputEl.classList.add('input-error');
      inputEl.setAttribute('aria-invalid', 'true');
    }
    if (errorEl) {
      if (mensaje) {
        errorEl.textContent = mensaje;
      }
      errorEl.classList.add('message-visible');
    }
  }

  static limpiarError(inputEl, errorEl) {
    if (inputEl) {
      inputEl.classList.remove('input-error');
      inputEl.removeAttribute('aria-invalid');
    }
    if (errorEl) {
      errorEl.classList.remove('message-visible');
    }
  }

  static validarTexto(inputEl, errorEl, { requerido = true, min = 1, max = 100, etiqueta = 'Este campo', sinEspacios = false } = {}) {
    const valor = String(inputEl.value || '').trim();

    if (requerido && !valor) {
      FormValidator.marcarError(inputEl, errorEl, `Error: favor de introducir ${etiqueta}.`);
      return false;
    }

    if (valor && valor.length < min) {
      FormValidator.marcarError(
        inputEl,
        errorEl,
        `Error: ${etiqueta} debe contener al menos ${min} caracteres.`
      );
      return false;
    }

    if (valor && valor.length > max) {
      FormValidator.marcarError(
        inputEl,
        errorEl,
        `Error: ${etiqueta} no puede superar los ${max} caracteres.`
      );
      return false;
    }

    if (valor && sinEspacios && /\s/.test(valor)) {
      FormValidator.marcarError(
        inputEl,
        errorEl,
        `Error: ${etiqueta} no debe contener espacios en blanco.`
      );
      return false;
    }

    FormValidator.limpiarError(inputEl, errorEl);
    return true;
  }

  static validarSelect(selectEl, errorEl, mensaje = 'Error: seleccione una opción válida.') {
    const val = String(selectEl.value || '');
    if (!val || val === '-1') {
      FormValidator.marcarError(selectEl, errorEl, mensaje);
      return false;
    }
    FormValidator.limpiarError(selectEl, errorEl);
    return true;
  }

  /**
   * Valida tx_valor según el tipo seleccionado en cag01_tipo_contacto.
   */
  static validarValorMedio(inputEl, errorEl, tipoNombre) {
    const valor = String(inputEl.value || '').trim();
    if (!valor) {
      FormValidator.marcarError(inputEl, errorEl, 'Error: favor de introducir el valor del medio.');
      return false;
    }
    if (valor.length > 255) {
      FormValidator.marcarError(inputEl, errorEl, 'Error: el valor no puede exceder 255 caracteres.');
      return false;
    }

    const tipo = String(tipoNombre || '').toLowerCase();

    if (tipo.includes('correo')) {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
      if (!emailRegex.test(valor)) {
        FormValidator.marcarError(
          inputEl,
          errorEl,
          'Error: introduce un correo electrónico válido (ejemplo: usuario@ipn.mx).'
        );
        return false;
      }
    } else if (tipo.includes('teléfono') || tipo.includes('telefono') || tipo.includes('whatsapp')) {
      const digits = valor.replace(/[\s\-()+]/g, '');
      if (!/^\d{8,15}$/.test(digits)) {
        FormValidator.marcarError(
          inputEl,
          errorEl,
          'Error: introduce un número telefónico válido de 8 a 15 dígitos (ej. 5512345678).'
        );
        return false;
      }
    } else if (tipo.includes('linkedin') || tipo.includes('github')) {
      const urlRegex = /^https?:\/\/[^\s/$.?#].[^\s]*$/i;
      if (!urlRegex.test(valor)) {
        FormValidator.marcarError(
          inputEl,
          errorEl,
          'Error: introduce una URL válida que inicie con http:// o https://'
        );
        return false;
      }
    }

    FormValidator.limpiarError(inputEl, errorEl);
    return true;
  }

  /** Lectura de checkboxes marcados (patrón de static/javascript/04-formulario.js) */
  static obtenerCheckboxesSeleccionados(name) {
    const checkboxes = document.querySelectorAll(`input[name="${name}"]:checked`);
    const seleccionados = [];
    for (const checkbox of checkboxes) {
      seleccionados.push(checkbox.value);
    }
    return seleccionados;
  }

  /** Lectura de radiobutton seleccionado (patrón de static/javascript/04-formulario.js) */
  static obtenerRadioSeleccionado(name, defaultValue = '') {
    const radio = document.querySelector(`input[name="${name}"]:checked`);
    return radio ? radio.value : defaultValue;
  }

  /** Lectura de select (patrón de static/javascript/04-formulario.js) */
  static obtenerSelectValor(selector) {
    const select = document.querySelector(selector);
    return select ? select.value : '';
  }
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { FormValidator };
}
