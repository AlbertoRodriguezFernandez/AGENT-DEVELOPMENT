import jade.core.Runtime;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.AgentController;
import jade.wrapper.ContainerController;

public class Main {
    public static void main(String[] args) throws Exception {

        // 1. Obtener el runtime de JADE
        Runtime rt = Runtime.instance();

        // 2. Configurar el perfil del contenedor
        Profile p = new ProfileImpl();
        p.setParameter(Profile.MAIN_HOST, "localhost");  // máquina local
        p.setParameter(Profile.CONTAINER_NAME, "MiContenedor"); // nombre del contenedor

        // 3. Crear el contenedor
        ContainerController cc = rt.createAgentContainer(p);

        // 4. Crear y arrancar el agente
        AgentController ac = cc.createNewAgent(
                "alberto",                          // nombre del agente
                Ejercicio1.class.getCanonicalName(), // clase del agente
                null                                // parámetros opcionales
        );
        ac.start();

        System.out.println("Contenedor y agente lanzados correctamente");
    }
}
