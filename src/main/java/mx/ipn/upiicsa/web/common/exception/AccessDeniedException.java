package mx.ipn.upiicsa.web.common.exception;

/**
 * Excepción de acceso que el servicio lanza cuando un usuario intenta
 * operar sobre datos que no son suyos.
 *
 * <p>La captura {@code GlobalControllerAdvice} y la convierte en un redirect
 * con mensaje flash, sin filtrar datos ajenos.
 * Rúbrica: §4.5 (cada usuario solo ve y modifica lo propio).</p>
 */
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) { super(message); }
}