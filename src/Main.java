
import jade.core.Runtime;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;

public class Main {
    public static void main(String[] args) {
        // Configuración básica de JADE con GUI
        Runtime rt = Runtime.instance();
        Profile p = new ProfileImpl();
        p.setParameter(Profile.GUI, "true");  // Activa la GUI

        // Crea el contenedor principal
        AgentContainer mainContainer = rt.createMainContainer(p);

        try {
            // Crea los 4 agentes
            AgentController cliente = mainContainer.acceptNewAgent("Cliente1", new ClienteAgent());
            AgentController agenteViajes = mainContainer.acceptNewAgent("AgenteViajes", new AgenteViajes());
            AgentController vuelos = mainContainer.acceptNewAgent("ProveedorVuelos", new ProveedorVuelosAgent());
            AgentController hoteles = mainContainer.acceptNewAgent("ProveedorHoteles", new ProveedorHotelesAgent());

            // Inicia todos los agentes
            cliente.start();
            agenteViajes.start();
            vuelos.start();
            hoteles.start();

            System.out.println("¡Plataforma JADE iniciada con 4 agentes!");
        } catch (StaleProxyException e) {
            e.printStackTrace();
        }
    }
}