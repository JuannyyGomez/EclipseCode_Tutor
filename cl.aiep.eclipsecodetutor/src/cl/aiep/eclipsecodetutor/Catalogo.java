package cl.aiep.eclipsecodetutor;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Catálogo de errores explicados en español. Cada entrada se activa si el mensaje del compilador coincide con su patrón. */
public final class Catalogo {
    private Catalogo() {}

    public static final class Entrada {
        public final String id, nombre, que, malo, bueno; public final List<String> pasos; final Pattern patron;
        Entrada(String id, String nombre, String regex, String que, List<String> pasos, String malo, String bueno) {
            this.id=id; this.nombre=nombre; this.patron=Pattern.compile(regex); this.que=que; this.pasos=pasos; this.malo=malo; this.bueno=bueno; }
        /** Rellena %1, %3, %5... con los grupos que encontró el patrón. */
        public String rellenar(String texto, Matcher m) {
            for (int i = 1; i <= m.groupCount(); i++) { String g = m.group(i); texto = texto.replace("%" + i, g == null ? "" : g); }
            return texto; }
    }

    public static final List<Entrada> ENTRADAS = List.of(
        new Entrada("E1", "Falta el punto y coma", "(?is)(syntax error|error de sintaxis).*(insert|inserte).*\";\"",
            "En Java, cada instrucción termina con un punto y coma (;), como el punto al final de una oración. Aquí falta uno, y por eso el programa no entiende dónde termina la instrucción.",
            List.of("Mira la línea marcada en rojo. Si ahí no ves el problema, mira la línea de arriba.", "Al final de esa línea, escribe un punto y coma (;).", "Guarda el archivo con Ctrl+S. El subrayado rojo debería desaparecer."),
            "int edad = 15", "int edad = 15;"),
        new Entrada("E2", "Nombre que Java no conoce", "(?is)^\\s*(\\w+)\\s+(cannot be resolved to a variable|cannot be resolved|no se puede resolver como una variable|no se puede resolver como variable|no se puede resolver)",
            "Escribiste «%1», pero Java no sabe qué es, porque nunca lo creaste. Es como usar una palabra que nadie ha definido.",
            List.of("Revisa que «%1» esté escrito igual donde lo creaste y donde lo usas (cuidado con mayúsculas y minúsculas).", "Si todavía no lo creaste, créalo antes de usarlo. Por ejemplo, para guardar un número entero: int %1 = 0;", "Si lo creaste más arriba, dentro de unas llaves { }, desde aquí no se ve. Créalo fuera de esas llaves."),
            "total = 5;", "int total = 5;"),
        new Entrada("E3", "Dato que no calza", "(?is)(type mismatch|discrepancia de tipos).*?(from|de)\\s+(\\w+)\\s+(to|a)\\s+(\\w+)",
            "Intentas guardar un dato de clase «%3» donde Java espera uno de clase «%5». Es como querer meter texto en un casillero que solo acepta números.",
            List.of("Mira qué dato quieres guardar (%3) y qué espera el lugar donde lo guardas (%5).", "Cambia el dato para que sea del mismo tipo que el lugar donde lo guardas, o al revés.", "Si necesitas pasar un texto a número, puedes usar Integer.parseInt(\"15\"), que convierte el texto 15 en el número 15."),
            "int edad = \"quince\";", "int edad = 15;"),
        new Entrada("E4", "Falta entregar un resultado", "(?is)(must return a result of type|debe devolver un resultado)",
            "Esta parte del código promete entregar un resultado, pero en algún caso termina sin entregar nada. Es como decir «te traigo el pan» y volver con las manos vacías.",
            List.of("Busca la palabra return en esa parte del código. Debe estar al final, seguida del valor que quieres entregar.", "Si hay una decisión con if, revisa que todos los caminos, también el else, entreguen un resultado con return.", "Guarda con Ctrl+S y mira que el error rojo se quite."),
            "int doble(int n) {\n    int r = n * 2;\n}", "int doble(int n) {\n    int r = n * 2;\n    return r;\n}"),
        new Entrada("E5", "Falta cerrar una llave", "(?is)(syntax error|error de sintaxis).*(insert|inserte).*\"\\}\"",
            "Abriste una llave { pero no la cerraste con }. Cada llave que se abre necesita su llave de cierre, igual que los paréntesis.",
            List.of("Cuenta las llaves: por cada { debe haber una }.", "Busca la parte del código que quedó abierta (la clase, un if, un for o una función).", "Escribe la llave } donde termina esa parte y guarda con Ctrl+S."),
            "public static void main(String[] args) {\n    System.out.println(\"Hola\");\n", "public static void main(String[] args) {\n    System.out.println(\"Hola\");\n}")
    );
}
