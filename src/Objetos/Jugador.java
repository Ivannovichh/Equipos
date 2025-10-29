package Objetos;

public class Jugador {
    private String nombre;
    private int dorsal;
    private String demarcacion;
    private String nacimiento;

    // Constructor para inicializar los datos del jugador
    public Jugador(String nombre, int dorsal, String demarcacion, String nacimiento) {
        this.nombre = nombre;
        this.dorsal = dorsal;
        this.demarcacion = demarcacion;
        this.nacimiento = nacimiento;
    }

    // Getters para acceder a los datos del jugador
    public String getNombre() {
        return nombre;
    }

    public int getDorsal() {
        return dorsal;
    }

    public String getDemarcacion() {
        return demarcacion;
    }

    public String getNacimiento() {
        return nacimiento;
    }

    // Setters para actualizar los datos del jugador
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDorsal(int dorsal) {
        this.dorsal = dorsal;
    }

    public void setDemarcacion(String demarcacion) {
        this.demarcacion = demarcacion;
    }

    public void setNacimiento(String nacimiento) {
        this.nacimiento = nacimiento;
    }

    // Método toString para mostrar la información del jugador de forma legible
    @Override
    public String toString() {
        return "Jugador{" +
                "nombre='" + nombre + '\'' +
                ", dorsal=" + dorsal +
                ", demarcacion='" + demarcacion + '\'' +
                ", nacimiento='" + nacimiento + '\'' +
                '}';
    }
}
