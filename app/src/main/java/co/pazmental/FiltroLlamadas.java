package co.pazmental;

import android.net.Uri;
import android.telecom.Call;
import android.telecom.CallScreeningService;
import android.telecom.TelecomManager;

import java.util.Map;

/** Android lo llama antes de que timbre una llamada de un número que no está en contactos. */
public class FiltroLlamadas extends CallScreeningService {

    @Override
    public void onScreenCall(Call.Details d) {
        if (d.getCallDirection() != Call.Details.DIRECTION_INCOMING) {
            respondToCall(d, new CallResponse.Builder().build());
            return;
        }

        Uri h = d.getHandle();
        String numero = h == null ? "" : h.getSchemeSpecificPart();
        boolean oculto = d.getHandlePresentation() != TelecomManager.PRESENTATION_ALLOWED;

        Almacen a = new Almacen(this);
        long ahora = System.currentTimeMillis();
        Map<String, Long> intentos = a.intentos();
        Reglas.Decision dec = Reglas.decidir(numero, oculto, a.paises(), intentos, ahora,
                a.domicilioPais(), a.domicilioFin(), a.confianza(), a.bloqueados(), a.enDescanso(ahora));
        a.guardarIntentos(intentos, ahora);

        // Todo lo que no timbra se rechaza: no llega a timbrar y no interrumpe la música.
        // Un resultado nuevo nunca suena por omisión (ver Respuesta.para).
        Respuesta p = Respuesta.para(dec);
        CallResponse.Builder r = new CallResponse.Builder();
        if (!p.permitida()) {
            r.setDisallowCall(p.noPermitir).setRejectCall(p.rechazar)
                    .setSkipCallLog(p.omitirRegistro).setSkipNotification(p.omitirAviso);
        }
        respondToCall(d, r.build());
        a.anotar(new Evento(ahora, oculto ? "" : Reglas.normalizar(numero), dec));
    }
}
