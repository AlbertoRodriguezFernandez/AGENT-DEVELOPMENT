package dba.practica3.agente;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Agente que representa a Santa Claus
 *
 * Se encarga de validar 80% confiable / 20% no confiable, mediante una negociación FIPA
 * Recibe una propuesta (PROPOSE) y responde con ACCEPT_PROPOSAL o REJECT_PROPOSAL.
 *
 * Además, responde a
 * solicitudes de ubicación REQUEST mediante INFORM con coordenadas
 * confirmación final de misión INFORM e INFORM con HoHoHo!
 */
public class AgenteSantaClaus extends Agent {

    // Código secreto utilizado para validar al buscador ante Rudolph
    private String secretCode;
    // Secreto compartido conocido por Santa y Rudolph de antemano
    public static final String SHARED_SECRET = "COMPI";

    /**
     * Inicializa Santa Claus,
     * fija el código secreto de la misióny registra los comportamientos de negociación y comunicación
     */
    protected void setup() {
        System.out.println("Agente Santa Claus " + getAID().getName() + " está listo.");
        // Los argumentos (como la ruta de coordenadas) no se usan aquí; sólo Rudolph carga renos desde fichero.
        // Object[] args = getArguments(); // <- si quisieras leer algo adicional

        // Usar el secreto compartido en vez de uno aleatorio
        secretCode = SHARED_SECRET;
        System.out.println("Santa: El código secreto de esta misión es: " + secretCode);

        addBehaviour(new NegotiationBehaviour());
        addBehaviour(new CommunicationBehaviour());
    }

    /**
     * Comportamiento que gestiona la negociación inicial
     *
     * Recibe PROPOSE del buscador y decide aceptar o rechazar según una probabilidad 80/20
     * ACCEPT_PROPOSAL o REJECT_PROPOSAL
     */
    private class NegotiationBehaviour extends CyclicBehaviour {
        public void action() {
            MessageTemplate mt = MessageTemplate.MatchPerformative(ACLMessage.PROPOSE);
            ACLMessage msg = myAgent.receive(mt);

            if (msg != null) {
                System.out.println("Santa: He recibido una propuesta de " + msg.getSender().getName());
                System.out.println("Santa: Contenido: " + msg.getContent());
                
                // Responder siempre al Elfo (quien envió el mensaje)
                ACLMessage reply = msg.createReply();

                // Simular la probabilidad de confianza
                if (Math.random() < 0.8) {
                    // Digno de confianza
                    System.out.println("Santa: El agente es de confianza. Aceptando propuesta.");
                    reply.setPerformative(ACLMessage.ACCEPT_PROPOSAL);
                    reply.setContent("Rakas Joulupukki, Aceptado código " + secretCode + ", Kiitos");
                } else {
                    // No es de confianza
                    System.out.println("Santa: El agente no es de confianza. Rechazando propuesta.");
                    reply.setPerformative(ACLMessage.REJECT_PROPOSAL);
                    reply.setContent("Rakas Joulupukki, echa para alla con la calor, Kiitos");
                }
                myAgent.send(reply);
            } else {
                block();
            }
        }
    }

    /**
     * Comportamiento cíclico para comunicación general con el buscador
     *
     * REQUEST, responde con la ubicación de Santa con INFORM
     * INFORM, con "Misión cumplida", responde con HoHoHo! para finalizar
     * Si el mensaje no se reconoce, responde NOT_UNDERSTOOD
     */
    private class CommunicationBehaviour extends CyclicBehaviour {
        public void action() {
            ACLMessage msg = myAgent.receive();
            if (msg == null) {
                block();
                return;
            }

            ACLMessage reply = msg.createReply();

            if (msg.getPerformative() == ACLMessage.REQUEST) {
                // Responder solicitudes de ubicación
                String content = msg.getContent();
                if (content != null && (content.contains("dónde") || content.contains("where"))) {
                    reply.setPerformative(ACLMessage.INFORM);
                    reply.setContent("Rakas Joulupukki, estoy en 0,0, Kiitos");
                    myAgent.send(reply);
                    System.out.println("Santa: Enviando ubicación al Elfo.");
                    return;
                }
            }

            if (msg.getPerformative() == ACLMessage.INFORM) {
                String content = msg.getContent();
                if (content != null && (content.contains("Misión cumplida") || content.contains("encontrado"))) {
                    // Responder con confirmación en formato finlandés
                    reply.setPerformative(ACLMessage.INFORM);
                    if (content.contains("Misión cumplida")) {
                        reply.setContent("Rakas Joulupukki, HoHoHo, Kiitos");
                        System.out.println("Santa: He recibido confirmación de misión cumplida. HoHoHo!");
                    } else {
                        reply.setContent("Rakas Joulupukki, Reno confirmado, Kiitos");
                        System.out.println("Santa: Confirmando rescate de reno.");
                    }
                    myAgent.send(reply);
                    return;
                }
            }

            // Si no encaja, ignorar o enviar not_understood
            reply.setPerformative(ACLMessage.NOT_UNDERSTOOD);
            reply.setContent("No entiendo");
            myAgent.send(reply);
        }
    }
}
