package dba.practica3.agente;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

/**
 * Agente Elfo Traductor
 *
 * Intermediario  entre el agente buscador y Santa Claus
 * TRaduce los mensajes entrantes y salientes para garantizar
 * que ambos agentes puedan comunicarse correctamente
 *
 */
public class AgenteElfoTraductor extends Agent {

    /**
     * Inicializa el agente Elfo Traductor y registra el comportamiento de traducción.
     */
    protected void setup() {
        System.out.println("Agente Elfo Traductor " + getAID().getName() + " está listo.");
        addBehaviour(new TranslationBehaviour());
    }

    /**
     * Comportamiento encargado de traducir mensajes entre formatos
     *
     * Recibe cualquier mensaje, analiza su contenido y devuelve una versión
     * traducida según el formato esperado por el destinatario
     */
    private class TranslationBehaviour extends CyclicBehaviour {

        public void action() {
            ACLMessage msg = myAgent.receive();
            if (msg != null) {
                String content = msg.getContent();
                String sender = msg.getSender().getLocalName();
                
                // Mensaje del Agente Buscador -> traducir a finlandés y reenviar a Santa
                if (content.startsWith("Bro") && content.endsWith("En Plan")) {
                    String coreContent = content.substring(4, content.length() - 8).trim();
                    String translated = "Rakas Joulupukki," + coreContent + ", Kiitos";
                    
                    ACLMessage toSanta = new ACLMessage(msg.getPerformative());
                    toSanta.addReceiver(new AID("santa", AID.ISLOCALNAME));
                    toSanta.setContent(translated);
                    // mantener el mismo conversation-id que usa el Buscador
                    toSanta.setConversationId(msg.getConversationId());
                    // opcional: guardar quién inició (no lo usaremos, pero no molesta)
                    toSanta.setReplyWith(msg.getSender().getName());
                    myAgent.send(toSanta);
                    System.out.println("Elfo: Traduciendo y reenviando a Santa: " + translated);
                    
                // Mensaje de Santa -> traducir y reenviar al Buscador
                } else if (content.startsWith("Rakas") || sender.equals("santa")) {
                    String translated;
                    if (content.contains("Kiitos")) {
                        String coreContent = content
                                .replace("Rakas Joulupukki,", "")
                                .replace(", Kiitos", "")
                                .trim();
                        translated = "Bro," + coreContent + ", En Plan";
                    } else {
                        translated = "Bro," + content + ", En Plan";
                    }

                    // IMPORTANTE: no usamos createReply() porque eso responde a Santa.
                    // Creamos un nuevo mensaje dirigido explícitamente al agente buscador,
                    // copiando el mismo conversation-id que venía de Santa (que a su vez
                    // es el que puso el Buscador al iniciar la conversación).
                    ACLMessage toAgent = new ACLMessage(msg.getPerformative());
                    toAgent.addReceiver(new AID("buscador", AID.ISLOCALNAME));
                    toAgent.setContent(translated);
                    toAgent.setConversationId(msg.getConversationId());
                    myAgent.send(toAgent);
                    System.out.println("Elfo: Traduciendo respuesta de Santa al Agente: " + translated);
                    
                } else {
                    ACLMessage reply = msg.createReply();
                    reply.setPerformative(ACLMessage.NOT_UNDERSTOOD);
                    reply.setContent("No entiendo el formato del mensaje.");
                    myAgent.send(reply);
                }
            } else {
                block();
            }
        }
    }
}
