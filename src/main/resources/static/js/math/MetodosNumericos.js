/* =============================================================================
 * MetodosNumericos.js
 * Métodos Numéricos aplicados al análisis de la Agenda de Contactos:
 *  - Integración numérica (Regla del Trapecio Compuesta) sobre la Curva de Lorenz
 *    para calcular el Índice de Gini de distribución de medios entre contactos
 *  - Ajuste por Mínimos Cuadrados (y = a0 + a1*x) resolviendo las ecuaciones
 *    normales A^T*A*a = A^T*y mediante Eliminación Gaussiana con pivoteo parcial
 *  - Método de Newton-Raphson para estimar el número de contactos necesarios
 *    para alcanzar una meta de medios bajo el modelo de crecimiento, con tabla
 *    de iteraciones y error relativo aproximado (ea %)
 * ============================================================================= */

class MetodosNumericos {
  /**
   * Regla del Trapecio Compuesta para una malla de puntos (x_i, y_i).
   */
  static reglaTrapecioCompuesta(puntos) {
    if (!puntos || puntos.length < 2) return 0;
    let area = 0;
    for (let i = 0; i < puntos.length - 1; i++) {
      const h = puntos[i + 1].x - puntos[i].x;
      area += (h / 2) * (puntos[i].y + puntos[i + 1].y);
    }
    return area;
  }

  /**
   * Construye la Curva de Lorenz de medios por contacto y calcula el
   * Índice de Gini = 1 - 2 * Área(Curva de Lorenz) vía Regla del Trapecio.
   */
  static curvaLorenzYGini(contactos) {
    const n = contactos.length;
    if (n === 0) {
      return {
        puntos: [
          { x: 0, y: 0 },
          { x: 1, y: 1 }
        ],
        areaBajoLorenz: 0.5,
        gini: 0,
        totalMedios: 0
      };
    }

    const conteos = contactos.map((c) => (c.medios || []).length);
    const ordenados =
      typeof Algoritmos !== 'undefined'
        ? Algoritmos.mergeSort(conteos, (a, b) => a - b).sorted
        : [...conteos].sort((a, b) => a - b);

    const totalMedios = ordenados.reduce((acc, v) => acc + v, 0);
    if (totalMedios === 0) {
      return {
        puntos: [
          { x: 0, y: 0 },
          { x: 1, y: 1 }
        ],
        areaBajoLorenz: 0.5,
        gini: 0,
        totalMedios: 0
      };
    }

    const puntos = [{ x: 0, y: 0 }];
    let sumaAcum = 0;
    for (let i = 0; i < n; i++) {
      sumaAcum += ordenados[i];
      puntos.push({
        x: (i + 1) / n,
        y: sumaAcum / totalMedios
      });
    }

    const areaBajoLorenz = MetodosNumericos.reglaTrapecioCompuesta(puntos);
    const gini = Math.max(0, Math.min(1, 1 - 2 * areaBajoLorenz));

    return {
      puntos,
      areaBajoLorenz,
      gini,
      totalMedios
    };
  }

  /**
   * Ajuste lineal por Mínimos Cuadrados (y = a0 + a1*x) sobre el crecimiento
   * acumulado de medios conforme aumentan los contactos (1..n).
   * Resuelve el sistema normal 2x2 usando Eliminación Gaussiana con pivoteo parcial.
   */
  static regresionLinealCrecimiento(contactos) {
    const ordenadosPorId = [...contactos].sort((a, b) => a.id_contacto - b.id_contacto);
    let acum = 0;
    const puntos = ordenadosPorId.map((c, idx) => {
      acum += (c.medios || []).length;
      return { x: idx + 1, y: acum };
    });

    const n = puntos.length;
    if (n < 2) {
      const y0 = n === 1 ? puntos[0].y : 0;
      return {
        valido: false,
        puntos,
        a0: 0,
        a1: y0 || 1,
        r2: 0,
        rmse: 0,
        sistemaNormal: null
      };
    }

    let sumX = 0;
    let sumY = 0;
    let sumX2 = 0;
    let sumXY = 0;
    for (const p of puntos) {
      sumX += p.x;
      sumY += p.y;
      sumX2 += p.x * p.x;
      sumXY += p.x * p.y;
    }

    const A = [
      [n, sumX],
      [sumX, sumX2]
    ];
    const b = [sumY, sumXY];

    const solucion =
      typeof AlgebraLineal !== 'undefined'
        ? AlgebraLineal.eliminacionGaussiana(A, b)
        : null;

    if (!solucion) {
      return { valido: false, puntos, a0: 0, a1: 0, r2: 0, rmse: 0, sistemaNormal: { A, b } };
    }

    const [a0, a1] = solucion;
    const yMedia = sumY / n;
    let ssRes = 0;
    let ssTot = 0;

    for (const p of puntos) {
      const yHat = a0 + a1 * p.x;
      ssRes += Math.pow(p.y - yHat, 2);
      ssTot += Math.pow(p.y - yMedia, 2);
    }

    const rmse = Math.sqrt(ssRes / n);
    const r2 = ssTot > 0 ? Math.max(0, 1 - ssRes / ssTot) : 1;

    return {
      valido: true,
      puntos,
      a0,
      a1,
      r2,
      rmse,
      sistemaNormal: { A, b }
    };
  }

  /**
   * Método de Newton-Raphson para encontrar x (número de contactos) donde el
   * modelo no lineal de crecimiento suavizado g(x) = a0 + a1*x + 0.5*ln(x + 1)
   * alcanza la meta M de medios registrados:
   *   f(x)  = a0 + a1*x + 0.5*ln(x + 1) - meta = 0
   *   f'(x) = a1 + 0.5 / (x + 1)
   */
  static newtonRaphsonMetaMedios({ a0, a1, meta, x0 = 10, toleranciaPct = 0.001, maxIter = 20 }) {
    const pendiente = Math.max(0.25, Number(a1) || 1);
    const intercepto = Number(a0) || 0;
    const objetivo = Number(meta);

    const f = (x) => intercepto + pendiente * x + 0.5 * Math.log(Math.max(1e-6, x + 1)) - objetivo;
    const df = (x) => pendiente + 0.5 / Math.max(1e-6, x + 1);

    let x = Math.max(0.5, Number(x0) || 10);
    const iteraciones = [];
    let convergio = false;

    for (let k = 1; k <= maxIter; k++) {
      const fx = f(x);
      const dfx = df(x);
      if (Math.abs(dfx) < 1e-12) {
        break;
      }
      const xNext = Math.max(0, x - fx / dfx);
      const errorRelPct = xNext !== 0 ? (Math.abs(xNext - x) / Math.abs(xNext)) * 100 : 0;

      iteraciones.push({
        k,
        xk: x,
        fx,
        dfx,
        xNext,
        errorRelPct
      });

      x = xNext;
      if (errorRelPct < toleranciaPct || Math.abs(fx) < 1e-9) {
        convergio = true;
        break;
      }
    }

    return {
      raiz: x,
      contactosEstimados: Math.ceil(x),
      convergio,
      iteraciones,
      ecuacion: `f(x) = ${intercepto.toFixed(2)} + ${pendiente.toFixed(2)}x + 0.5·ln(x + 1) - ${objetivo}`
    };
  }
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { MetodosNumericos };
}
