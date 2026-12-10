/* =============================================================================
 * AlgebraLineal.js
 * Álgebra Lineal aplicada a la Agenda de Contactos:
 *  - Representación vectorial de contactos en R^k (k = tipos de contacto activos)
 *  - Matriz de incidencia M (n x k), transpuesta M^T y co-ocurrencia M^T * M
 *  - Producto punto, norma euclidiana L2 y Similitud Coseno cos(theta)
 *  - Eliminación Gaussiana con pivoteo parcial para resolver sistemas Ax = b
 * ============================================================================= */

class AlgebraLineal {
  static productoPunto(u, v) {
    let suma = 0;
    for (let i = 0; i < u.length; i++) {
      suma += (u[i] || 0) * (v[i] || 0);
    }
    return suma;
  }

  static normaL2(v) {
    return Math.sqrt(AlgebraLineal.productoPunto(v, v));
  }

  static similitudCoseno(u, v) {
    const nu = AlgebraLineal.normaL2(u);
    const nv = AlgebraLineal.normaL2(v);
    if (nu === 0 || nv === 0) {
      return 0;
    }
    return AlgebraLineal.productoPunto(u, v) / (nu * nv);
  }

  static transponer(matriz) {
    if (!matriz || matriz.length === 0) return [];
    const filas = matriz.length;
    const cols = matriz[0].length;
    const res = Array.from({ length: cols }, () => new Array(filas).fill(0));
    for (let i = 0; i < filas; i++) {
      for (let j = 0; j < cols; j++) {
        res[j][i] = matriz[i][j];
      }
    }
    return res;
  }

  static multiplicarMatrices(A, B) {
    if (!A.length || !B.length) return [];
    const filasA = A.length;
    const colsA = A[0].length;
    const colsB = B[0].length;
    const C = Array.from({ length: filasA }, () => new Array(colsB).fill(0));

    for (let i = 0; i < filasA; i++) {
      for (let j = 0; j < colsB; j++) {
        let sum = 0;
        for (let k = 0; k < colsA; k++) {
          sum += A[i][k] * B[k][j];
        }
        C[i][j] = sum;
      }
    }
    return C;
  }

  /**
   * Construye el vector de perfil en R^k para un contacto (conteo por tipo activo).
   */
  static vectorDeContacto(contacto, tiposActivos) {
    return tiposActivos.map((tipo) =>
      (contacto.medios || []).filter((m) => Number(m.fk_id_tipo) === Number(tipo.id_tipo)).length
    );
  }

  /**
   * Construye la matriz de incidencia M (n x k), su versión binaria B,
   * la matriz de co-ocurrencia B^T * B (k x k) y la matriz de similitud coseno (n x n).
   */
  static analizarEspacioVectorial(contactos, tiposActivos) {
    const M = contactos.map((c) => AlgebraLineal.vectorDeContacto(c, tiposActivos));
    const B = M.map((fila) => fila.map((v) => (v > 0 ? 1 : 0)));
    const BT = AlgebraLineal.transponer(B);
    const coocurrencia = B.length > 0 ? AlgebraLineal.multiplicarMatrices(BT, B) : [];

    const normas = M.map((v) => AlgebraLineal.normaL2(v));
    const n = contactos.length;
    const similitud = Array.from({ length: n }, () => new Array(n).fill(0));
    for (let i = 0; i < n; i++) {
      for (let j = 0; j < n; j++) {
        similitud[i][j] = i === j ? 1 : AlgebraLineal.similitudCoseno(M[i], M[j]);
      }
    }

    return {
      M,
      B,
      coocurrencia,
      normas,
      similitud
    };
  }

  /**
   * Encuentra los contactos más similares a uno dado usando Similitud Coseno.
   */
  static encontrarContactosSimilares(contactoObjetivo, todosContactos, tiposActivos, limite = 3) {
    const vObj = AlgebraLineal.vectorDeContacto(contactoObjetivo, tiposActivos);
    const normaObj = AlgebraLineal.normaL2(vObj);

    const resultados = todosContactos
      .filter((c) => Number(c.id_contacto) !== Number(contactoObjetivo.id_contacto))
      .map((c) => {
        const v = AlgebraLineal.vectorDeContacto(c, tiposActivos);
        return {
          contacto: c,
          vector: v,
          norma: AlgebraLineal.normaL2(v),
          coseno: AlgebraLineal.similitudCoseno(vObj, v)
        };
      })
      .filter((item) => item.coseno > 0)
      .sort((a, b) => b.coseno - a.coseno)
      .slice(0, limite);

    return {
      vectorObjetivo: vObj,
      normaObjetivo: normaObj,
      similares: resultados
    };
  }

  /**
   * Resuelve el sistema lineal A * x = b mediante Eliminación Gaussiana
   * con pivoteo parcial (utilizado en ajuste por mínimos cuadrados).
   */
  static eliminacionGaussiana(A, b) {
    const n = A.length;
    if (n === 0) return null;

    const aug = A.map((fila, i) => [...fila.map(Number), Number(b[i])]);

    for (let col = 0; col < n; col++) {
      // Pivoteo parcial: buscar fila con mayor valor absoluto en la columna
      let maxRow = col;
      for (let row = col + 1; row < n; row++) {
        if (Math.abs(aug[row][col]) > Math.abs(aug[maxRow][col])) {
          maxRow = row;
        }
      }

      if (Math.abs(aug[maxRow][col]) < 1e-12) {
        return null; // Matriz singular o mal condicionada
      }

      if (maxRow !== col) {
        const temp = aug[col];
        aug[col] = aug[maxRow];
        aug[maxRow] = temp;
      }

      // Eliminación hacia adelante
      for (let row = col + 1; row < n; row++) {
        const factor = aug[row][col] / aug[col][col];
        for (let k = col; k <= n; k++) {
          aug[row][k] -= factor * aug[col][k];
        }
      }
    }

    // Sustitución hacia atrás
    const x = new Array(n).fill(0);
    for (let i = n - 1; i >= 0; i--) {
      let suma = aug[i][n];
      for (let j = i + 1; j < n; j++) {
        suma -= aug[i][j] * x[j];
      }
      x[i] = suma / aug[i][i];
    }
    return x;
  }
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { AlgebraLineal };
}
