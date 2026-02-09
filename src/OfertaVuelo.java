import java.io.Serializable;

public class OfertaVuelo implements Serializable {
    private String destino;
    private String tipoVuelo;
    private double precio;
    private String duracion;
    private String caracteristicas;

    public OfertaVuelo(String destino, String tipoVuelo, double precio, String duracion, String caracteristicas) {
        this.destino = destino;
        this.tipoVuelo = tipoVuelo;
        this.precio = precio;
        this.duracion = duracion;
        this.caracteristicas = caracteristicas;
    }

    // Getters
    public String getDestino() { return destino; }
    public String getTipoVuelo() { return tipoVuelo; }
    public double getPrecio() { return precio; }
    public String getDuracion() { return duracion; }
    public String getCaracteristicas() { return caracteristicas; }

    @Override
    public String toString() {
        return "Tipo: " + tipoVuelo + " | Precio: " + precio + " soles | Duración: " + duracion + " | " + caracteristicas;
    }
}