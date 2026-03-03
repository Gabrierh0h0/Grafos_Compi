package algoritmos;

import grafo.*;
import java.util.*;

public class bellmanFord {

    public int[] bellmanford_modificado(grafo g, int[] nodos_previo, int inicio) {
        int[] dist = new int[g.getV()];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(nodos_previo, -1); // Lleno el arreglo de nodos previo con -1 es decir no hay info aun
        dist[inicio] = 0;

        List<arista> aristas = g.getTodasAristas(); // Agarro todas las aristas porque en el grafo estan como matriz de
                                                    // adyacencia

        for (int i = 1; i < g.getV(); i++) {
            for (arista e : aristas) {

                int u = e.getOrigen();
                int v = e.getDestino();
                int peso = e.getPeso();

                if (dist[u] != Integer.MAX_VALUE && dist[u] + peso < dist[v]) {
                    dist[v] = dist[u] + peso;

                    nodos_previo[v] = u; // Se guarda de donde viene el nodo, y este se usa para calcular el camino

                }
            }
        }
        return dist;
    }

    public int[] bellmanford_modificado(grafo g, int inicio) {
        // Creo el arreglo para guardar el predecesor de cada nodo en el camino
        // Una mousekeherramienta misteriosa que nos ayudará mas tarde (para guardar el
        // camino mas corto)
        int[] nodos_previo = new int[g.getV()];

        // Un poquito de polimorfismo
        return bellmanford_modificado(g, nodos_previo, inicio);
    }

    public int distancia_camino_corto(grafo g, int nodo_guarida, int nodo_actual) {
        // Calculo la distancia mas corta entre el nodo de inicio/actual y todos los
        // demas
        int[] distancias = bellmanford_modificado(g, nodo_actual);
        // Devuelvo la distancia mas corta entre el nodo actual y el nodo al que quiero
        // llegar
        return distancias[nodo_guarida];
    }

    public List<nodo> camino_corto_bellman(grafo g, int nodo_guarida, int nodo_actual) {

        List<nodo> camino = new ArrayList<>(); // Inicializo la lista para guarda el camino (numeritos / id)
        int[] nodos_previo = new int[g.getV()]; // Creo el arreglo para guardar el predecesor de cada nodo en el camino

        bellmanford_modificado(g, nodos_previo, nodo_actual); // Lleno el arreglo de predecesores

        int aux = nodo_guarida;
        while (aux != -1) { // Si aux es -1 significa que no paso por ahi para llegar al camino mas corto o
                            // que es el primero
            camino.add(0, g.getNodo(aux)); // insertar al inicio de la lista para que no salga al reves
            aux = nodos_previo[aux]; // Agarra el elemento previo a 4, guardado en el arreglo ese
        }

        return camino;
    }

    public int numero_victimas_bellman(grafo g, int nodo_guarida, int nodo_actual) {
        List<nodo> camino = camino_corto_bellman(g, nodo_guarida, nodo_actual);
        int totalVictimas = 0;

        for (nodo n : camino) {
            if (!n.isVisitado()) {
                totalVictimas += n.getVictimas();
                n.marcarVisitado();
            }
        }
        g.resetVisitados();

        return totalVictimas;
    }

}