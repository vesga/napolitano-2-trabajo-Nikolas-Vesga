package modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Cuenta {

    private int id;
    private int mesaId;
    private int usuarioId;
    private LocalDateTime fechaApertura;
    private LocalDateTime fechaCierre;
    private boolean cerrada;
    private double subtotal;
    private double impuesto;
    private double total;
    private List<Item> items;

    public Cuenta() {
        this.items = new ArrayList<>();
    }

    public Cuenta(int id, int mesaId, int usuarioId) {
        this.id = id;
        this.mesaId = mesaId;
        this.usuarioId = usuarioId;
        this.fechaApertura = LocalDateTime.now();
        this.cerrada = false;
        this.items = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMesaId() { return mesaId; }
    public void setMesaId(int mesaId) { this.mesaId = mesaId; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public LocalDateTime getFechaApertura() { return fechaApertura; }
    public void setFechaApertura(LocalDateTime fechaApertura) { this.fechaApertura = fechaApertura; }

    public LocalDateTime getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(LocalDateTime fechaCierre) { this.fechaCierre = fechaCierre; }

    public boolean isCerrada() { return cerrada; }
    public void setCerrada(boolean cerrada) { this.cerrada = cerrada; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getImpuesto() { return impuesto; }
    public void setImpuesto(double impuesto) { this.impuesto = impuesto; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }

    public void calcularTotales(double tasaImpuesto) {
        this.subtotal = items.stream().mapToDouble(Item::getSubtotal).sum();
        this.impuesto = this.subtotal * tasaImpuesto;
        this.total = this.subtotal + this.impuesto;
    }
}
