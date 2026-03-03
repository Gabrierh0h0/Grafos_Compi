package grafo;

import java.util.*;

public class grafo {

    private int V; // Numero de nodos
    private List<nodo> nodos;
    private List<List<arista>> matriz_adyacencia; // Usamos la del metodo de Dijsktra para facilitar cositas

    // Constructor para crear un grafo para usar dijsktra
    public grafo(int V) {
        this.V = V;
        nodos = new ArrayList<>();
        matriz_adyacencia = new ArrayList<>();
        for (int i = 0; i < V; i++) {
            matriz_adyacencia.add(new ArrayList<>());
        }
    }

    public void agregarNodo(nodo nodo) {
        nodos.add(nodo);
    }

    public void agregarArista(int origen, int destino, int peso) {
        matriz_adyacencia.get(origen).add(new arista(origen, destino, peso));
    }

    // Este metodo es sooolo para bellmanford porque usa una lista de aristas, no la
    // matriz de adyacencia
    public List<arista> getTodasAristas() {
        List<arista> todas = new ArrayList<>();

        for (List<arista> lista : matriz_adyacencia) {
            for (arista a : lista) {
                todas.add(a);
            }
        }
        return todas;
    }

    public List<arista> getAdyacentes(int nodo) {
        return matriz_adyacencia.get(nodo);
    }

    public nodo getNodo(int id) {
        return nodos.get(id);
    }

    public int getV() {
        return V;
    }

    public List<nodo> getNodos() {
        return nodos;
    }

    public List<List<arista>> getMatrizAdyacencia() {
        return matriz_adyacencia;
    }

    public void eliminarNodo(int id) {
        // Eliminar todas las aristas que involucren este nodo
        for (int i = 0; i < V; i++) {
            matriz_adyacencia.get(i).removeIf(a -> a.getOrigen() == id || a.getDestino() == id);
        }
    }

    public void eliminarArista(int origen, int destino) {
        matriz_adyacencia.get(origen).removeIf(a -> a.getDestino() == destino);
    }

    public void resetVisitados() {
        for (nodo n : nodos) {
            n.resetVisitado();
        }
    }
}
