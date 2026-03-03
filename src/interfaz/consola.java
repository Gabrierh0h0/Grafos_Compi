package interfaz;
import java.util.*;

import algoritmos.bellmanFord;
import grafo.*;
import algoritmos.dijsktra;

public class consola {

    public void ejecutarDijkstra(grafo g, int nodoActual, int nodoGuarida) {
        Scanner scanner = new Scanner(System.in);
        dijsktra dj = new dijsktra();

        //Menu
        int opcion;

        do {
            System.out.println("\n¿Que info quieres conocer (dijsktra)?");
            System.out.println("1. Distancia (peso del camino mas corto)");
            System.out.println("2. Numero de victimas");
            System.out.println("3. Camino mas corto");
            System.out.println("4. Mostrar todo");
            System.out.println("0. Salir");
            System.out.print("Opcion: ");

            opcion = scanner.nextInt();

            switch (opcion) {
                case 1 -> {
                    int distancia = dj.distancia_camino_corto(g, nodoGuarida, nodoActual);
                    System.out.println("Distancia minima: " + distancia);
                }
                case 2 -> {
                    int victimas = dj.numero_victimas_dijsktra(g, nodoGuarida, nodoActual);
                    System.out.println("Victimas en el camino: " + victimas);
                }
                case 3 -> {
                    List<nodo> camino = dj.camino_corto_dijsktra(g, nodoGuarida, nodoActual);

                    System.out.print("Camino: ");
                    for (int i = 0; i < camino.size(); i++) {
                        System.out.print(camino.get(i).getId());
                        if (i < camino.size() - 1) {
                            System.out.print(" -> ");
                        }
                    }
                    System.out.println();
                }
                case 4 -> {
                    int distancia = dj.distancia_camino_corto(g, nodoGuarida, nodoActual);
                    int victimas = dj.numero_victimas_dijsktra(g, nodoGuarida, nodoActual);
                    List<nodo> camino = dj.camino_corto_dijsktra(g, nodoGuarida, nodoActual);

                    System.out.println("Distancia minima: " + distancia);
                    System.out.println("Victimas en el camino: " + victimas);

                    System.out.print("Camino: ");
                    for (int i = 0; i < camino.size(); i++) {
                        System.out.print(camino.get(i).getId());
                        if (i < camino.size() - 1) {
                            System.out.print(" -> ");
                        }
                    }
                    System.out.println();
                }

                case 0 -> System.out.println("Saliendo del menu...");

                default -> System.out.println("Opcion invalida");
            }
        } while (opcion != 0);
    }

    public void ejecutarBellmanFord(grafo g, int nodoActual, int nodoGuarida) {
        Scanner scanner = new Scanner(System.in);
        bellmanFord bf = new bellmanFord();

        //Menu
        int opcion;

        do {
            System.out.println("--- MENU BELLMAN-FORD ---");
            System.out.println("1. Distancia (peso del camino corto)");
            System.out.println("2. Numero de victimas");
            System.out.println("3. Camino mas corto");
            System.out.println("4. Mostrar todo");
            System.out.println("0. Salir");
            System.out.print("Opcion: ");

            opcion = scanner.nextInt();

            switch (opcion) {
                case 1 -> {
                    int distancia = bf.distancia_camino_corto(g, nodoGuarida, nodoActual);
                    System.out.println("Distancia minima: " + distancia);
                }
                case 2 -> {
                    int victimas = bf.numero_victimas_bellman(g, nodoGuarida, nodoActual);
                    System.out.println("Victimas en el camino: " + victimas);
                }
                case 3 -> {
                    List<nodo> camino = bf.camino_corto_bellman(g, nodoGuarida, nodoActual);

                    System.out.print("Camino: ");
                    for (int i = 0; i < camino.size(); i++) {
                        System.out.print(camino.get(i).getId());
                        if (i < camino.size() - 1) {
                            System.out.print(" -> ");
                        }
                    }
                    System.out.println();
                }
                case 4 -> {
                    int distancia = bf.distancia_camino_corto(g, nodoGuarida, nodoActual);
                    int victimas = bf.numero_victimas_bellman(g, nodoGuarida, nodoActual);
                    List<nodo> camino = bf.camino_corto_bellman(g, nodoGuarida, nodoActual);

                    System.out.println("Distancia minima: " + distancia);
                    System.out.println("Victimas en el camino: " + victimas);

                    System.out.print("Camino: ");
                    for (int i = 0; i < camino.size(); i++) {
                        System.out.print(camino.get(i).getId());
                        if (i < camino.size() - 1) {
                            System.out.print(" -> ");
                        }
                    }
                    System.out.println();
                }

                case 0 -> System.out.println("Saliendo del menu...");

                default -> System.out.println("Opcion invalida");
            }
        } while (opcion != 0);
    }

    public void resolverCamino() {
        Scanner scanner = new Scanner(System.in);

        //Datos del grafo
        System.out.print("Numero de nodos: ");
        int numNodos = scanner.nextInt();

        System.out.print("Numero de aristas: ");
        int numAristas = scanner.nextInt();

        grafo g = new grafo(numNodos);

        for (int i = 0; i < numNodos; i++) {
            System.out.print("Victimas del nodo " + i + ": ");
            int victimas = scanner.nextInt();

            g.agregarNodo(new nodo(i, victimas));
        }

        for (int i = 0; i < numAristas; i++) {
            System.out.println("Arista " + (i + 1));

            System.out.print("Nodo origen: ");
            int origen = scanner.nextInt();

            System.out.print("Nodo destino: ");
            int destino = scanner.nextInt();

            System.out.print("Peso del camino: ");
            int peso = scanner.nextInt();

            g.agregarArista(origen, destino, peso);
        }

        //Datos de origen y destino
        System.out.print("Nodo actual (origen): ");
        int nodoActual = scanner.nextInt();

        System.out.print("Nodo guarida (destino): ");
        int nodoGuarida = scanner.nextInt();

        int opcion;

        //Menu principal
        do {
            System.out.println("--- RESOLVER CAMINO ---");
            System.out.println("1. Resolver con Dijkstra");
            System.out.println("2. Resolver con Bellman-Ford");
            System.out.println("0. Salir");
            System.out.print("Opcion: ");

            opcion = scanner.nextInt();

            switch (opcion) {
                case 1 -> { ejecutarDijkstra(g, nodoActual, nodoGuarida); }
                case 2 -> { ejecutarBellmanFord(g, nodoActual, nodoGuarida); }
                case 0 -> System.out.println("Saliendo...");
                default -> System.out.println("Opcion invalida");
            }
        } while (opcion != 0);
    }

}