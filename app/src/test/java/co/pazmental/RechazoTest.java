package co.pazmental;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import co.pazmental.Reglas.Decision;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

/** Paz Mental 1.5: toda llamada que no suena se rechaza. Criterios 1, 3 y 6 del encargo 001. */
public class RechazoTest {

    /** Criterio 3: recorre todo el enum. Lo que no suena se rechaza; lo que suena se permite. */
    @Test public void cada_decision_que_no_suena_se_rechaza_y_la_que_suena_se_permite() {
        for (Decision d : Decision.values()) {
            Respuesta r = Respuesta.para(d);
            assertNotNull(d.name(), r);
            if (Reglas.suena(d)) {
                assertTrue(d.name() + " debe quedar permitida", r.permitida());
                assertFalse(d.name() + " no se bloquea", r.noPermitir);
                assertFalse(d.name() + " no se rechaza", r.rechazar);
                assertFalse(d.name() + " no se le quita el sonido", r.quitarSonido);
                assertFalse(d.name() + " queda en el registro", r.omitirRegistro);
                assertFalse(d.name() + " conserva su aviso", r.omitirAviso);
            } else {
                assertFalse(d.name() + " no debe quedar permitida", r.permitida());
                assertTrue(d.name() + ": setDisallowCall(true)", r.noPermitir);
                assertTrue(d.name() + ": setRejectCall(true)", r.rechazar);
                assertFalse(d.name() + ": setSkipCallLog(false)", r.omitirRegistro);
                assertTrue(d.name() + ": setSkipNotification(true)", r.omitirAviso);
                assertFalse(d.name() + ": sin setSilenceCall", r.quitarSonido);
            }
        }
    }

    /** Las decisiones de la 1.4 que antes solo quitaban el sonido ahora rechazan, como el oculto. */
    @Test public void las_que_antes_no_timbraban_responden_igual_que_el_oculto() {
        Respuesta oculto = Respuesta.para(Decision.RECHAZAR_OCULTO);
        assertSame(Respuesta.RECHAZAR, oculto);
        assertSame(oculto, Respuesta.para(Decision.SILENCIAR_PAIS));
        assertSame(oculto, Respuesta.para(Decision.SILENCIAR_PRIMERA));
        assertSame(oculto, Respuesta.para(Decision.SILENCIAR_BLOQUEADO));
        assertSame(oculto, Respuesta.para(Decision.SILENCIAR_DESCANSO));
        assertSame(Respuesta.PERMITIR, Respuesta.para(Decision.SONAR_INSISTE));
        assertSame(Respuesta.PERMITIR, Respuesta.para(Decision.SONAR_DOMICILIO));
        assertSame(Respuesta.PERMITIR, Respuesta.para(Decision.SONAR_CONFIANZA));
    }

    /**
     * Rechazo por omisión: solo tres decisiones suenan. Un valor nuevo del enum que no se agregue a
     * {@link Reglas#suena} cae en la rama de rechazo; si alguien lo agrega a suena, esta prueba falla
     * y obliga a revisarlo.
     */
    @Test public void solo_tres_decisiones_suenan_el_resto_se_rechaza_por_omision() {
        int suenan = 0;
        for (Decision d : Decision.values()) {
            if (Reglas.suena(d)) suenan++;
            else assertSame(d.name(), Respuesta.RECHAZAR, Respuesta.para(d));
        }
        assertEquals(3, suenan);
    }

    /** Los nombres del enum no cambian: el historial guardado los lee con valueOf. */
    @Test public void los_nombres_del_enum_no_cambian() {
        String[] esperados = {"RECHAZAR_OCULTO", "SILENCIAR_PAIS", "SILENCIAR_PRIMERA", "SONAR_INSISTE",
                "SONAR_DOMICILIO", "SONAR_CONFIANZA", "SILENCIAR_BLOQUEADO", "SILENCIAR_DESCANSO"};
        Decision[] v = Decision.values();
        assertEquals(esperados.length, v.length);
        for (int i = 0; i < v.length; i++) assertEquals(esperados[i], v[i].name());
        for (Decision d : v) {
            Evento e = Evento.leer(new Evento(7L, "+573001234567", d).serializar());
            assertNotNull(d.name(), e);
            assertEquals(d, e.decision);
        }
    }

    /** La etiqueta visible de cada llamada que no sonó dice «Rechazada». */
    @Test public void la_etiqueta_de_lo_que_no_suena_dice_rechazada() {
        for (Decision d : Decision.values()) {
            String t = Textos.etiqueta(d);
            if (Reglas.suena(d)) assertTrue(t, t.startsWith("Sonó"));
            else assertTrue(t, t.startsWith("Rechazada"));
        }
    }

    /** Criterio 3, segunda parte: el filtro ya no llama setSilenceCall. */
    @Test public void filtro_llamadas_no_llama_set_silence_call() throws IOException {
        String s = leer(new File(fuentes(), "co/pazmental/FiltroLlamadas.java"));
        assertFalse(s.contains("setSilenceCall"));
        assertTrue(s.contains("Respuesta.para(dec)"));
    }

    /** Criterio 6: ningún literal de texto del código de la app dice silenciar o silenciada. */
    @Test public void ningun_literal_de_texto_dice_silenciar() throws IOException {
        File[] archivos = new File(fuentes(), "co/pazmental").listFiles((dir, n) -> n.endsWith(".java"));
        assertNotNull(archivos);
        assertTrue(archivos.length > 5);
        List<String> malos = new ArrayList<>();
        for (File f : archivos) {
            for (String lit : literales(leer(f))) {
                if (lit.toLowerCase(java.util.Locale.ROOT).contains("ilenci")) malos.add(f.getName() + ": " + lit);
            }
        }
        assertTrue(malos.toString(), malos.isEmpty());
    }

    @Test public void el_extractor_de_literales_ignora_comentarios_e_identificadores() {
        List<String> l = literales("// \"comentario\"\n/* \"otro\" */ int SILENCIAR = 1; String a = \"x\\\"y\"; char c = '\"'; String b = \"z\";");
        assertEquals(2, l.size());
        assertEquals("x\\\"y", l.get(0));
        assertEquals("z", l.get(1));
    }

    // --------------------------------------------------------------- utilidades

    /** Carpeta de fuentes de la app. Gradle corre las pruebas desde el módulo {@code app}. */
    private static File fuentes() {
        File f = new File("src/main/java");
        if (!f.isDirectory()) f = new File("app/src/main/java");
        assertTrue("no se encuentra src/main/java desde " + new File(".").getAbsolutePath(), f.isDirectory());
        return f;
    }

    private static String leer(File f) throws IOException {
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    /** Literales de texto de un archivo Java, sin comentarios ni literales de carácter. */
    static List<String> literales(String s) {
        List<String> out = new ArrayList<>();
        int i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                while (i < n && s.charAt(i) != '\n') i++;
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                int fin = s.indexOf("*/", i + 2);
                i = fin < 0 ? n : fin + 2;
            } else if (c == '\'') {
                i++;
                while (i < n && s.charAt(i) != '\'') i += s.charAt(i) == '\\' ? 2 : 1;
                i++;
            } else if (c == '"') {
                int ini = ++i;
                while (i < n && s.charAt(i) != '"') i += s.charAt(i) == '\\' ? 2 : 1;
                out.add(s.substring(ini, Math.min(i, n)));
                i++;
            } else {
                i++;
            }
        }
        return out;
    }
}
