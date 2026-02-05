import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;
import jade.core.behaviours.CyclicBehaviour;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

public class Ejercicio7 extends Agent {

    private boolean hayCambios = false;          // indica si hubo modificaciones desde el último guardado
    private long ultimaModificacion = System.currentTimeMillis();
    private final Random random = new Random();
    private final SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss.SSS");

    @Override
    protected void setup() {

        // 1. Simular modificaciones periódicas en el documento
        addBehaviour(new TickerBehaviour(this, 2000) { // cada 2s puede haber cambios
            @Override
            protected void onTick() {
                if (random.nextBoolean()) { // 50% de probabilidad de modificar
                    hayCambios = true;
                    ultimaModificacion = System.currentTimeMillis();
                    System.out.println("[Modificación] Documento editado en: " + sdf.format(new Date(ultimaModificacion)));
                } else {
                    System.out.println("[Sin cambios] En este ciclo no se ha modificado el documento.");
                }
            }
        });

        // 2. Guardado automático cada 5 segundos
        addBehaviour(new TickerBehaviour(this, 5000) {
            @Override
            protected void onTick() {
                if (hayCambios) {
                    System.out.println("[Guardado] Documento guardado en: " + sdf.format(new Date()));
                    hayCambios = false; // reinicia la bandera de cambios
                } else {
                    System.out.println("[Guardado] Sin cambios, no se guarda nada.");
                }
            }
        });

        // 3. Aviso de inactividad: comprobación continua
        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                long ahora = System.currentTimeMillis();
                if (ahora - ultimaModificacion > 10000) { // si pasan >10s sin cambios
                    System.out.println("[Aviso] Inactividad detectada desde hace más de 10s.");
                    ultimaModificacion = ahora; // reseteamos para no repetir aviso continuamente
                }
                block(1000); // chequeo cada segundo
            }
        });
    }
}