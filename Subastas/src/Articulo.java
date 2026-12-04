public class Articulo {
    private int id;
    private String nombre;
    private String descripcion;
    private double precioInicial;
    private double precioActual;
    private boolean vendido;

    public Articulo(int id, String nombre, String descripcion, double precioInicial) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioInicial = precioInicial;
        this.precioActual = precioInicial;
        this.vendido = false;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPrecioInicial() {
        return precioInicial;
    }

    public double getPrecioActual() {
        return precioActual;
    }

    public boolean isVendido() {
        return vendido;
    }

    public void setPrecioActual(double precioActual) {
        this.precioActual = precioActual;
    }

    public void setVendido(boolean vendido) {
        this.vendido = vendido;
    }
}