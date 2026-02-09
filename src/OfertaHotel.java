import java.io.Serializable;

public class OfertaHotel implements Serializable {
    private String destino;
    private String nombreHotel;
    private double precioPorNoche;
    private int estrellas;
    private String caracteristicas;

    public OfertaHotel(String destino, String nombreHotel, double precioPorNoche, int estrellas, String caracteristicas) {
        this.destino = destino;
        this.nombreHotel = nombreHotel;
        this.precioPorNoche = precioPorNoche;
        this.estrellas = estrellas;
        this.caracteristicas = caracteristicas;
    }

    // Getters
    public String getDestino() { return destino; }
    public String getNombreHotel() { return nombreHotel; }
    public double getPrecioPorNoche() { return precioPorNoche; }
    public int getEstrellas() { return estrellas; }
    public String getCaracteristicas() { return caracteristicas; }

    @Override
    public String toString() {
        return nombreHotel + " (" + estrellas + " estrellas) | " + precioPorNoche + " soles/noche | " + caracteristicas;
    }
}