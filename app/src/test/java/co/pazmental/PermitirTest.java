package co.pazmental;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import co.pazmental.Reglas.Decision;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

/** Botón «Permitir» de un toque en el historial. Criterios 2 y 4 del encargo 001. Datos sintéticos. */
public class PermitirTest {

    private static final String NUM = "+573001234567";
    private static final Set<String> NADA = Collections.emptySet();

    private static Set<String> con(String n) {
        Set<String> s = new HashSet<>();
        s.add(n);
        return s;
    }

    @Test public void rechazada_de_numero_desconocido_se_ve() {
        assertTrue(Permitir.seVe(new Evento(1L, NUM, Decision.SILENCIAR_PRIMERA), NADA, NADA));
        assertTrue(Permitir.seVe(new Evento(1L, "+13055551234", Decision.SILENCIAR_PAIS), NADA, NADA));
        assertTrue(Permitir.seVe(new Evento(1L, NUM, Decision.SILENCIAR_DESCANSO), NADA, NADA));
    }

    @Test public void numero_oculto_no_se_ve() {
        assertFalse(Permitir.seVe(new Evento(1L, "", Decision.RECHAZAR_OCULTO), NADA, NADA));
        assertFalse(Permitir.seVe(new Evento(1L, null, Decision.SILENCIAR_PRIMERA), NADA, NADA));
    }

    @Test public void numero_ya_en_confianza_no_se_ve() {
        assertFalse(Permitir.seVe(new Evento(1L, NUM, Decision.SILENCIAR_PRIMERA), con(NUM), NADA));
    }

    @Test public void numero_en_bloqueados_no_se_ve() {
        assertFalse(Permitir.seVe(new Evento(1L, NUM, Decision.SILENCIAR_BLOQUEADO), NADA, con(NUM)));
        // Aunque la llamada sea anterior al bloqueo.
        assertFalse(Permitir.seVe(new Evento(1L, NUM, Decision.SILENCIAR_PRIMERA), NADA, con(NUM)));
    }

    @Test public void llamada_que_sono_no_se_ve() {
        assertFalse(Permitir.seVe(new Evento(1L, NUM, Decision.SONAR_INSISTE), NADA, NADA));
        assertFalse(Permitir.seVe(new Evento(1L, NUM, Decision.SONAR_DOMICILIO), NADA, NADA));
        assertFalse(Permitir.seVe(new Evento(1L, NUM, Decision.SONAR_CONFIANZA), NADA, NADA));
    }

    @Test public void otro_numero_en_las_listas_no_lo_oculta() {
        assertTrue(Permitir.seVe(new Evento(1L, NUM, Decision.SILENCIAR_PRIMERA),
                con("+573009999999"), con("+573008888888")));
    }

    @Test public void recorre_todo_el_enum() {
        for (Decision d : Decision.values()) {
            assertEquals(d.name(), !Reglas.suena(d), Permitir.seVe(new Evento(1L, NUM, d), NADA, NADA));
        }
    }

    @Test public void tras_permitir_el_boton_desaparece_y_la_siguiente_llamada_suena() {
        Evento e = new Evento(1L, NUM, Decision.SILENCIAR_PRIMERA);
        Set<String> confianza = new HashSet<>();
        assertTrue(Permitir.seVe(e, confianza, NADA));
        confianza.add(e.numero); // lo que hace almacen.ponerEnLista(num, true)
        assertFalse(Permitir.seVe(e, confianza, NADA));
        Set<String> pais = con("57");
        assertEquals(Decision.SONAR_CONFIANZA, Reglas.decidir("3001234567", false, pais,
                new java.util.HashMap<>(), 0L, "", 0L, confianza, NADA, false));
    }

    @Test public void textos_del_boton() {
        assertEquals("Permitir", Permitir.ROTULO);
        assertEquals("Permitir +57 300 123 4567", Permitir.descripcion(NUM));
        assertEquals("+57 300 123 4567 ahora suena siempre", Permitir.aviso(NUM));
    }
}
