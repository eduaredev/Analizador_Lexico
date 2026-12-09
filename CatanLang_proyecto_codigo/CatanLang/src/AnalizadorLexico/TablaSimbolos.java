package AnalizadorLexico;

import java.util.*;

public class TablaSimbolos {
    private final LinkedList<Map<String, Simbolo>> ambitos = new LinkedList<Map<String, Simbolo>>();
    private final LinkedList<String> nombres = new LinkedList<String>();

    public final List<Simbolo> todos = new ArrayList<Simbolo>();

    public TablaSimbolos() {
        abrirAmbito("Programa");
    }

    public void abrirAmbito(String nombre) {
        ambitos.push(new HashMap<String, Simbolo>());
        nombres.push(nombre);
    }

    public void cerrarAmbito() {
        if (ambitos.size() > 1) {
            ambitos.pop();
            nombres.pop();
        }
    }

    public Simbolo declarar(String nombre, String tipo, String categoria, int linea, boolean inicializada) {
        Map<String, Simbolo> actual = ambitos.peek();
        if (actual.containsKey(nombre))
            return null;
        Simbolo s = new Simbolo(nombre, tipo, categoria, nombres.peek(), linea, inicializada);
        actual.put(nombre, s);
        todos.add(s);
        return s;
    }

    public Simbolo buscar(String nombre) {
        for (Map<String, Simbolo> m : ambitos)
            if (m.containsKey(nombre))
                return m.get(nombre);
        return null;
    }
}
