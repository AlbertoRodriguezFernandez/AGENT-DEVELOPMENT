import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;

public class Ejercicio3 extends Agent {

    @Override
    protected void setup() {

        addBehaviour(new TickerBehaviour(this, 2000) {
            @Override
            public void onTick() {
                System.out.println("Soy el agente del ejercicio 3 y repito este mensaje cada 2 segundos.");
            }
        });
    }
}
