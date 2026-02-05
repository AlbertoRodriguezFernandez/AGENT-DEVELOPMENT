import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;

public class Ejercicio2 extends Agent {

    @Override
    protected void setup() {

        addBehaviour(new OneShotBehaviour() {
            @Override
            public void action() {

                System.out.println("Soy el agente del ejercicio 2 y este mensaje se muestra solo una vez.");
            }
        });
    }
}
