import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;

import java.util.ArrayList;
import java.util.List;

public class ProveedorHotelesAgent extends Agent {

    private List<OfertaHotel> catalogo = new ArrayList<>();

    protected void setup() {
        System.out.println("Proveedor de Hoteles listo (" + getLocalName() + ")");

        // Registrar en páginas amarillas
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("proveedor-hoteles");
        sd.setName("Proveedor de Hoteles");
        dfd.addServices(sd);
        try {
            DFService.register(this, dfd);
            System.out.println(getLocalName() + " registrado en DF como proveedor-hoteles");
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }

        // Cargar las 8 opciones del catálogo
        cargarCatalogo();

        // Comportamiento para recibir solicitudes y responder
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    String content = msg.getContent();
                    System.out.println(getLocalName() + " recibió solicitud: " + content);

                    if (content.contains("Ofertas para")) {
                        String destinoSolicitado = extraerDestino(content);
                        double presupuestoTotal = extraerPresupuesto(content);

                        // Filtrar ofertas relevantes
                        List<OfertaHotel> ofertasFiltradas = filtrarOfertas(destinoSolicitado, presupuestoTotal);

                        ACLMessage reply = msg.createReply();
                        if (!ofertasFiltradas.isEmpty()) {
                            reply.setPerformative(ACLMessage.INFORM);
                            StringBuilder respuesta = new StringBuilder("Ofertas para " + destinoSolicitado + ":\n");
                            for (OfertaHotel o : ofertasFiltradas) {
                                respuesta.append("- ").append(o.toString()).append("\n");
                            }
                            reply.setContent(respuesta.toString());
                        } else {
                            reply.setPerformative(ACLMessage.REFUSE);
                            reply.setContent("No tengo hoteles disponibles para " + destinoSolicitado + " dentro del presupuesto.");
                        }
                        send(reply);
                    } else {
                        block();
                    }
                } else {
                    block();
                }
            }
        });
    }

    private void cargarCatalogo() {
    catalogo.add(new OfertaHotel("Cusco", "Hotel Plaza Kusco", 280, 3, "Desayuno incluido"));
    catalogo.add(new OfertaHotel("Cusco", "JW Marriott Cusco", 1100, 5, "Piscina y spa"));
    catalogo.add(new OfertaHotel("Cusco", "Hostal familiar", 140, 2, "Buena ubicación"));
    catalogo.add(new OfertaHotel("Arequipa", "Casa Andina Premium", 450, 5, "Centro histórico"));
    catalogo.add(new OfertaHotel("Arequipa", "Hotel Libertador", 380, 4, "Jardín"));
    catalogo.add(new OfertaHotel("Trujillo", "Costa del Sol Wyndham", 320, 4, "Cerca playa"));
    catalogo.add(new OfertaHotel("Lima (Miraflores)", "Pullman Lima", 650, 5, "Moderno"));
    catalogo.add(new OfertaHotel("Lima (Miraflores)", "Ibis Styles", 220, 3, "Económico"));
    catalogo.add(new OfertaHotel("Madrid", "Hotel NH Madrid", 380, 4, "Centro - desayuno incluido"));
    catalogo.add(new OfertaHotel("Madrid", "Ibis Madrid Centro", 180, 2, "Económico - buena ubicación"));
}

    private List<OfertaHotel> filtrarOfertas(String destino, double presupuestoTotal) {
        List<OfertaHotel> filtradas = new ArrayList<>();
        double presupuestoMaxHotel = presupuestoTotal * 0.4; // Ej: 40% para hotel

        for (OfertaHotel oferta : catalogo) {
            if (oferta.getDestino().contains(destino) && oferta.getPrecioPorNoche() * 10 <= presupuestoMaxHotel) { // 10 noches aprox
                filtradas.add(oferta);
            }
        }
        return filtradas;
    }

    private String extraerDestino(String content) {
    String lower = content.toLowerCase();
    if (lower.contains("madrid")) return "Madrid";
    if (lower.contains("cusco")) return "Cusco";
    if (lower.contains("arequipa")) return "Arequipa";
    if (lower.contains("trujillo")) return "Trujillo";
    if (lower.contains("lima")) return "Lima";
    return "Desconocido";
}

    private double extraerPresupuesto(String content) {
        try {
            String[] parts = content.split("presupuesto");
            if (parts.length > 1) {
                return Double.parseDouble(parts[1].trim().split(" ")[0]);
            }
        } catch (Exception e) {}
        return 5000; // default
    }

    protected void takeDown() {
        try {
            DFService.deregister(this);
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
        System.out.println("ProveedorHoteles terminado");
    }
}