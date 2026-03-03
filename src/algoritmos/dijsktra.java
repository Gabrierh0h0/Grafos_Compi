package algoritmos;
import grafo.*;
import java.util.*;

public class dijsktra {

    public int distancia_camino_corto(grafo g, int nodo_guarida, int nodo_actual) {
        //Calculo la distancia mas corta entre el nodo de inicio/actual y todos los demas
        int[] distancias = dijkstra_modificado(g, nodo_actual);
        // Devuelvo la distancia mas corta entre el nodo actual y el nodo al que quiero llegar
        return distancias[nodo_guarida];
    }

    public int numero_victimas_dijsktra (grafo g, int nodo_guarida, int nodo_actual) {
        List<nodo> camino = camino_corto_dijsktra(g, nodo_guarida, nodo_actual);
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

    public List<nodo> camino_corto_dijsktra(grafo g, int nodo_guarida, int nodo_actual) {

        List<nodo> camino = new ArrayList<>(); //Inicializo la lista para guarda el camino (numeritos / id)
        int[] nodos_previo = new int[g.getV()]; //Creo el arreglo para guardar el predecesor de cada nodo en el camino

        dijkstra_modificado(g, nodos_previo, nodo_actual); //Lleno el arreglo de predecesores

        int aux = nodo_guarida;
        while (aux != -1) { //Si aux es -1 significa que no paso por ahi para llegar al camino mas corto o que es el primero
            camino.add(0,g.getNodo(aux)); // insertar al inicio de la lista para que no salga al reves
            aux = nodos_previo[aux]; //Agarra el elemento previo a 4, guardado en el arreglo ese
        }

        return camino;
    }

    //Algoritmo que devuelve un arreglo con la distancia entre 1 nodo y todos los demas
    public int[] dijkstra_modificado(grafo g, int[] nodos_previo, int inicio){
        //Creo un arreglo con posiciones igual a numero de nodos
        int[] dist=new int[g.getV()];

        Arrays.fill(dist, Integer.MAX_VALUE); //Lo lleno con el mayor valor de int
        Arrays.fill(nodos_previo, -1); //Lleno el arreglo de nodos previo con -1 es decir no hay info aun
        dist[inicio]=0; //La distancia de 1 nodo consigo mismo es 0

        PriorityQueue<int[]> pq=new PriorityQueue<>(
                Comparator.comparingInt(a->a[1])
        );

        pq.add(new int[]{inicio,0});

        while(!pq.isEmpty()){
            int[] curr = pq.poll();
            int u = curr[0];
            int d = curr[1];

            if(d>dist[u]) continue;

            for(arista e : g.getAdyacentes(u)){
                if (dist[u] + e.getPeso() < dist[e.getDestino()]) {

                    dist[e.getDestino()]=dist[u]+e.getPeso();

                    nodos_previo[e.getDestino()] = u; //Se guarda de donde viene el nodo, y este se usa para calcular el camino

                    pq.add(new int[]{e.getDestino(),dist[e.getDestino()]});
                }
            }
        }
        return dist;
    }

    public int[] dijkstra_modificado(grafo g, int inicio) {
        //Creo el arreglo para guardar el predecesor de cada nodo en el camino
        //Una mousekeherramienta misteriosa que nos ayudará mas tarde (para guardar el camino mas corto)
        int[] nodos_previo = new int[g.getV()];

        //Un poquito de polimorfismo
        return dijkstra_modificado(g, nodos_previo, inicio);
    }

}