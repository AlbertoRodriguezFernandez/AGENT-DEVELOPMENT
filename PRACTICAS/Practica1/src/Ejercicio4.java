import jade.core.Agent;
import jade.core.behaviours.Behaviour;

public class Ejercicio4 extends Agent {

    @Override
    protected void setup() {

        addBehaviour(new Behaviour() {
            private int contador = 0;

            @Override
            public void action() {
                System.out.println("eco");
                contador++;
            }

            @Override
            public boolean done() {
                return contador >= 5; // se ejecuta 5 veces
            }
        });
    }
}
