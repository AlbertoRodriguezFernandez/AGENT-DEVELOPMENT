package dba.practica3.agente;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import dba.practica3.visualizacion.VisualizadorManager;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Agente Rudolph
 *
 * Mantiene la lista de coordenadas de los renos y las proporciona al agente buscador
 * Antes de entregar coordenadas, exige un canal seguro, debe usar como
 * conversation-id el código secreto compartido con Santa
 *
 * Protocolo
 *  REQUEST INIT_SECURE, AGREE si el conversation-id es válido, o REFUSE en caso contrario
 *  REQUEST GET_RENO, INFORM con x,y del siguiente reno o NO_MORE si ya no quedan
 */

public class AgenteRudolph extends Agent {
    // Lista fija de 8 renos (x,y) para mapa con obstáculos
    private static final int[][] RENOS_CON_OBSTACULOS = new int[][]{
            {11, 12}, {19, 41}, {41, 60}, {52, 33}, {63, 34}, {66, 56}, {92, 74}, {95, 10}
    };

    // Lista fija de 8 renos (x,y) para mapa sin obstáculos
    private static final int[][] RENOS_SIN_OBSTACULOS = new int[][]{
            {5, 7}, {11, 71}, {23, 39}, {42, 61}, {46, 17}, {59, 39}, {86, 84}, {90, 4}
    };

    // Matriz de renos efectiva que se usará durante la ejecución
    private int[][] renos;
    private int nextIndex = 0;

    /**
     * Inicializa Rudolph y registra el comportamiento cíclico que atiende peticiones del buscador
     */
    protected void setup() {
        System.out.println("Agente Rudolph " + getAID().getName() + " está listo.");

        // Leer argumento opcional: si se pasa un Boolean, indica si el mapa es con obstáculos
        boolean conObstaculos = false; // por defecto, sin obstáculos
        Object[] args = getArguments();
        if (args != null && args.length > 0 && args[0] instanceof Boolean) {
            conObstaculos = ((Boolean) args[0]).booleanValue();
        }

        // Seleccionar conjunto de renos acorde al tipo de mapa (y al usado por VisualizadorManager)
        if (conObstaculos) {
            renos = RENOS_CON_OBSTACULOS;
            System.out.println("Rudolph: usando coordenadas de renos para MAPA CON OBSTÁCULOS.");
        } else {
            renos = RENOS_SIN_OBSTACULOS;
            System.out.println("Rudolph: usando coordenadas de renos para MAPA SIN OBSTÁCULOS.");
        }

        addBehaviour(new RudolphBehaviour());
    }

    /**
     * Comportamiento cíclico que atiende peticiones del buscador
     *
     * La validación del canal se basa en el conversation-id: solo se responden solicitudes si
     * coincide con el secreto compartido
     */
    private class RudolphBehaviour extends CyclicBehaviour {
        public void action() {
            ACLMessage msg = myAgent.receive();
            if (msg == null) {
                block();
                return;
            }

            // Debug: mostrar información del mensaje recibido para trazar problemas de conversación
            try {
                System.out.println("Rudolph: recibido performative=" + msg.getPerformative() + " from=" + msg.getSender().getName() + " conv=" + msg.getConversationId() + " content=" + msg.getContent());
            } catch (Exception ignored) {}

            String conv = msg.getConversationId();
            ACLMessage reply = msg.createReply();

            if (msg.getPerformative() == ACLMessage.REQUEST) {
                String content = msg.getContent();

                // Inicio del canal seguro: validar contra el secreto compartido de Santa
                if ("INIT_SECURE".equals(content)) {
                    if (AgenteSantaClaus.SHARED_SECRET.equals(conv)) {
                        reply.setPerformative(ACLMessage.AGREE);
                        reply.setContent("AGREE");
                    } else {
                        reply.setPerformative(ACLMessage.REFUSE);
                        reply.setContent("INVALID_CODE");
                    }
                    myAgent.send(reply);
                    return;
                }

                // Petición para obtener el siguiente reno: requiere también el secreto
                if (content != null && content.startsWith("GET_RENO")) {
                    if (!AgenteSantaClaus.SHARED_SECRET.equals(conv)) {
                        reply.setPerformative(ACLMessage.REFUSE);
                        reply.setContent("INVALID_CODE");
                        System.out.println("Rudolph: enviando REFUSE (INVALID_CODE) conv=" + conv);
                        myAgent.send(reply);
                        return;
                    }

                    synchronized (renos) {
                        if (nextIndex < renos.length) {
                            int idx = nextIndex++;
                            int[] r = renos[idx];

                            // IMPORTANTE: las posiciones de los renos son fijas e inmutables.
                            // No modificamos el array `renos` aunque la celda original esté en un obstáculo.
                            // Devolveremos siempre la misma coordenada fija para ese reno.
                            try { dba.practica3.visualizacion.VisualizadorManager.updateRenoPosition(idx, r[0], r[1]); } catch (Exception ignored) {}

                            reply.setPerformative(ACLMessage.INFORM);
                            reply.setContent(r[0] + "," + r[1]);
                            System.out.println("Rudolph: enviando INFORM reno#" + idx + " content=" + reply.getContent() + " conv=" + reply.getConversationId());
                        } else {
                            // No quedan
                            reply.setPerformative(ACLMessage.INFORM);
                            reply.setContent("NO_MORE");
                            System.out.println("Rudolph: enviando INFORM NO_MORE conv=" + reply.getConversationId());
                        }
                    }
                    myAgent.send(reply);
                    return;
                }

                // Otros REQUEST
                reply.setPerformative(ACLMessage.NOT_UNDERSTOOD);
                reply.setContent("Unknown request");
                myAgent.send(reply);
                return;
            }

            // Responder a otros performatives si fuera necesario
            reply.setPerformative(ACLMessage.NOT_UNDERSTOOD);
            reply.setContent("Unsupported performative");
            myAgent.send(reply);
        }
    }

    // Busca la celda libre más cercana a (x,y) usando BFS en el mapa del VisualizadorManager
    private int[] findNearestFree(int x, int y) {
        char[][] mapa = VisualizadorManager.getMapa();
        if (mapa == null) return new int[]{x, y};
        int rows = mapa.length;
        int cols = mapa[0].length;
        // Si (x,y) está dentro de límites y no es obstáculo, devolverlo
        if (y >= 0 && y < rows && x >= 0 && x < cols && !VisualizadorManager.isObstacle(x, y)) {
            return new int[]{x, y};
        }
        // BFS
        boolean[][] seen = new boolean[rows][cols];
        Queue<int[]> q = new ArrayDeque<>();
        // arranque: si (x,y) fuera fuera de mapa, empezar en 0,0
        int sx = Math.max(0, Math.min(cols - 1, x));
        int sy = Math.max(0, Math.min(rows - 1, y));
        q.add(new int[]{sx, sy});
        seen[sy][sx] = true;
        int[][] dirs = new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};
        while (!q.isEmpty()) {
            int[] p = q.poll();
            int px = p[0], py = p[1];
            if (!VisualizadorManager.isObstacle(px, py)) {
                return new int[]{px, py};
            }
            for (int[] d : dirs) {
                int nx = px + d[0];
                int ny = py + d[1];
                if (nx >= 0 && nx < cols && ny >= 0 && ny < rows && !seen[ny][nx]) {
                    seen[ny][nx] = true;
                    q.add(new int[]{nx, ny});
                }
            }
        }
        // No se encontró, devolver original
        return new int[]{x, y};
    }
}
