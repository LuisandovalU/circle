/* =============================================================================
 * PhotoHelper.js
 * Utilidad para fotos de perfil opcionales de contactos y avatares circulares
 * con iniciales (estilo Google Contacts). Redimensiona y recorta en cuadrado
 * (160x160 JPEG) para mantener localStorage ligero sin alterar create.sql.
 * ============================================================================= */

class PhotoHelper {
  static getToneClass(idContacto) {
    const idx = Math.abs(Number(idContacto) || 0) % 6;
    return `avatar-tone-${idx}`;
  }

  static renderAvatarHtml({ idContacto = 0, iniciales = '?', fotoUrl = null, sizeClass = '', alt = 'Foto de contacto' }) {
    const toneClass = PhotoHelper.getToneClass(idContacto);
    if (fotoUrl) {
      return `
        <span class="contact-avatar ${sizeClass} ${toneClass}">
          <img src="${UiHelper.escapeHtml(fotoUrl)}" alt="${UiHelper.escapeHtml(alt)}" />
        </span>
      `;
    }
    return `
      <span class="contact-avatar ${sizeClass} ${toneClass}" aria-hidden="true">
        ${UiHelper.escapeHtml(iniciales || '?')}
      </span>
    `;
  }

  /**
   * Lee un archivo de imagen seleccionado por el usuario y lo recorta/escala
   * a un cuadrado de 160x160 px en DataURL JPEG.
   */
  static procesarArchivoImagen(file, maxSide = 160) {
    return new Promise((resolve, reject) => {
      if (!file || !file.type || !file.type.startsWith('image/')) {
        reject(new Error('Selecciona un archivo de imagen válido (JPG, PNG o WebP).'));
        return;
      }
      if (file.size > 5 * 1024 * 1024) {
        reject(new Error('La imagen supera los 5 MB. Elige un archivo más ligero.'));
        return;
      }

      const reader = new FileReader();
      reader.onerror = () => reject(new Error('No se pudo leer la imagen seleccionada.'));
      reader.onload = () => {
        const img = new Image();
        img.onerror = () => reject(new Error('El archivo no es una imagen válida.'));
        img.onload = () => {
          const canvas = document.createElement('canvas');
          canvas.width = maxSide;
          canvas.height = maxSide;
          const ctx = canvas.getContext('2d');

          // Recorte centrado cuadrado (cover)
          const minDim = Math.min(img.width, img.height);
          const sx = (img.width - minDim) / 2;
          const sy = (img.height - minDim) / 2;
          ctx.drawImage(img, sx, sy, minDim, minDim, 0, 0, maxSide, maxSide);

          try {
            const dataUrl = canvas.toDataURL('image/jpeg', 0.82);
            resolve(dataUrl);
          } catch (error) {
            reject(new Error('No se pudo procesar la imagen.'));
          }
        };
        img.src = reader.result;
      };
      reader.readAsDataURL(file);
    });
  }
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { PhotoHelper };
}
