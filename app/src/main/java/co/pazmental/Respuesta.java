package co.pazmental;

import co.pazmental.Reglas.Decision;

/**
 * Qué le responde el filtro a Android para cada decisión. Lógica pura, sin Android, para poder
 * probarla: {@link FiltroLlamadas} copia estos valores tal cual en el {@code CallResponse}.
 *
 * Desde la 1.5 toda llamada que no suena se rechaza: no llega a timbrar, así que no interrumpe la
 * música. Queda en el registro de llamadas del teléfono y en el historial de la app, sin aviso de
 * llamada no contestada. Un valor nuevo del enum que no esté en {@link Reglas#suena} se rechaza por
 * omisión.
 */
public final class Respuesta {

    /** {@code setDisallowCall}: la llamada no llega al usuario. */
    public final boolean noPermitir;
    /** {@code setRejectCall}: se rechaza (en vez de dejarla timbrando sin sonido). */
    public final boolean rechazar;
    /** {@code setSkipCallLog}: false, la llamada queda en el registro del teléfono. */
    public final boolean omitirRegistro;
    /** {@code setSkipNotification}: sin aviso del sistema (decisión del humano, 2026-11-29). */
    public final boolean omitirAviso;
    /**
     * {@code setSilenceCall}: siempre false. La 1.4 lo usaba para las que no sonaban y la llamada
     * quedaba timbrando sin sonido; {@link FiltroLlamadas} ya no lo llama.
     */
    public final boolean quitarSonido;

    private Respuesta(boolean noPermitir, boolean rechazar, boolean omitirRegistro,
                      boolean omitirAviso, boolean quitarSonido) {
        this.noPermitir = noPermitir;
        this.rechazar = rechazar;
        this.omitirRegistro = omitirRegistro;
        this.omitirAviso = omitirAviso;
        this.quitarSonido = quitarSonido;
    }

    /** La llamada timbra con normalidad: los valores por defecto de {@code CallResponse.Builder}. */
    public static final Respuesta PERMITIR = new Respuesta(false, false, false, false, false);
    /** La llamada se rechaza, queda en el registro y no deja aviso. */
    public static final Respuesta RECHAZAR = new Respuesta(true, true, false, true, false);

    /** Respuesta para una decisión. Lo que no suena se rechaza, también un valor nuevo del enum. */
    public static Respuesta para(Decision d) {
        return Reglas.suena(d) ? PERMITIR : RECHAZAR;
    }

    /** ¿La llamada llega al usuario y timbra? */
    public boolean permitida() {
        return !noPermitir && !rechazar && !quitarSonido;
    }
}
