package AnalizadorLexico;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public class Compilador implements CatanParserConstants {

    public static void main(String[] args) throws Exception {
        File archivo = null;
        boolean mostrarTokens = true;
        for (String a : args) {
            if (a.equals("--sin-tokens")) mostrarTokens = false;
            else archivo = new File(a);
        }
        if (archivo == null) archivo = elegirArchivo();
        if (archivo == null) {
            System.out.println("No se selecciono ningun archivo.");
            return;
        }

        System.out.println("===== Compilador CatanLang =====");
        System.out.println("Archivo: " + archivo.getName() + "\n");


        System.out.println("[1] ANALISIS LEXICO");
        int nTokens = 0;
        CatanParserTokenManager tm = new CatanParserTokenManager(new SimpleCharStream(abrir(archivo)));
        if (mostrarTokens) {
            System.out.printf("  %-5s %-4s %-22s %-4s %s%n", "Lin", "Col", "Lexema", "Kind", "Componente lexico");
        }
        for (Token t = tm.getNextToken(); t.kind != EOF; t = tm.getNextToken()) {
            nTokens++;
            if (mostrarTokens)
                System.out.printf("  %-5d %-4d %-22s %-4d %s%n", t.beginLine, t.beginColumn,
                        t.image, t.kind, AnalisisLexico.categoria(t.kind));
        }
        System.out.println("  Tokens reconocidos: " + nTokens
                + " | Errores lexicos: " + tm.erroresLexicos.size() + "\n");

 
        CatanParser parser = new CatanParser(abrir(archivo));
        parser.Programa();

        List<ErrorCompilacion> todos = new ArrayList<ErrorCompilacion>(parser.token_source.erroresLexicos);
        todos.addAll(parser.errores);
        Collections.sort(todos);

        int lex = 0, sin = 0, sem = 0, adv = 0;
        for (ErrorCompilacion e : todos) {
            if (e.fase.equals("Lexico")) lex++;
            else if (e.fase.equals("Sintactico")) sin++;
            else if (e.fase.equals("Semantico")) sem++;
            else adv++;
        }

        System.out.println("[2] ANALISIS SINTACTICO");
        System.out.println(sin == 0 ? "  La estructura del programa es correcta.\n"
                                    : "  Se encontraron " + sin + " error(es) sintactico(s).\n");

        System.out.println("[3] ANALISIS SEMANTICO");
        System.out.println("  Tabla de simbolos:");
        System.out.printf("  %-12s %-8s %-17s %-22s %-5s %s%n", "Nombre", "Tipo", "Categoria", "Ambito", "Linea", "Usos");
        for (Simbolo s : parser.tabla.todos)
            System.out.printf("  %-12s %-8s %-17s %-22s %-5d %d%n", s.nombre, s.tipo, s.categoria, s.ambito, s.linea, s.usos);
        System.out.println(sem == 0 ? "  Sin errores semanticos.\n"
                                    : "  Se encontraron " + sem + " error(es) semantico(s).\n");

        if (!todos.isEmpty()) {
            System.out.println("ERRORES Y ADVERTENCIAS");
            System.out.printf("  %-11s %-6s %-9s %s%n", "Fase", "Codigo", "Posicion", "Descripcion");
            for (ErrorCompilacion e : todos) System.out.println("  " + e);
            System.out.println();
        }

        System.out.printf("RESUMEN: %d lexico(s), %d sintactico(s), %d semantico(s), %d advertencia(s)%n",
                lex, sin, sem, adv);
        System.out.println(lex + sin + sem == 0 ? "Compilacion exitosa." : "Compilacion con errores.");
    }

    static Reader abrir(File f) throws IOException {
        return new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8);
    }

    static File elegirArchivo() {
        JFileChooser selector = new JFileChooser(new File("."));
        selector.setDialogTitle("Selecciona un programa CatanLang");
        selector.setFileFilter(new FileNameExtensionFilter("Programas CatanLang (*.catan, *.txt)", "catan", "txt"));
        return selector.showOpenDialog(null) == JFileChooser.APPROVE_OPTION ? selector.getSelectedFile() : null;
    }
}
