/* =============================================================================
 * Algoritmos.js
 * Algoritmos Computacionales aplicados a la UX de la Agenda de Contactos:
 *  - Distancia de edición de Levenshtein (Programación Dinámica, O(n*m))
 *  - Similitud normalizada y detección de posibles duplicados
 *  - Merge Sort estable O(n log n) e Insertion Sort O(n^2) con conteo real
 *    de comparaciones y tiempo de ejecución
 *  - Búsqueda Binaria O(log n) con traza paso a paso
 * ============================================================================= */

class Algoritmos {
  static normalizar(texto) {
    return String(texto || '')
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim();
  }

  /**
   * Distancia de Levenshtein mediante Programación Dinámica O(n * m).
   * Permite tolerancia a errores tipográficos al buscar contactos.
   */
  static distanciaLevenshtein(a, b) {
    const s = Algoritmos.normalizar(a);
    const t = Algoritmos.normalizar(b);
    const n = s.length;
    const m = t.length;

    if (n === 0) return m;
    if (m === 0) return n;

    const dp = Array.from({ length: n + 1 }, () => new Array(m + 1).fill(0));
    for (let i = 0; i <= n; i++) dp[i][0] = i;
    for (let j = 0; j <= m; j++) dp[0][j] = j;

    for (let i = 1; i <= n; i++) {
      for (let j = 1; j <= m; j++) {
        const costo = s[i - 1] === t[j - 1] ? 0 : 1;
        dp[i][j] = Math.min(
          dp[i - 1][j] + 1,        // eliminación
          dp[i][j - 1] + 1,        // inserción
          dp[i - 1][j - 1] + costo // sustitución
        );
      }
    }
    return dp[n][m];
  }

  /**
   * Similitud normalizada en [0, 1] basada en Levenshtein.
   */
  static similitudTexto(a, b) {
    const s = Algoritmos.normalizar(a);
    const t = Algoritmos.normalizar(b);
    const maxLen = Math.max(s.length, t.length);
    if (maxLen === 0) return 1;
    return Math.max(0, 1 - Algoritmos.distanciaLevenshtein(s, t) / maxLen);
  }

  /**
   * Evalúa qué tan bien coincide un contacto contra un término de búsqueda.
   * Primero verifica subcadena exacta (distancia 0); si no hay coincidencia exacta,
   * calcula la mínima distancia de Levenshtein contra cada palabra y el apodo.
   */
  static evaluarCoincidenciaContacto(contacto, termino) {
    const q = Algoritmos.normalizar(termino);
    if (!q) {
      return { coincide: true, exacta: true, distancia: 0, similitud: 1, campo: '' };
    }

    const nombreCompleto = contacto.getNombreCompleto
      ? contacto.getNombreCompleto()
      : [contacto.tx_nombre, contacto.tx_primer_apellido, contacto.tx_segundo_apellido]
          .filter(Boolean)
          .join(' ');

    const campos = [
      { etiqueta: 'nombre', valor: nombreCompleto },
      { etiqueta: 'apodo', valor: contacto.tx_apodo || '' },
      ...(contacto.medios || []).map((m) => ({
        etiqueta: m.tipo ? m.tipo.tx_nombre : 'medio',
        valor: m.tx_valor || ''
      }))
    ];

    for (const c of campos) {
      if (Algoritmos.normalizar(c.valor).includes(q)) {
        return { coincide: true, exacta: true, distancia: 0, similitud: 1, campo: c.etiqueta };
      }
    }

    // Búsqueda difusa con Levenshtein sobre tokens del nombre y apodo
    if (q.length < 3) {
      return { coincide: false, exacta: false, distancia: Infinity, similitud: 0, campo: '' };
    }

    const tokens = [
      ...Algoritmos.normalizar(nombreCompleto).split(/\s+/),
      Algoritmos.normalizar(contacto.tx_apodo || ''),
      Algoritmos.normalizar(nombreCompleto)
    ].filter(Boolean);

    let mejorDistancia = Infinity;
    let mejorSimilitud = 0;

    for (const tok of tokens) {
      const dist = Algoritmos.distanciaLevenshtein(q, tok);
      const sim = Algoritmos.similitudTexto(q, tok);
      if (dist < mejorDistancia || (dist === mejorDistancia && sim > mejorSimilitud)) {
        mejorDistancia = dist;
        mejorSimilitud = sim;
      }
    }

    const umbralDistancia = q.length <= 4 ? 1 : q.length <= 8 ? 2 : 3;
    const coincide = mejorDistancia <= umbralDistancia && mejorSimilitud >= 0.55;

    return {
      coincide,
      exacta: false,
      distancia: mejorDistancia,
      similitud: mejorSimilitud,
      campo: 'aproximada'
    };
  }

  /**
   * Detecta posibles contactos duplicados al registrar o editar uno nuevo.
   */
  static detectarPosiblesDuplicados(contactos, candidato, excluirId = null) {
    const nombreCand = [
      candidato.tx_nombre,
      candidato.tx_primer_apellido,
      candidato.tx_segundo_apellido
    ]
      .filter(Boolean)
      .join(' ');
    const apodoCand = String(candidato.tx_apodo || '').trim();

    if (!nombreCand.trim() && !apodoCand) {
      return [];
    }

    const alertas = [];
    for (const c of contactos) {
      if (excluirId !== null && Number(c.id_contacto) === Number(excluirId)) {
        continue;
      }
      const nombreExistente = c.getNombreCompleto
        ? c.getNombreCompleto()
        : [c.tx_nombre, c.tx_primer_apellido, c.tx_segundo_apellido].filter(Boolean).join(' ');

      const simNombre = nombreCand.trim().length >= 3
        ? Algoritmos.similitudTexto(nombreCand, nombreExistente)
        : 0;
      const simApodo = apodoCand.length >= 2
        ? Algoritmos.similitudTexto(apodoCand, c.tx_apodo || '')
        : 0;

      const maxSim = Math.max(simNombre, simApodo);
      if (simNombre >= 0.72 || simApodo >= 0.85) {
        alertas.push({
          contacto: c,
          similitud: maxSim,
          motivo: simApodo >= simNombre ? 'apodo similar' : 'nombre similar'
        });
      }
    }

    return Algoritmos.mergeSort(alertas, (x, y) => y.similitud - x.similitud).sorted;
  }

  /**
   * Merge Sort estable O(n log n) instrumentado con contador de comparaciones y tiempo.
   */
  static mergeSort(items, compareFn) {
    const inicio = typeof performance !== 'undefined' ? performance.now() : Date.now();
    let comparaciones = 0;

    function sort(arr) {
      if (arr.length <= 1) return arr.slice();
      const mid = Math.floor(arr.length / 2);
      const left = sort(arr.slice(0, mid));
      const right = sort(arr.slice(mid));
      return merge(left, right);
    }

    function merge(left, right) {
      const result = [];
      let i = 0;
      let j = 0;
      while (i < left.length && j < right.length) {
        comparaciones += 1;
        if (compareFn(left[i], right[j]) <= 0) {
          result.push(left[i]);
          i += 1;
        } else {
          result.push(right[j]);
          j += 1;
        }
      }
      while (i < left.length) result.push(left[i++]);
      while (j < right.length) result.push(right[j++]);
      return result;
    }

    const sorted = sort(items);
    const fin = typeof performance !== 'undefined' ? performance.now() : Date.now();

    return {
      sorted,
      comparaciones,
      tiempoMs: Math.max(0, fin - inicio),
      complejidad: 'O(n log n)'
    };
  }

  /**
   * Insertion Sort O(n^2) para comparar empíricamente contra Merge Sort.
   */
  static insertionSort(items, compareFn) {
    const inicio = typeof performance !== 'undefined' ? performance.now() : Date.now();
    const arr = items.slice();
    let comparaciones = 0;

    for (let i = 1; i < arr.length; i++) {
      const key = arr[i];
      let j = i - 1;
      while (j >= 0) {
        comparaciones += 1;
        if (compareFn(arr[j], key) > 0) {
          arr[j + 1] = arr[j];
          j -= 1;
        } else {
          break;
        }
      }
      arr[j + 1] = key;
    }

    const fin = typeof performance !== 'undefined' ? performance.now() : Date.now();
    return {
      sorted: arr,
      comparaciones,
      tiempoMs: Math.max(0, fin - inicio),
      complejidad: 'O(n²)'
    };
  }

  /**
   * Búsqueda Binaria O(log n) sobre arreglo previamente ordenado,
   * devolviendo la traza de intervalos [izq, mid, der].
   */
  static busquedaBinaria(sortedItems, targetValue, keyExtractor) {
    const objetivo = Algoritmos.normalizar(targetValue);
    let izq = 0;
    let der = sortedItems.length - 1;
    let comparaciones = 0;
    const pasos = [];

    while (izq <= der) {
      const mid = Math.floor((izq + der) / 2);
      const actual = Algoritmos.normalizar(keyExtractor(sortedItems[mid]));
      comparaciones += 1;

      pasos.push({
        paso: comparaciones,
        izq,
        mid,
        der,
        evaluado: keyExtractor(sortedItems[mid])
      });

      if (actual === objetivo) {
        return { encontrado: true, indice: mid, item: sortedItems[mid], comparaciones, pasos };
      }
      if (actual < objetivo) {
        izq = mid + 1;
      } else {
        der = mid - 1;
      }
    }

    return { encontrado: false, indice: -1, item: null, comparaciones, pasos };
  }
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { Algoritmos };
}
