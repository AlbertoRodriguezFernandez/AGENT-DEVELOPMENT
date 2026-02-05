import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;
import jade.core.behaviours.OneShotBehaviour;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Ejercicio6 extends Agent {

    @Override
    protected void setup() {

        // Formateador para mostrar la hora legible
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss.SSS");

        // 1. Comportamiento periódico (cada 500 ms)
        addBehaviour(new TickerBehaviour(this, 500) {
            private long startTime = System.currentTimeMillis();

            @Override
            protected void onTick() {
                long now = System.currentTimeMillis();
                long ideal = startTime + (getTickCount() * 500);

                System.out.println("[Ticker] Tick #" + getTickCount());
                System.out.println("  Hora real: " + sdf.format(new Date(now)));
                System.out.println("  Hora ideal: " + sdf.format(new Date(ideal)));
                System.out.println("  Diferencia (ms): " + (now - ideal));
            }
        });

        // 2. Añadimos una tarea pesada que consuma tiempo
        addBehaviour(new OneShotBehaviour() {
            @Override
            public void action() {
                System.out.println("[Tarea Pesada] Inicio...");
                try {
                    Thread.sleep(3000); // simula tarea de 3 segundos
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println("[Tarea Pesada] Fin.");
            }
        });
    }
}