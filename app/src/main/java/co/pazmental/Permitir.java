package co.pazmental;

import java.util.Set;

/**
 * El botón «Permitir» de las filas del historial: un toque deja el número en confianza.
 * Lógica pura, sin Android, para poder probarla.
 */
public final class Permitir {

    /** Texto del botón. */
    public static final String ROTULO = "Permitir";

    private Permitir() {}

    /**
     * ¿Se ve el botón en la fila de este evento? Solo si la llamada no sonó, el número no está vacío
     * (no era oculto) y el usuario todavía no decidió nada para él: ni está en confianza ni en
     * bloqueados.
     */
    public static boolean seVe(Evento e, Set<String> confianza, Set<String> bloqueados) {
        if (e == null || e.sono() || e.numero.isEmpty()) return false;
        return !confianza.contains(e.numero) && !bloqueados.contains(e.numero);
    }

    /** Descripción para lectores de pantalla: «Permitir +57 300 123 4567». */
    public static String descripcion(String numero) {
        return ROTULO + " " + Textos.numero(numero);
    }

    /** Aviso tras el toque: «+57 300 123 4567 ahora suena siempre». */
    public static String aviso(String numero) {
        return Textos.numero(numero) + " ahora suena siempre";
    }
}
