package modelo;

public class Item {

    private int id;
    private int cuentaId;
    private int productoId;
    private String productoNombre;
    private int cantidad;
    private double precioUnit;
    private double subtotal;

    public Item() {}

    public Item(int id, int cuentaId, int productoId, String productoNombre, int cantidad, double precioUnit) {
        this.id = id;
        this.cuentaId = cuentaId;
        this.productoId = productoId;
        this.productoNombre = productoNombre;
        this.cantidad = cantidad;
        this.precioUnit = precioUnit;
        this.subtotal = precioUnit * cantidad;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCuentaId() { return cuentaId; }
    public void setCuentaId(int cuentaId) { this.cuentaId = cuentaId; }

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }

    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnit() { return precioUnit; }
    public void setPrecioUnit(double precioUnit) { this.precioUnit = precioUnit; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}
