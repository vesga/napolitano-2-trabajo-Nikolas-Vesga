package modelo;

public class Mesa {

    private int id;
    private int capacidad;
    private String estado;

    public Mesa() {}

    public Mesa(int id, int capacidad, String estado) {
        this.id = id;
        this.capacidad = capacidad;
        this.estado = estado;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "Mesa " + id + " (cap: " + capacidad + ") - " + estado;
    }
}
