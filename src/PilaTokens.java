public class PilaTokens {
    private Nodo cima;

    public PilaTokens() {
        this.cima = null;
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public void push(String tipo, String valor) {
        Nodo nuevo = new Nodo(tipo, valor);
        nuevo.setSiguiente(cima);
        cima = nuevo;
    }

    public Nodo pop() {
        if (estaVacia()) return null;
        Nodo eliminado = cima;
        cima = cima.getSiguiente();
        return eliminado;
    }

    public Nodo peek() {
        return cima;
    }

    public void mostrarPila() {
        if (estaVacia()) {
            System.out.println("La pila está vacía.");
            return;
        }

        System.out.println("\nContenido de la pila (de arriba hacia abajo):");
        Nodo temp = cima;
        while (temp != null) {
            System.out.println("  " + temp);
            temp = temp.getSiguiente();
        }
    }

    public void vaciar() {
        cima = null;
    }
}
