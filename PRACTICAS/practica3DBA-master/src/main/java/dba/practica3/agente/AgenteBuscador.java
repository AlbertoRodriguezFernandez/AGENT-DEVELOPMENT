package dba.practica3.agente;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.Behaviour;
import jade.lang.acl.ACLMessage;

import dba.practica3.visualizacion.VisualizadorManager;
import dba.practica3.visualizacion.VisualizadorMapa;
import javax.swing.SwingUtilities;


/**
 * Agente encargado de la misión
 *
 * Negocia con Santa Claus para obtener un código secreto
 * Establece canal con Rudolph usando el código
 * Solicita las coordenadas de los renos a Rudolph y se desplaza hasta ellas
 * Informa a Santa del progreso usando al Elfo Traductor
 * Solicita la ubicación final de Santa y desplazarse hasta ella para cerrar la misión
 *
 * La comunicación se realiza mediante mensajes ACL a través de JADE
 */

public class AgenteBuscador extends Agent {
    // Controla estados del protocolo
    private int step = 0;
    // Negociación con Santa (PROPOSE -> ACCEPT/REJECT)
    private String conversationId;
    // Código entregado por Santa, se reutiliza como conversation-id con Rudolph
    private String secretCode;

    /**
     * Inicializa el agente y registra el comportamiento principal
     */
    protected void setup() {
        System.out.println("Agente Buscador " + getAID().getName() + " está listo.");
        addBehaviour(new BusquedaBehaviour());
    }

    /**
     * Comportamiento principal
     *
     * (variable {@code step})
     * 0-1 negociación con Santa
     * 2-3 canal con Rudolph
     * 4 rescate de renos,
     * 5 retorno a Santa
     */
    private class BusquedaBehaviour extends Behaviour {
        // Indica si ha finalizado
        private boolean fin = false;
        private String rudolphConv = null;
        private int found = 0;
        // posición del agente para el visualizador
        // Empezar el agente en (99,99)
        private double agenteX = 99.0, agenteY = 99.0;
        private final int STEP_MS = 120; // ms por casilla (visible pero no lento)

        public void action() {
            // Aquí se coordina la misión
            switch (step) {

                // (PROPOSE) Enviar propuesta a través del Elfo
                case 0:
                    // Enviar PROPOSE al Elfo para que lo reenvíe a Santa
                    ACLMessage proposal = new ACLMessage(ACLMessage.PROPOSE);
                    proposal.addReceiver(new AID("elfo", AID.ISLOCALNAME));
                    proposal.setContent("Bro, quiero ser voluntario para la misión, En Plan");
                    conversationId = "negociacion-santa-" + System.currentTimeMillis();
                    proposal.setConversationId(conversationId);
                    send(proposal);
                    System.out.println("Agente Buscador: Propuesta enviada al Elfo para Santa Claus.");
                    step = 1;
                    break;

                // (ACCEPT_PROPOSAL/REJECT_PROPOSAL) Santa valida al agente y entrega código a través del Elfo
                case 1:
                    // Esperar respuesta de Santa a través del Elfo
                    ACLMessage reply = blockingReceive(getTemplate(conversationId));
                    if (reply != null) {
                        if (reply.getPerformative() == ACLMessage.ACCEPT_PROPOSAL) {
                            // Extraer el código del mensaje traducido "Bro, Aceptado código COMPI, En Plan"
                            String content = reply.getContent();
                            if (content.contains("código")) {
                                String[] parts = content.split("código");
                                if (parts.length > 1) {
                                    secretCode = parts[1].replace(",", "").replace("En Plan", "").trim();
                                }
                            }
                            System.out.println("Agente Buscador: Propuesta aceptada por Santa (vía Elfo). Código secreto: " + secretCode);
                            // Preparar canal con Rudolph usaremos el secretCode como conversationId
                            rudolphConv = secretCode;
                            step = 2;
                        } else if (reply.getPerformative() == ACLMessage.REJECT_PROPOSAL) {
                            System.out.println("Agente Buscador: Propuesta rechazada por Santa (vía Elfo). Misión abortada.");
                            fin = true;
                        }
                    }
                    break;

                // (REQUEST) Inicia canal seguro con Rudolph
                case 2:
                    // Iniciar canal seguro con Rudolph (INIT_SECURE)
                    System.out.println("Agente Buscador: Iniciando canal seguro con Rudolph.");
                    ACLMessage init = new ACLMessage(ACLMessage.REQUEST);
                    init.addReceiver(new AID("rudolph", AID.ISLOCALNAME));
                    init.setContent("INIT_SECURE");
                    init.setConversationId(rudolphConv);
                    send(init);
                    step = 3;
                    break;

                // (AGREE/REFUSE) Confirmación del canal seguro por parte de Rudolph
                case 3:
                    // Esperar AGREE/REFUSE de Rudolph
                    // Esperar respuesta de Rudolph con reintentos para no bloquear indefinidamente
                    ACLMessage rReply = null;
                    int tries = 0;
                    while (tries < 20 && rReply == null) {
                        rReply = receive(getTemplate(rudolphConv));
                        if (rReply == null) {
                            tries++;
                            try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                        }
                    }
                    if (rReply != null) {
                        if (rReply.getPerformative() == ACLMessage.AGREE) {
                            System.out.println("Agente Buscador: Rudolph aceptó canal seguro.");
                            step = 4;
                        } else {
                            System.out.println("Agente Buscador: Rudolph rechazó el canal seguro. Abortando.");
                            fin = true;
                        }
                    } else {
                        System.out.println("Agente Buscador: No recibí confirmación de Rudolph para el canal seguro, abortando.");
                        fin = true;
                    }
                    break;

                // (REQUEST/INFORM) Bucle para pedir coordenadas de renos, moverse y hablar a Santa
                case 4:
                    // Bucle para solicitar 8 renos
                    if (found < 8) {
                        System.out.println("Agente Buscador: Solicitando coordenadas del reno #" + (found + 1));
                        ACLMessage req = new ACLMessage(ACLMessage.REQUEST);
                        req.addReceiver(new AID("rudolph", AID.ISLOCALNAME));
                        req.setContent("GET_RENO");
                        req.setConversationId(rudolphConv);
                        send(req);

                        // Esperar respuesta de Rudolph con reintentos (no bloquear indefinidamente)
                        ACLMessage resp = null;
                        int rtries = 0;
                        while (rtries < 30 && resp == null) {
                            resp = receive(getTemplate(rudolphConv));
                            if (resp == null) {
                                rtries++;
                                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                            }
                        }
                        if (resp != null && resp.getPerformative() == ACLMessage.INFORM) {
                            String content = resp.getContent();
                            if ("NO_MORE".equals(content)) {
                                System.out.println("Agente Buscador: Rudolph informa que no quedan renos.");
                                step = 5; // ir a final
                                break;
                            }

                            // Parse coordenadas
                            String[] parts = content.split(",");
                            int x = 0, y = 0;
                            try {
                                x = Integer.parseInt(parts[0].trim());
                                y = Integer.parseInt(parts[1].trim());
                            } catch (Exception e) {
                                System.out.println("Agente Buscador: Coordenadas inválidas recibidas: " + content);
                                // intentar siguiente más tarde
                                return;
                            }

                            // Asegurar posición inicial válida: si está fuera de rango o en un obstáculo, buscar la primera celda libre
                            if (agenteX < 0 || agenteY < 0 || !isCellFree((int)Math.round(agenteX), (int)Math.round(agenteY))) {
                                int[] inicio = findInitialFreeCell();
                                agenteX = inicio[0]; agenteY = inicio[1];
                            }

                            // Actualizar visor: objetivo actual y renos restantes
                            updateVisor(agenteX, agenteY, x, y, found);
                            sleep(200); // pequeña pausa para ver objetivo

                            // Movimiento casilla a casilla con ruta BFS (evita bucles en paredes)
                            System.out.println("Agente Buscador: Moviéndome a (" + x + "," + y + ")...");
                            boolean reached = animateMove((int)Math.round(agenteX), (int)Math.round(agenteY), x, y);
                            if (reached) {
                                System.out.println("Agente Buscador: Llegado a (" + x + "," + y + ").");
                            } else {
                                System.out.println("Agente Buscador: Objetivo inalcanzable, se continúa con el siguiente reno para evitar bucles.");
                            }
                            found++;

                            // Actualizar visor con nueva posición y renos restantes
                            updateVisor(agenteX, agenteY, -1, -1, found);

                            // Reportar a Santa vía elfo traductor (patrón Proxy)
                            String trConv = "traduccion-reporte-" + System.currentTimeMillis();
                            ACLMessage toElfo = new ACLMessage(ACLMessage.INFORM);
                            toElfo.addReceiver(new AID("elfo", AID.ISLOCALNAME));
                            toElfo.setContent("Bro, Reno #" + found + " encontrado, En Plan");
                            toElfo.setConversationId(trConv);
                            send(toElfo);
                            System.out.println("Agente Buscador: Enviando reporte al Elfo para Santa.");

                            // Esperar confirmación de Santa a través del Elfo
                            ACLMessage santaResp = blockingReceive(getTemplate(trConv));
                            if (santaResp != null) {
                                System.out.println("Agente Buscador: Santa confirmó a través del Elfo: " + santaResp.getContent());
                            }

                            sleep(300); // pausa entre iteraciones para ser visible

                        } else {
                            // No respuesta tras reintentos -> abortar misión
                            System.out.println("Agente Buscador: No recibí respuesta de Rudolph tras varios intentos. Abortando misión.");
                            fin = true;
                            break;
                        }
                    } else {
                        step = 5;
                    }
                    break;

                // (REQUEST/INFORM) Pedir ubicación de Santa a través del Elfo
                case 5:
                    // Solicitar ubicación de Santa vía Elfo
                    System.out.println("Agente Buscador: Solicitando ubicación de Santa a través del Elfo.");
                    String locConv = "where-santa-" + System.currentTimeMillis();
                    ACLMessage locReq = new ACLMessage(ACLMessage.REQUEST);
                    locReq.addReceiver(new AID("elfo", AID.ISLOCALNAME));
                    locReq.setContent("Bro, dónde estás Santa, En Plan");
                    locReq.setConversationId(locConv);
                    send(locReq);

                    ACLMessage locResp = blockingReceive(getTemplate(locConv));
                    int sx = 0, sy = 0;
                    if (locResp != null && locResp.getPerformative() == ACLMessage.INFORM) {
                        String c = locResp.getContent();
                        try {
                            // Extraer coordenadas del mensaje traducido "Bro, estoy en 0,0, En Plan"
                            if (c.contains("estoy en")) {
                                String coords = c.split("estoy en")[1].replace(",", " ").replace("En Plan", "").trim();
                                String[] p = coords.split("\\s+");
                                sx = Integer.parseInt(p[0].trim());
                                sy = Integer.parseInt(p[1].trim());
                            } else {
                                String[] p = c.split(",");
                                sx = Integer.parseInt(p[0].trim());
                                sy = Integer.parseInt(p[1].trim());
                            }
                        } catch (Exception e) {
                            System.out.println("Agente Buscador: Respuesta de Santa inválida: " + c);
                        }
                    } else {
                        System.out.println("Agente Buscador: No obtuve ubicación de Santa, usando (0,0) por defecto.");
                    }

                    // Mostrar objetivo Santa y actualizar visor
                    // Asegurar que el agente esté en una celda libre antes de moverse hacia Santa
                    if (agenteX < 0 || agenteY < 0 || !isCellFree((int)Math.round(agenteX), (int)Math.round(agenteY))) {
                        int[] inicio = findInitialFreeCell();
                        agenteX = inicio[0]; agenteY = inicio[1];
                    }
                    updateVisor(agenteX, agenteY, sx, sy, found);
                    sleep(400);

                    System.out.println("Agente Buscador: Moviéndome a Santa en (" + sx + "," + sy + ")...");
                    // Mover con BFS
                    if (agenteX < 0 || agenteY < 0) {
                        int[] inicio = findInitialFreeCell();
                        agenteX = inicio[0]; agenteY = inicio[1];
                    }
                    boolean reachedSanta = animateMove((int)Math.round(agenteX), (int)Math.round(agenteY), sx, sy);
                    if (reachedSanta) {
                        System.out.println("Agente Buscador: Llegado a Santa.");
                    } else {
                        System.out.println("Agente Buscador: No se pudo alcanzar a Santa directamente, finalizando sin bucles.");
                    }

                    // Actualizar visor final
                    updateVisor(agenteX, agenteY, -1, -1, found);

                    // Enviar mensaje final a través del Elfo (patrón Proxy)
                    String finalConv = "traduccion-final-" + System.currentTimeMillis();
                    ACLMessage finalElfo = new ACLMessage(ACLMessage.INFORM);
                    finalElfo.addReceiver(new AID("elfo", AID.ISLOCALNAME));
                    finalElfo.setContent("Bro, Misión cumplida, En Plan");
                    finalElfo.setConversationId(finalConv);
                    send(finalElfo);
                    System.out.println("Agente Buscador: Enviando confirmación final al Elfo para Santa.");

                    // Esperar respuesta de Santa a través del Elfo
                    ACLMessage santaReply = blockingReceive(getTemplate(finalConv));
                    if (santaReply != null) {
                        System.out.println("Agente Buscador: Santa respondió a través del Elfo: " + santaReply.getContent());
                    } else {
                        System.out.println("Agente Buscador: No recibí confirmación final de Santa.");
                    }

                    fin = true;
                    break;
            }
        }

        /**
         * Indica a JADE si el comportamiento ha finalizado
         * @return true si la misión termina (éxito o aborto), false en caso contrario
         */
        public boolean done() {
            return fin;
        }

        /**
         * Para filtrar mensajes por conversation-id
         * @param convId identificador de conversación.
         * @return template que solo acepta mensajes con ese conversation-id
         */
        private jade.lang.acl.MessageTemplate getTemplate(String convId) {
            return jade.lang.acl.MessageTemplate.MatchConversationId(convId);
        }

        /**
         * Actualiza el visualizador del mapa
         *
         * @param agX posición X actual del agente
         * @param agY posición Y actual del agente
         * @param objX posición X del objetivo actual
         * @param objY posición Y del objetivo actual
         * @param foundCount renos ya gestionados
         */
        private void updateVisor(double agX, double agY, int objX, int objY, int foundCount) {
            VisualizadorMapa visor = VisualizadorManager.getVisor();
            if (visor == null) return;
            java.util.List<int[]> rem = VisualizadorManager.getRemainingRenos(foundCount);
            int[] santa = VisualizadorManager.getSantaPos();
            SwingUtilities.invokeLater(() -> {
                try {
                    // visor acepta coordenadas fraccionales
                    visor.actualizar(agX, agY, objX, objY, rem, santa);
                } catch (Exception e) {
                    // No interrumpir la ejecución por el visor
                    System.err.println("Error actualizando visor: " + e.getMessage());
                }
            });
        }

        /**
         * Comprueba si una celda es transitable
         * @param x coordenada X
         * @param y coordenada Y
         * @return true si la celda es libre, false si es obstáculo o está fuera del mapa
         */
        private boolean isCellFree(int x, int y) {
            char[][] mapa = VisualizadorManager.getMapa();
            if (mapa == null) return false;
            if (y < 0 || y >= mapa.length || x < 0 || x >= mapa[0].length) return false;
            return !VisualizadorManager.isObstacle(x, y);
        }

        /**
         * Busca una celda libre inicial para evitar empezar dentro de un obstáculo
         * @return coordenadas {x, y} de una celda libre
         */
        private int[] findInitialFreeCell() {
            char[][] mapa = VisualizadorManager.getMapa();
            if (mapa == null) return new int[]{0, 0};
            for (int yy = 0; yy < mapa.length; yy++) {
                for (int xx = 0; xx < mapa[0].length; xx++) {
                    if (!VisualizadorManager.isObstacle(xx, yy)) return new int[]{xx, yy};
                }
            }
            return new int[]{0, 0};
        }

        /**
         * Mueve el agente casilla a casilla desde un origen hasta un destino utilizando una ruta BFS
         *
         * @param fromX origen X
         * @param fromY origen Y
         * @param toX destino X
         * @param toY destino Y
         * @return true si se alcanza exactamente el destino; false si no hay ruta exacta
         */
        private boolean animateMove(int fromX, int fromY, int toX, int toY) {
            // Validar punto de partida
            if (!isCellFree(fromX, fromY)) {
                int[] inicio = findInitialFreeCell();
                fromX = inicio[0]; fromY = inicio[1];
            }
            // Si ya estamos
            if (fromX == toX && fromY == toY) {
                agenteX = toX; agenteY = toY;
                updateVisor(agenteX, agenteY, -1, -1, found);
                return true;
            }

            java.util.List<int[]> path = bfsPath(fromX, fromY, toX, toY);
            if (path == null || path.isEmpty()) {
                // No hay ruta alcanzable
                System.out.println("Agente Buscador: Sin ruta a (" + toX + "," + toY + ")");
                return false;
            }

            int lastX = fromX, lastY = fromY;
            for (int i = 0; i < path.size(); i++) {
                int[] stepCell = path.get(i);
                lastX = stepCell[0];
                lastY = stepCell[1];
                agenteX = lastX;
                agenteY = lastY;
                updateVisor(agenteX, agenteY, toX, toY, found);
                sleep(STEP_MS);
            }

            // Colocar exactamente en destino si el último coincide
            boolean success = (lastX == toX && lastY == toY);
            if (!success) {
                // Llegó al mejor punto alcanzable más cercano al objetivo (para no quedarse bloqueado)
                System.out.println("Agente Buscador: Me acerqué lo máximo posible a (" + toX + "," + toY + ") en (" + lastX + "," + lastY + ")");
            }
            updateVisor(agenteX, agenteY, -1, -1, found);
            return success;
        }

        /**
         * Calcula una ruta BFS en 4 direcciones evitando obstáculos
         * Si el objetivo no es alcanzable, devuelve una ruta hacia la celda visitada más cercana al objetivo
         *
         * @param sx inicio X
         * @param sy inicio Y
         * @param tx objetivo X
         * @param ty objetivo Y
         * @return lista de celdas {x,y} a recorrer
         */
        private java.util.List<int[]> bfsPath(int sx, int sy, int tx, int ty) {
            char[][] mapa = VisualizadorManager.getMapa();
            if (mapa == null) return java.util.Collections.emptyList();
            int rows = mapa.length;
            int cols = mapa[0].length;

            if (sx < 0 || sy < 0 || sx >= cols || sy >= rows) return java.util.Collections.emptyList();

            // Si el destino no es libre, intentamos aproximarnos
            boolean targetFree = isCellFree(tx, ty);
            int[][] prevX = new int[rows][cols];
            int[][] prevY = new int[rows][cols];
            for (int r = 0; r < rows; r++) {
                java.util.Arrays.fill(prevX[r], -1);
                java.util.Arrays.fill(prevY[r], -1);
            }
            boolean[][] seen = new boolean[rows][cols];

            java.util.ArrayDeque<int[]> q = new java.util.ArrayDeque<>();
            q.add(new int[]{sx, sy});
            seen[sy][sx] = true;

            int[][] dirs = new int[][]{{1,0},{-1,0},{0,1},{0,-1}};
            boolean reached = false;
            while (!q.isEmpty()) {
                int[] p = q.poll();
                int px = p[0], py = p[1];
                if (targetFree && px == tx && py == ty) { reached = true; break; }
                for (int[] d : dirs) {
                    int nx = px + d[0];
                    int ny = py + d[1];
                    if (nx >= 0 && nx < cols && ny >= 0 && ny < rows && !seen[ny][nx] && isCellFree(nx, ny)) {
                        seen[ny][nx] = true;
                        prevX[ny][nx] = px;
                        prevY[ny][nx] = py;
                        q.add(new int[]{nx, ny});
                    }
                }
            }

            int endX = tx, endY = ty;
            if (!reached) {
                // Elegir el visitado más cercano al objetivo para evitar bucles
                double best = Double.MAX_VALUE;
                int bx = -1, by = -1;
                for (int y = 0; y < rows; y++) {
                    for (int x = 0; x < cols; x++) {
                        if (seen[y][x]) {
                            double dist = Math.hypot(tx - x, ty - y);
                            if (dist < best) { best = dist; bx = x; by = y; }
                        }
                    }
                }
                if (bx == -1) return java.util.Collections.emptyList();
                endX = bx; endY = by;
            }

            // Reconstruir ruta desde endX,endY hasta sx,sy
            java.util.LinkedList<int[]> path = new java.util.LinkedList<>();
            int cx = endX, cy = endY;
            while (!(cx == sx && cy == sy)) {
                path.addFirst(new int[]{cx, cy});
                int pcx = prevX[cy][cx];
                int pcy = prevY[cy][cx];
                if (pcx == -1 && pcy == -1) break; // seguridad
                cx = pcx; cy = pcy;
            }
            return path;
        }

        /**
         * Pausa auxiliar
         * @param ms milisegundos a dormir
         */
        private void sleep(long ms) {
            try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
        }
    }
}
