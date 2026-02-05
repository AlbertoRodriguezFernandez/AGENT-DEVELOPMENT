
import jade.core.Agent;
import java.util.Iterator;

public class BasicHelloWorld extends Agent {

    @Override
    // Inicialización del agente
    protected void setup() {

        System.out.println("Hola! Soy tu primer agente");

        System.out.println("My local-name is " + getAID().getLocalName());

        System.out.println("My GUID is " + getAID().getName());

        System.out.println("My addresses are:");
        Iterator it = getAID().getAllAddresses();
        while (it.hasNext()) {

            System.out.println("- " + it.next());
        }

        doDelete(); // Llamada para que el agente termine
    }

    @Override
    // Liberar recursos del agente antes de finalizar
    protected void takeDown() {

        System.out.println("Terminating agent...");
    }

}


