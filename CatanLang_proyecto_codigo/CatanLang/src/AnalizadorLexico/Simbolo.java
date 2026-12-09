package AnalizadorLexico;

public class Simbolo {
    public final String nombre;
    public final String tipo; // paja, piedra, madera, arcilla, oveja
    public final String categoria; // variable, constante, control de turno
    public final String ambito; // Programa, ladron
    public final int linea; // línea de declaración
    public boolean inicializada;
    public int usos = 0;
    public boolean advertida = false;

    public Simbolo(String nombre, String tipo, String categoria, String ambito, int linea, boolean inicializada) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.categoria = categoria;
        this.ambito = ambito;
        this.linea = linea;
        this.inicializada = inicializada;
    }
}
