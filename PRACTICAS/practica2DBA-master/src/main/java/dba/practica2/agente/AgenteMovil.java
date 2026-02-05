package dba.practica2.agente;

import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;
import dba.practica2.entorno.Entorno;
import dba.practica2.mundo.Mundo;

public class AgenteMovil extends Agent {
    private Entorno entorno;
    private AgenteEstado estado;
    private PoliticaDecision politica;
    private Mundo mundo;
    private int objetivo_x;
    private int objetivo_y;
    private int modoRTA = 1; // Por defecto, modo 1 (primer mejor)

    @Override
    protected void setup() {
        System.out.println("[AGENTE] Iniciando agente móvil...");

        Object[] args = getArguments();
        entorno = (Entorno) args[0];
        estado = (AgenteEstado) args[1];

        // Si se pasa el mundo como tercer argumento, lo usamos
        if (args.length > 2 && args[2] instanceof Mundo) {
            mundo = (Mundo) args[2];
        }

        politica = new PoliticaDecision();

        // Inicializar RTA* si tenemos el mundo (solo para conocer dimensiones)
        if (mundo != null) {
            // Verificar si se pasaron coordenadas del objetivo como argumentos
            if (args.length >= 5 && args[3] instanceof Integer && args[4] instanceof Integer) {
                // Usar objetivo personalizado pasado desde Main
                objetivo_x = (Integer) args[3];
                objetivo_y = (Integer) args[4];
                System.out.println("[AGENTE] Usando objetivo personalizado: (" + objetivo_x + ", " + objetivo_y + ")");
            } else {
                // Objetivo por defecto: esquina inferior derecha del mundo
                objetivo_x = mundo.getColumnas() - 1;
                objetivo_y = mundo.getFilas() - 1;
                System.out.println("[AGENTE] Usando objetivo por defecto: (" + objetivo_x + ", " + objetivo_y + ")");
            }
            
            // Verificar si se pasó el modo RTA* como sexto argumento
            if (args.length >= 6 && args[5] instanceof Integer) {
                modoRTA = (Integer) args[5];
                System.out.println("[AGENTE] Modo RTA*: " + (modoRTA == 1 ? "Primer mejor (RTA*)" : "Segundo mejor (LRTA*)"));
            }
            
            // Inicializar RTA* SIN pasar el mundo completo, solo dimensiones
            politica.inicializarRTAStar(objetivo_x, objetivo_y, modoRTA, mundo.getColumnas(), mundo.getFilas());
        }

        addBehaviour(new TickerBehaviour(this, 3) { // lo pomgo normal para poder entender q pasa, 500 ms
            @Override
            protected void onTick() {
                if (!estado.isVivo()) {
                    stop();
                    System.out.println("[AGENTE] El agente ha muerto. Terminando ejecución.");
                    System.out.println();
                    System.out.println("=== ESTADÍSTICAS FINALES ===");
                    System.out.println("Movimientos realizados: " + estado.getMovimientosRealizados());
                    System.out.println("Energía inicial: " + estado.getEnergiaInicial());
                    System.out.println("Energía consumida: " + estado.getEnergiaConsumida());
                    System.out.println("Energía restante: " + estado.getEnergia());

                    // Mostrar estadísticas finales si RTA* está inicializado
                    if (politica.getRTAStar() != null) {
                        System.out.println("Nodos expandidos (RTA*): " + politica.getRTAStar().getNodosExpandidos());
                        System.out.println("Runtime total (RTA*): " + politica.getRTAStar().getRuntime()/1000000 + " ms");
                    }
                    System.out.println("================================");
                    return;
                }

                Percepcion percepcion = entorno.getPercepcion(estado);
                Accion accion = politica.decidir(percepcion);
                entorno.ejecutarAccion(estado, accion);

                System.out.println("[CICLO] Posición actual: (" + estado.getX() + ", " + estado.getY() + ")");
                System.out.println("[CICLO] Energía restante: " + estado.getEnergia());

                // Verificar si llegamos al objetivo
                if (mundo != null) {
                    if (estado.getX() == objetivo_x && estado.getY() == objetivo_y) {
                        System.out.println("[AGENTE] ¡Objetivo alcanzado! Terminando ejecución.");
                        System.out.println();
                        System.out.println("=== ESTADÍSTICAS FINALES ===");
                        System.out.println("Movimientos realizados: " + estado.getMovimientosRealizados());
                        System.out.println("Energía inicial: " + estado.getEnergiaInicial());
                        System.out.println("Energía consumida: " + estado.getEnergiaConsumida());
                        System.out.println("Energía restante: " + estado.getEnergia());

                        // Mostrar estadísticas finales
                        if (politica.getRTAStar() != null) {
                            System.out.println("Nodos expandidos (RTA*): " + politica.getRTAStar().getNodosExpandidos());
                            System.out.println("Runtime total (RTA*): " + politica.getRTAStar().getRuntime()/1000000 + " ms");
                        }
                        System.out.println("================================");
                        stop();
                    }
                }
            }
        });
    }

    public void cambiarObjetivo(int x, int y) {
        if (politica != null) {
            politica.cambiarObjetivo(x, y);
        }
    }
}
