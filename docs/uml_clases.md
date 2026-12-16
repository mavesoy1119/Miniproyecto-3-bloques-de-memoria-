# Diagrama UML de clases

GitHub dibuja el diagrama a partir del bloque `mermaid`.

```mermaid
classDiagram
    direction LR

    class Launcher {
        +main(String[] args)$
    }
    class MemoriaApplication {
        +start(Stage stage)
    }

    class MemoriaController {
        -ComboBox~Nivel~ cmbNivel
        -Button btnGuardar
        -Label lblEstado
        -Label lblMensaje
        -GridPane gridTablero
        -List~Button~ botones
        -Partida partida
        -PauseTransition pausa
        +initialize()
        -onNuevaPartida()
        -onGuardarPartida()
        -onContinuarPartida()
        -iniciarTablero(Partida p)
        -onBloqueSeleccionado(int posicion)
        -iniciarPausa()
        -actualizarVista()
    }

    class Partida {
        <<Serializable>>
        -Nivel nivel
        -List~Bloque~ bloques
        -int intentos
        -int parejasEncontradas
        -int primero
        -int segundo
        -boolean enPausa
        +nueva(Nivel n, Random r)$ Partida
        +conDistribucion(Nivel n, List~String~ s)$ Partida
        +seleccionar(int posicion) ResultadoSeleccion
        +ocultarNoPareja()
        +estaVisible(int posicion) boolean
        +estaEmparejado(int posicion) boolean
        +puedeGuardar() boolean
        +estaTerminada() boolean
        +validar() String
    }

    class Bloque {
        <<Serializable>>
        -String simbolo
        -boolean emparejado
        +getSimbolo() String
        +isEmparejado() boolean
    }

    class Nivel {
        <<enumeration>>
        FACIL
        INTERMEDIO
        AVANZADO
        +getFilas() int
        +getColumnas() int
        +getParejas() int
    }

    class ResultadoSeleccion {
        <<enumeration>>
        IGNORADA
        PRIMER_BLOQUE
        PAREJA
        NO_PAREJA
        PARTIDA_COMPLETA
    }

    class ArchivoPartida {
        -Path ruta
        +existe() boolean
        +guardar(Partida p)
        +cargar() Partida
    }

    class PartidaException

    Launcher ..> MemoriaApplication : lanza
    MemoriaApplication ..> MemoriaController : carga FXML
    MemoriaController --> Partida : partida actual
    MemoriaController --> ArchivoPartida
    Partida "1" *-- "8..24" Bloque : bloques
    Partida --> Nivel
    Partida ..> ResultadoSeleccion : devuelve
    ArchivoPartida ..> Partida : serializa / deserializa
    ArchivoPartida ..> PartidaException : lanza
    Exception <|-- PartidaException
```

**MVC**

- **Modelo** (`model/`): no importa JavaFX. `Partida` decide qué pasa con cada clic y cuándo se puede guardar; `ArchivoPartida` hace la serialización.
- **Vista** (`memoria-view.fxml`, `estilos.css`): ComboBox, botones, Labels y el `GridPane` vacío.
- **Controlador** (`MemoriaController`): crea un `Button` por bloque, atiende los clics, maneja la `PauseTransition` de un segundo y copia el estado del modelo a la vista.
