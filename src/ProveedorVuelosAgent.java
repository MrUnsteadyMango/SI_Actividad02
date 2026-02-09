import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;

import java.util.ArrayList;
import java.util.List;

public class ProveedorVuelosAgent extends Agent {

    private List<OfertaVuelo> catalogo = new ArrayList<>();

    protected void setup() {
        System.out.println("Proveedor de Vuelos disponible (" + getLocalName() + ")");

        // Registrar en páginas amarillas
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("proveedor-vuelos");
        sd.setName("Proveedor de Vuelos");
        dfd.addServices(sd);
        try {
            DFService.register(this, dfd);
            System.out.println(getLocalName() + " registrado en DF como proveedor-vuelos");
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

                    // Suponemos que el contenido incluye el destino y presupuesto
                    // Ejemplo simple: "Ofertas para Madrid presupuesto 5000"
                    if (content.contains("Ofertas para")) {
                        String destinoSolicitado = extraerDestino(content); // ej "Madrid"
                        double presupuestoTotal = extraerPresupuesto(content); // ej 5000

                        // Filtrar ofertas relevantes
                        List<OfertaVuelo> ofertasFiltradas = filtrarOfertas(destinoSolicitado, presupuestoTotal);

                        ACLMessage reply = msg.createReply();
                        if (!ofertasFiltradas.isEmpty()) {
                            reply.setPerformative(ACLMessage.INFORM);
                            StringBuilder respuesta = new StringBuilder("Ofertas para " + destinoSolicitado + ":\n");
                            for (OfertaVuelo o : ofertasFiltradas) {
                                respuesta.append("- ").append(o.toString()).append("\n");
                            }
                            reply.setContent(respuesta.toString());
                        } else {
                            reply.setPerformative(ACLMessage.REFUSE);
                            reply.setContent("No tengo vuelos disponibles para " + destinoSolicitado + " dentro del presupuesto.");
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
    catalogo.add(new OfertaVuelo("Cusco", "Directo", 850, "1h 20m", "Clase económica"));
    catalogo.add(new OfertaVuelo("Cusco", "Con escala Lima", 620, "4h 30m", "Más barato, pero más tiempo"));
    catalogo.add(new OfertaVuelo("Cusco", "Business", 1450, "1h 20m", "Asiento amplio, comida incluida"));
    catalogo.add(new OfertaVuelo("Arequipa", "Directo", 480, "1h 40m", "Económica"));
    catalogo.add(new OfertaVuelo("Arequipa", "Nocturno", 410, "1h 45m", "Vuelo de madrugada (más barato)"));
    catalogo.add(new OfertaVuelo("Trujillo", "Directo", 520, "1h 10m", "Económica"));
    catalogo.add(new OfertaVuelo("Lima → Miami", "Directo internacional", 2800, "5h 40m", "Económica + equipaje 23 kg"));
    catalogo.add(new OfertaVuelo("Lima → Madrid", "Con escala Bogotá", 3900, "14h", "Mejor precio, pero larga escala"));
    catalogo.add(new OfertaVuelo("Madrid", "Con escala", 4200, "12h 30m", "Económica - Iberia + LATAM"));
    catalogo.add(new OfertaVuelo("Madrid", "Directo", 5800, "11h 15m", "Mejor horario - Air Europa"));
}

    private List<OfertaVuelo> filtrarOfertas(String destino, double presupuestoTotal) {
        List<OfertaVuelo> filtradas = new ArrayList<>();
        double presupuestoMaxVuelo = presupuestoTotal * 0.6; // Ej: 60% para vuelo, 40% para hotel

        for (OfertaVuelo oferta : catalogo) {
            if (oferta.getDestino().equalsIgnoreCase(destino) && oferta.getPrecio() <= presupuestoMaxVuelo) {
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
        // Simple: busca número después de "presupuesto"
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
        System.out.println("ProveedorVuelos terminado");
    }
}