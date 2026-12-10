/* =============================================================================
 * EstadisticaProbabilidad.js
 * Estadística Descriptiva y Probabilidad aplicadas a la Agenda de Contactos:
 *  - Media, mediana, moda, varianza muestral s^2, desviación estándar s,
 *    cuartiles (Q1, Q2, Q3) e IQR del número de medios por contacto
 *  - Tabla de frecuencias (absoluta, relativa, acumulada y porcentaje)
 *  - Probabilidad empírica P(A), conjunta P(A ∩ B), condicional P(B | A)
 *    y prueba de independencia estadística
 *  - Recomendador Bayesiano (con suavizado de Laplace) para sugerir el
 *    siguiente tipo de medio al registrar en medio-form.html
 *  - Entropía de Shannon H(X) en bits
 * ============================================================================= */

class EstadisticaProbabilidad {
  static percentil(sortedValues, p) {
    if (!sortedValues.length) return 0;
    if (sortedValues.length === 1) return sortedValues[0];
    const idx = (p / 100) * (sortedValues.length - 1);
    const low = Math.floor(idx);
    const high = Math.ceil(idx);
    if (low === high) return sortedValues[low];
    return sortedValues[low] + (idx - low) * (sortedValues[high] - sortedValues[low]);
  }

  /**
   * Estadística descriptiva de X = cantidad de medios por contacto.
   */
  static resumenMediosPorContacto(contactos) {
    const n = contactos.length;
    if (n === 0) {
      return {
        n: 0,
        totalMedios: 0,
        media: 0,
        mediana: 0,
        moda: [],
        varianzaMuestral: 0,
        desviacionEstandar: 0,
        min: 0,
        max: 0,
        q1: 0,
        q3: 0,
        iqr: 0,
        sinMedios: 0
      };
    }

    const valores = contactos.map((c) => (c.medios || []).length);
    const ordenados = [...valores].sort((a, b) => a - b);
    const totalMedios = valores.reduce((acc, v) => acc + v, 0);
    const media = totalMedios / n;

    // Moda(s)
    const conteo = new Map();
    let maxFrec = 0;
    for (const v of valores) {
      const f = (conteo.get(v) || 0) + 1;
      conteo.set(v, f);
      if (f > maxFrec) maxFrec = f;
    }
    const moda = Array.from(conteo.entries())
      .filter(([, f]) => f === maxFrec)
      .map(([v]) => v)
      .sort((a, b) => a - b);

    const sumaCuadrados = valores.reduce((acc, v) => acc + Math.pow(v - media, 2), 0);
    const varianzaMuestral = n > 1 ? sumaCuadrados / (n - 1) : 0;
    const desviacionEstandar = Math.sqrt(varianzaMuestral);

    const q1 = EstadisticaProbabilidad.percentil(ordenados, 25);
    const mediana = EstadisticaProbabilidad.percentil(ordenados, 50);
    const q3 = EstadisticaProbabilidad.percentil(ordenados, 75);

    return {
      n,
      totalMedios,
      media,
      mediana,
      moda,
      varianzaMuestral,
      desviacionEstandar,
      min: ordenados[0],
      max: ordenados[ordenados.length - 1],
      q1,
      q3,
      iqr: q3 - q1,
      sinMedios: valores.filter((v) => v === 0).length
    };
  }

  /**
   * Tabla de frecuencias de tipos de medio registrados y Entropía de Shannon H(X).
   */
  static tablaFrecuenciasTipos(contactos, tiposActivos) {
    const todosMedios = contactos.flatMap((c) => c.medios || []);
    const totalMedios = todosMedios.length;
    let acumulada = 0;
    let entropia = 0;

    const filas = tiposActivos.map((tipo) => {
      const fi = todosMedios.filter((m) => Number(m.fk_id_tipo) === Number(tipo.id_tipo)).length;
      const hi = totalMedios > 0 ? fi / totalMedios : 0;
      acumulada += fi;
      if (hi > 0) {
        entropia -= hi * Math.log2(hi);
      }
      return {
        tipo,
        fi,
        hi,
        Fi: acumulada,
        porcentaje: hi * 100
      };
    });

    const entropiaMaxima = tiposActivos.length > 1 ? Math.log2(tiposActivos.length) : 0;

    return {
      totalMedios,
      filas,
      entropia,
      entropiaMaxima
    };
  }

  /**
   * Probabilidad empírica y condicional P(B | A) sobre contactos que poseen
   * al menos un medio del tipo A y del tipo B.
   */
  static probabilidadCondicional(contactos, idTipoA, idTipoB) {
    const n = contactos.length;
    if (n === 0) {
      return {
        n: 0,
        conteoA: 0,
        conteoB: 0,
        conteoAyB: 0,
        pA: 0,
        pB: 0,
        pAyB: 0,
        pBDadoA: null,
        pADadoB: null,
        sonIndependientes: null
      };
    }

    const tieneTipo = (c, idTipo) =>
      (c.medios || []).some((m) => Number(m.fk_id_tipo) === Number(idTipo));

    let conteoA = 0;
    let conteoB = 0;
    let conteoAyB = 0;

    for (const c of contactos) {
      const hasA = tieneTipo(c, idTipoA);
      const hasB = tieneTipo(c, idTipoB);
      if (hasA) conteoA += 1;
      if (hasB) conteoB += 1;
      if (hasA && hasB) conteoAyB += 1;
    }

    const pA = conteoA / n;
    const pB = conteoB / n;
    const pAyB = conteoAyB / n;
    const pBDadoA = conteoA > 0 ? conteoAyB / conteoA : null;
    const pADadoB = conteoB > 0 ? conteoAyB / conteoB : null;
    const sonIndependientes =
      conteoA > 0 && conteoB > 0 ? Math.abs(pAyB - pA * pB) < 0.05 : null;

    return {
      n,
      conteoA,
      conteoB,
      conteoAyB,
      pA,
      pB,
      pAyB,
      pBDadoA,
      pADadoB,
      sonIndependientes
    };
  }

  /**
   * Sugerencia Bayesiana (con suavizado de Laplace) para medio-form.html:
   * Dado los tipos que ya tiene el contacto, estima qué tipo faltante tiene
   * mayor probabilidad condicional según los patrones de la agenda del usuario.
   */
  static sugerirSiguienteMedio(contactoObjetivo, contactosUsuario, tiposActivos) {
    const tiposActuales = new Set((contactoObjetivo.medios || []).map((m) => Number(m.fk_id_tipo)));
    const faltantes = tiposActivos.filter((t) => !tiposActuales.has(Number(t.id_tipo)));

    if (faltantes.length === 0) {
      return null;
    }

    const k = tiposActivos.length;
    const n = contactosUsuario.length;
    const actualList = Array.from(tiposActuales);
    const tipoNombreById = new Map(tiposActivos.map((t) => [Number(t.id_tipo), t.tx_nombre]));

    let mejor = null;

    for (const candidato of faltantes) {
      let score;
      let explicacion;

      if (actualList.length > 0 && n > 0) {
        // Promedio de P(candidato | tipoActual) con suavizado de Laplace (alpha = 1)
        let sumaProb = 0;
        let mejorEvidencia = { prob: -1, tipoId: actualList[0] };

        for (const idEv of actualList) {
          const stats = EstadisticaProbabilidad.probabilidadCondicional(
            contactosUsuario,
            idEv,
            candidato.id_tipo
          );
          const pLaplace = (stats.conteoAyB + 1) / (stats.conteoA + 2);
          sumaProb += pLaplace;
          if (pLaplace > mejorEvidencia.prob) {
            mejorEvidencia = { prob: pLaplace, tipoId: idEv };
          }
        }
        score = sumaProb / actualList.length;
        const nombreEv = tipoNombreById.get(mejorEvidencia.tipoId) || 'otro medio';
        explicacion = `Estimación condicional P(${candidato.tx_nombre} | ${nombreEv}) con suavizado de Laplace = ${(score * 100).toFixed(1)}%`;
      } else {
        // Sin medios previos en este contacto: probabilidad a priori P(candidato) con Laplace
        const conteo = contactosUsuario.filter((c) =>
          (c.medios || []).some((m) => Number(m.fk_id_tipo) === Number(candidato.id_tipo))
        ).length;
        score = (conteo + 1) / (n + k);
        explicacion = `Probabilidad a priori P(${candidato.tx_nombre}) con suavizado de Laplace = ${(score * 100).toFixed(1)}%`;
      }

      if (!mejor || score > mejor.probabilidad) {
        mejor = {
          tipo: candidato,
          probabilidad: score,
          explicacion
        };
      }
    }

    return mejor;
  }
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { EstadisticaProbabilidad };
}
