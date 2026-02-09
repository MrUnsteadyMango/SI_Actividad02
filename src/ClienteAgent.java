import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;

public class ClienteAgent extends Agent {

    private void log(String msg) {
        System.out.printf("%-12s -> %s%n", getLocalName(), msg);
    }

    protected void setup() {
        log("¡Cliente listo! Voy a pedir un viaje");

        // Envío de solicitud (una sola vez)
        addBehaviour(new OneShotBehaviour(this) {
            public void action() {
                try {
                    Thread.sleep(1500); // pequeña espera para que los proveedores se registren
                } catch (InterruptedException e) {
                    // ignorar
                }

                ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
                msg.addReceiver(new AID("Viajes", AID.ISLOCALNAME));
                msg.setContent("Ofertas para Madrid presupuesto 10000 soles");

                send(msg);
                log("Solicitud enviada -> " + msg.getContent());
            }
        });

        // Recepción de respuestas
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage respuesta = receive();
                if (respuesta == null) {
                    block();
                    return;
                }

                int perf = respuesta.getPerformative();

                if (perf == ACLMessage.INFORM) {
                    System.out.println("\n" + "=".repeat(70));
                    System.out.println("          PAQUETE DE VIAJE RECIBIDO - " + getLocalName());
                    System.out.println("=".repeat(70));
                    System.out.println(respuesta.getContent().trim());
                    System.out.println("=".repeat(70) + "\n");
                } 
                else if (perf == ACLMessage.FAILURE) {
                    System.out.println("\n" + "=".repeat(70));
                    System.out.println("          ERROR DEL AGENTE DE VIAJES");
                    System.out.println("=".repeat(70));
                    System.out.println("→ " + respuesta.getContent());
                    System.out.println("=".repeat(70) + "\n");
                } 
                else {
                    log("Mensaje inesperado recibido (" + perf + ")");
                }
            }
        });
    }

    protected void takeDown() {
        log("Cliente terminando...");
    }
}