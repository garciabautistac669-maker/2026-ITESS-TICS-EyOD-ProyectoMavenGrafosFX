# NetGraph

Aplicación de escritorio **JavaFX + Maven** (NetBeans) para visualizar estructuras de datos y algoritmos usando la
librería del libro *Data Structures and Algorithms in Java, 6th Ed.* (`sourcecode.jar`: paquetes `net.datastructures` y `dsaj.*`).

Logo: `src/main/resources/images/benito.png` (icono; el logo completo con texto está en `netgraph_logo_completo.jpg`) (se usa en la ventana, la barra superior y la pantalla de inicio).
Si tienes tu propia imagen del logo "Benito", reemplaza ese archivo (PNG cuadrado) y listo; el código no cambia.

## Cómo abrirlo y ejecutarlo
Requisitos: **JDK 17 o superior** y conexión a internet la primera vez (Maven descarga JavaFX 21).

* **NetBeans:** `Archivo > Abrir proyecto…` → carpeta `NetGraph` → `F6` (Run). Si NetBeans pregunta, usa la acción *javafx:run*.
* **Terminal:** `mvn clean javafx:run`

La librería del libro no está en Maven Central; viene incluida como repositorio local en `lib-repo/` y el `pom.xml`
la declara como dependencia (`net.datastructures:dsaj-sourcecode:6.0`). No hay que instalar nada a mano.

## Pantallas
| Pantalla | Qué hace | Clases de la librería que usa |
|---|---|---|
| Inicio (splash + menú) | Logo, título y acceso a los 4 módulos | – |
| Estructuras lineales | Pila, cola, lista simple, doble y circular, cola circular; operaciones y bitácora | `LinkedStack`, `ArrayStack`, `LinkedQueue`, `ArrayQueue`, `SinglyLinkedList`, `DoublyLinkedList`, `CircularlyLinkedList`, `LinkedCircularQueue` |
| Árboles | BST, AVL, rojinegro, splay; insertar/eliminar/buscar; recorridos animados | `TreeMap`, `AVLTreeMap`, `RBTreeMap`, `SplayTreeMap`, `LinkedBinaryTree` |
| Grafos | Editor en lienzo (vértices, aristas con peso, dirigido/no dirigido); BFS, DFS, Dijkstra, Kruskal, orden topológico | `AdjacencyMapGraph`, `GraphAlgorithms`, `LinkedQueue` |
| Paleta (botón "Paleta") | 20 colores distintos con nombre y código hex; clic copia el código | `Theme.PALETTE` |
| Ordenamiento y búsqueda | 5 sorts animados, búsqueda lineal/binaria, recursión, gráfica comparativa de tiempos | `QuickSort`, `MergeSort`, `BinarySearch`, `Factorial`, `Fibonacci`, `ArraySum` |

## Estructura del proyecto
```
NetGraph/
├─ pom.xml                      Maven (JavaFX 21, release 17)
├─ nbactions.xml                Acción "Run" de NetBeans -> javafx:run
├─ lib-repo/                    Repositorio local con sourcecode.jar
└─ src/main/
   ├─ java/com/netgraph/
   │   ├─ Launcher.java, App.java        Arranque, splash y ventana principal
   │   ├─ logic/                         Lógica SIN JavaFX (probada con javac)
   │   └─ ui/                            Vistas JavaFX y utilidades de dibujo
   └─ resources/ {css/netgraph.css, images/benito.png}
```
`src/test/java/com/netgraph/LogicSmokeTest.java` es un verificador de la capa `logic` (se ejecuta con `main`).

## Notas técnicas sobre la librería
* `dsaj.sorting.MergeSort` y `QuickSort` son de acceso de paquete → se invocan por reflexión (`LibrarySorts`).
* `AdjacencyMapGraph.removeEdge/removeVertex` lanzan `ClassCastException` (error del código del libro: castean `Vertex[]` a
  `InnerVertex[]`) → `GraphLab` reconstruye el grafo para eliminar vértices/aristas.
* `GraphAlgorithms.shortestPathLengths` deja los inalcanzables con `Integer.MAX_VALUE` (o negativos por desbordamiento) → se muestran como `inf`.
* `Fibonacci.fibonacci(n)` de la librería es recursión infinita a propósito; no se usa.

## Cifras para la presentación (Resultados)
* Archivos Java: 21 · ~46 clases (con enums y clases internas) · ~196 métodos · ~2 830 líneas de código · 4 módulos + pantalla de inicio + splash
* Diagrama UML: `App → Navigator → {HomeView, LinearView, BinaryTreeView, GraphView, SortSearchView}`; cada vista usa su `*Lab`/`LinearStructure` de `logic`.
