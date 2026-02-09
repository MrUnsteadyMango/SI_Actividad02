import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;

public class AgenteViajes extends Agent {

    private ACLMessage respuestaVuelos = null;
    private ACLMessage respuestaHoteles = null;
    private String conversationIdActual = null;
    private AID clienteActual = null;

    protected void setup() {
        System.out.println("Agente de Viajes operativo: coordinando ofertas (" + getLocalName() + ")");
    
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                System.out.println(getLocalName() + " recibió de " + msg.getSender().getLocalName() + ": " + msg.getContent());

                int performative = msg.getPerformative();

                if (performative == ACLMessage.REQUEST) {
                    clienteActual = msg.getSender();
                    conversationIdActual = "VIAJE-" + System.currentTimeMillis();

                    ACLMessage solicitud = new ACLMessage(ACLMessage.REQUEST);
                    solicitud.setConversationId(conversationIdActual);
                    solicitud.setContent(msg.getContent());

                    try {
                        // Buscar proveedores de vuelos
                        DFAgentDescription template = new DFAgentDescription();
                        ServiceDescription sd = new ServiceDescription();
                        sd.setType("proveedor-vuelos");
                        template.addServices(sd);
                        DFAgentDescription[] resultsV = DFService.search(myAgent, template);
                        for (DFAgentDescription dfd : resultsV) {
                            solicitud.addReceiver(dfd.getName());
                            System.out.println("Proveedor de vuelos encontrado: " + dfd.getName().getLocalName());
                        }

                        // Buscar proveedores de hoteles
                        sd = new ServiceDescription();
                        sd.setType("proveedor-hoteles");
                        template = new DFAgentDescription();
                        template.addServices(sd);
                        DFAgentDescription[] resultsH = DFService.search(myAgent, template);
                        for (DFAgentDescription dfd : resultsH) {
                            solicitud.addReceiver(dfd.getName());
                            System.out.println("Proveedor de hoteles encontrado: " + dfd.getName().getLocalName());
                        }

                        if (solicitud.getAllReceiver().hasNext()) {
                            send(solicitud);
                            System.out.println(getLocalName() + " reenvió solicitud a proveedores encontrados");
                        } else {
                            System.out.println(getLocalName() + " No se encontraron proveedores");
                            ACLMessage reply = msg.createReply();
                            reply.setPerformative(ACLMessage.FAILURE);
                            reply.setContent("No hay proveedores disponibles en este momento");
                            send(reply);
                        }
                    } catch (FIPAException e) {
                        e.printStackTrace();
                    }

                    respuestaVuelos = null;
                    respuestaHoteles = null;

                } else if (performative == ACLMessage.INFORM || performative == ACLMessage.REFUSE) {
                    if (conversationIdActual != null && conversationIdActual.equals(msg.getConversationId())) {
                        String senderName = msg.getSender().getLocalName().toLowerCase();
                        System.out.println("Respuesta recibida de: " + senderName);

                        if (senderName.contains("vuelos")) {
                            respuestaVuelos = msg;
                        } else if (senderName.contains("hoteles")) {
                            respuestaHoteles = msg;
                        }

                        if (respuestaVuelos != null && respuestaHoteles != null) {
                            combinarYOfertar();
                            respuestaVuelos = null;
                            respuestaHoteles = null;
                            conversationIdActual = null;
                            clienteActual = null;
                        }
                    }
                }
            }
        });
    }

    private void combinarYOfertar() {
        StringBuilder recomendacion = new StringBuilder("Recomendación de viaje:\n\n");

        // Vuelos
        if (respuestaVuelos != null) {
            if (respuestaVuelos.getPerformative() == ACLMessage.INFORM) {
                recomendacion.append("VUELOS:\n").append(respuestaVuelos.getContent()).append("\n\n");
            } else {
                recomendacion.append("VUELOS: ").append(respuestaVuelos.getContent()).append("\n\n");
            }
        } else {
            recomendacion.append("VUELOS: No se recibió respuesta\n\n");
        }

        // Hoteles
        if (respuestaHoteles != null) {
            if (respuestaHoteles.getPerformative() == ACLMessage.INFORM) {
                recomendacion.append("HOTELES:\n").append(respuestaHoteles.getContent()).append("\n");
            } else {
                recomendacion.append("HOTELES: ").append(respuestaHoteles.getContent()).append("\n");
            }
        } else {
            recomendacion.append("HOTELES: No se recibió respuesta\n");
        }

        ACLMessage respuestaCliente = new ACLMessage(ACLMessage.INFORM);
        respuestaCliente.addReceiver(clienteActual);
        respuestaCliente.setContent(recomendacion.toString());
        send(respuestaCliente);

        System.out.println(getLocalName() + " envió recomendación combinada al cliente");
    }
}