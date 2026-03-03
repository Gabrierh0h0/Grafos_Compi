package grafo;

public class nodo {

    //Atributos del nodo porque ya no pueden ser solo numeritos :c
    private int id; //Numero de nodo
    private int victimas;
    private boolean visitado; //Este es para el BellmanFord, para no contar victimas 2 veces

    public nodo(int id, int victimas) {
        this.id = id;
        this.victimas = victimas;
        this.visitado = false;
    }

    public int getId() {
        return id;
    }

    public int getVictimas() {
        return victimas;
    }

    public boolean isVisitado() {
        return visitado;
    }

    public void marcarVisitado() {
        this.visitado = true;
    }

    public void resetVisitado() {
        this.visitado = false;
    }

}

