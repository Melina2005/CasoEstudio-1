public class Nodo {

    private final String tipo;
    private final String valor;
    private Nodo siguiente;

    public Nodo(String tipo, String valor) {
        this.tipo = tipo;
        this.valor = valor;
        this.siguiente = null;
    }

    public String getTipo() {
        return tipo;
    }

    public String getValor() {
        return valor;
    }

    public Nodo getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(Nodo siguiente) {
        this.siguiente = siguiente;
    }

    @Override
    public String toString() {
        return "[" + tipo + ": " + valor + "]";
    }
}
