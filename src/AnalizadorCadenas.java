import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AnalizadorCadenas {


    private static boolean analizarInstruccion(String instruccion, PilaTokens pila) {
        pila.vaciar();

        Pattern patron = Pattern.compile("System\\.out\\.println\\s*\\((.*?)\\)\\s*;?", Pattern.DOTALL);
        Matcher matcher = patron.matcher(instruccion);

        if (!matcher.find()) {
            System.out.println("La instrucción no es válida. Debe comenzar con System.out.println(...);");
            return false;
        }

        String contenido = matcher.group(1).trim();
        int n = contenido.length();
        int i = 0;

        java.util.List<Token> listaTokens = new java.util.ArrayList<>();

        while (i < n) {
            char c = contenido.charAt(i);

            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            if (c == '"') {
                int j = i + 1;
                StringBuilder sb = new StringBuilder();
                boolean cerrado = false;

                while (j < n) {
                    char cj = contenido.charAt(j);
                    if (cj == '\\') {

                        if (j + 1 < n) {
                            char siguiente = contenido.charAt(j + 1);
                            sb.append('\\').append(siguiente);
                            j += 2;
                            continue;
                        } else {

                            System.out.println("Error: secuencia de escape incompleta en literal.");
                            return false;
                        }
                    } else if (cj == '"') {
                        cerrado = true;
                        j++;
                        break;
                    } else {
                        sb.append(cj);
                        j++;
                    }
                }

                if (!cerrado) {
                    System.out.println("Error: literal entre comillas no cerrado.");
                    return false;
                }

                String contenidoLiteral = sb.toString(); // sin las comillas exteriores
                String tokenTexto = "\"" + contenidoLiteral + "\"";


                if (contenidoLiteral.equals("\\n")) {
                    listaTokens.add(new Token("Especificador", tokenTexto));
                } else {
                    listaTokens.add(new Token("Literal", tokenTexto));
                }

                i = j;
                continue;
            }


            if (c == '+') {
                listaTokens.add(new Token("Operador", "+"));
                i++;
                continue;
            }
            if (Character.isLetter(c) || c == '_') {
                int j = i + 1;
                while (j < n) {
                    char cj = contenido.charAt(j);
                    if (Character.isLetterOrDigit(cj) || cj == '_') j++;
                    else break;
                }
                String ident = contenido.substring(i, j);
                listaTokens.add(new Token("Variable", ident));
                i = j;
                continue;
            }

            if (c == '\\') {
                System.out.println("Error: secuencia de escape fuera de literal (p. ej. \\n debe estar entre comillas).");
                return false;
            }

            System.out.println("Token no reconocido en la posición " + i + ": '" + c + "'");
            return false;
        }

        if (listaTokens.isEmpty()) {
            System.out.println("Error: no se detectaron tokens dentro de los paréntesis.");
            return false;
        }

        if (listaTokens.get(0).tipo.equals("Operador")) {
            System.out.println("Error: la expresión inicia con un operador '+' inválido.");
            return false;
        }

        if (listaTokens.get(listaTokens.size() - 1).tipo.equals("Operador")) {
            System.out.println("Error: la expresión termina con un operador '+' inválido.");
            return false;
        }

        for (int k = 0; k < listaTokens.size() - 1; k++) {
            Token t1 = listaTokens.get(k);
            Token t2 = listaTokens.get(k + 1);

            if (t1.tipo.equals("Operador") && t2.tipo.equals("Operador")) {
                System.out.println("Error: operadores consecutivos en la expresión (posición " + k + ").");
                return false;
            }

            boolean esOperando1 = t1.tipo.equals("Literal") || t1.tipo.equals("Variable") || t1.tipo.equals("Especificador");
            boolean esOperando2 = t2.tipo.equals("Literal") || t2.tipo.equals("Variable") || t2.tipo.equals("Especificador");

            if (esOperando1 && esOperando2) {
                System.out.println("Error: falta un operador '+' entre '" + t1.valor + "' y '" + t2.valor + "'.");
                return false;
            }
        }

        for (Token t : listaTokens) {
            pila.push(t.tipo, t.valor);
        }

        return true;
    }

    private static class Token {
        String tipo;
        String valor;
        Token(String t, String v) { tipo = t; valor = v; }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        PilaTokens pila = new PilaTokens();
        int opcion;

        do {
            System.out.println("\n========= MENÚ DE ANÁLISIS DE CADENAS =========");
            System.out.println("1. Ingresar y analizar instrucción");
            System.out.println("2. Mostrar contenido de la pila");
            System.out.println("3. Vaciar pila");
            System.out.println("4. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    System.out.println("\nEjemplo válido:");
                    System.out.println("System.out.println(\"Hola! Mi nombre es \" + nombre + \"\\n\");");
                    System.out.print("\nIngrese una instrucción de impresión: ");
                    String instruccion = sc.nextLine();

                    if (analizarInstruccion(instruccion, pila)) {
                        System.out.println("Instrucción válida y tokens apilados correctamente.");
                    } else {
                        System.out.println("Error en el análisis.");
                    }
                    break;

                case 2:
                    pila.mostrarPila();
                    break;

                case 3:
                    pila.vaciar();
                    System.out.println("La pila ha sido vaciada.");
                    break;

                case 4:
                    System.out.println("Saliendo del programa...");
                    break;

                default:
                    System.out.println("Opción no válida.");
            }

        } while (opcion != 4);

        sc.close();
    }
}
