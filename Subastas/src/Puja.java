
public class Puja {
    private String usuario;
    private int idArticulo;
    private double importe;

    public Puja(String usuario, int idArticulo, double importe) {
        this.usuario = usuario;
        this.idArticulo = idArticulo;
        this.importe = importe;
    }

    public String getUsuario() {
        return usuario;
    }

    public int getIdArticulo() {
        return idArticulo;
    }

    public double getImporte() {
        return importe;
    }
}
