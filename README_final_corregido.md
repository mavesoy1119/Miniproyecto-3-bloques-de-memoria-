# Bloques de memoria

Mini proyecto 3 — Fundamentos de Programación Orientada a Eventos (750014C)  
Profesora: Paola J. Rodríguez Carrillo

Juego de memoria para un jugador en **Java y JavaFX**. El tablero tiene bloques ocultos con símbolos que aparecen por parejas; el jugador voltea dos por turno hasta encontrar todas. La partida se puede **guardar en un archivo binario** (serialización), cerrar el programa y **continuar** con el mismo tablero.

## Integrantes

| Nombre | Código | Correo institucional | Usuario de GitHub |
|---|---|---|---|
| Juan Ángel Mavesoy Rivadeneira | 2535293 | juan.mavesoy@correounivalle.edu.co | mavesoy1119 |
| Alejandra Villota | 2437438 | sarah.villota@correounivalle.edu.co | alevibs |

## Informe final

📄 **[Consultar informe final del Miniproyecto 3](docs/evidencias/Informe-final.pdf)**

## Requisitos

- **JDK 17** o superior.
- **Maven** (no hace falta instalarlo: el proyecto incluye el *wrapper* `mvnw` / `mvnw.cmd`).
- JavaFX 21.0.6 (Maven lo descarga automáticamente; está declarado en `pom.xml`).

## Cómo ejecutar

### IntelliJ IDEA

1. Abrir la carpeta del proyecto (`File → Open`) y esperar a que Maven cargue las dependencias.
2. Ejecutar la clase `org.example.memoria.Launcher` (botón ▶).

### Línea de comandos

```bash
mvnw.cmd clean javafx:run     # Windows
./mvnw clean javafx:run       # macOS / Linux
```

### Pruebas automáticas

```bash
mvnw.cmd test     # Windows
./mvnw test       # macOS / Linux
```

> La partida se guarda en `partida.dat`, en la **carpeta de trabajo** (en IntelliJ y con Maven es la raíz del proyecto). El archivo está en `.gitignore`.

## Cómo se juega

1. Elegir el nivel y pulsar **Nueva partida**.

| Nivel | Tablero | Bloques | Parejas |
|---|---|---|---|
| Fácil | 2 × 4 | 8 | 4 |
| Intermedio | 4 × 4 | 16 | 8 |
| Avanzado | 4 × 6 | 24 | 12 |

2. Hacer clic en dos bloques ocultos. Al voltear el segundo se suma un intento.
3. Si coinciden, quedan visibles en verde con ✓. Si no, se ven un segundo y se ocultan; durante ese segundo el tablero no acepta clics.
4. Volver a pulsar el mismo bloque o uno emparejado no cuenta como jugada.
5. Al encontrar todas las parejas aparece el mensaje de logro con el total de intentos.

**Guardar partida** solo se habilita entre intentos: no con un bloque volteado esperando pareja, ni durante la pausa, ni con la partida terminada. Cada guardado reemplaza al anterior. **Continuar partida** recupera la partida guardada aunque se haya cerrado el programa.

## Qué se guarda y cómo se recupera

- Se serializa un objeto `Partida` (implementa `Serializable`) con `ObjectOutputStream`, dentro de un *try con recursos*.
- `Partida` contiene el **nivel** (enum `Nivel`), la **lista de bloques en orden de posición** (cada `Bloque` guarda su símbolo y si está emparejado), el **número de intentos** y las **parejas encontradas**.
- Para guardar, primero se escribe `partida.dat.tmp` y solo al terminar bien se reemplaza `partida.dat`; si falla, la partida guardada anterior no se pierde.
- Al continuar, se lee con `ObjectInputStream`, se comprueba que el objeto sea una `Partida` (`instanceof`) y se valida el estado (`Partida.validar()`): cantidad de bloques del nivel, cada símbolo dos veces, parejas coherentes con los bloques emparejados y sin selección pendiente.
- El controlador crea un `Button` por bloque en el `GridPane` en el mismo orden: los emparejados se ven y los demás quedan ocultos.
- Si no hay archivo: «No hay una partida guardada.» Si el archivo está dañado, contiene otro objeto o un estado incoherente, se informa el problema; la partida en pantalla no cambia y se puede pulsar Nueva partida.

## Resultado de las pruebas mínimas

### Pruebas automáticas (JUnit) — 18 de 18 pasan

| Prueba mínima del enunciado | Prueba automática | Resultado |
|---|---|---|
| Cada símbolo aparece dos veces | `PartidaTest.cadaSimboloApareceDosVecesEnLosTresNiveles` (3 niveles) | Pasa |
| Se puede completar cada tablero | `PartidaTest.sePuedeCompletarCadaTablero` (3 niveles) | Pasa |
| Dos símbolos iguales | `PartidaTest.dosSimbolosIgualesQuedanVisibles` | Pasa |
| Dos símbolos distintos | `PartidaTest.dosSimbolosDistintosSeOcultanDespuesDeLaPausa` | Pasa |
| Clic repetido sobre el mismo bloque | `PartidaTest.clicRepetidoSobreElMismoBloqueNoCuenta` | Pasa |
| Tercer clic durante la pausa | `PartidaTest.tercerClicDuranteLaPausaSeIgnora` | Pasa |
| Guardar solo entre intentos | `PartidaTest.noSePuedeGuardarConSeleccionPendientePausaOTerminada`, `ArchivoPartidaTest.noGuardaConSeleccionPendiente` | Pasa |
| Recuperación (nivel, posiciones, parejas, intentos) y completar la partida recuperada | `ArchivoPartidaTest.recuperaNivelPosicionesParejasEIntentos` | Pasa |
| Cada guardado reemplaza al anterior | `ArchivoPartidaTest.cadaGuardadoReemplazaAlAnterior` | Pasa |
| Continuar sin archivo guardado | `ArchivoPartidaTest.sinArchivoIndicaQueNoHayPartida` | Pasa |
| Continuar con archivo inválido | `archivoConBytesInvalidos`, `archivoConOtroTipoDeObjeto`, `partidaConEstadoIncoherenteNoSeAcepta` | Pasa |
| Fallo de guardado | `ArchivoPartidaTest.falloAlGuardarConservaLaPartidaAnterior` | Pasa |

### Pruebas en la interfaz (cerrando y reabriendo la aplicación)

Se ejecutaron el 15/12/2026: **13 de 13 casos cumplen**. El detalle, con una captura por caso, está en [docs/pruebas.md](docs/pruebas.md).

| Prueba mínima del enunciado | Resultado en la interfaz |
|---|---|
| Parejas y niveles | Los tres tableros (8, 16 y 24 bloques) se crean ocultos. Dos iguales quedan visibles; dos distintos se ocultan al segundo; el clic repetido y el tercer clic durante la pausa no cuentan. Fácil se completó con 4 parejas en 8 intentos. |
| Recuperación tras reiniciar | En Intermedio se guardó con 3 intentos y 1 pareja, se cerró la aplicación y se reabrió. Continuar recuperó el nivel, los intentos, la pareja visible en su lugar y los mismos símbolos ocultos en las mismas posiciones. La partida se completó con 8 parejas en 17 intentos. |
| Archivos problemáticos | Sin archivo: «No hay una partida guardada. Puedes iniciar una partida nueva.» Con `partida.dat` reemplazado por texto: «El archivo de la partida guardada está dañado o no es válido…». En los dos casos Nueva partida funcionó. |

Durante estas pruebas se encontró y corrigió un error: en Intermedio y Avanzado el tablero de 4 filas no cabía en la ventana. Está descrito en [docs/pruebas.md](docs/pruebas.md#corrección-encontrada-en-las-pruebas-el-tablero-no-cabía-en-la-ventana).

## Organización (MVC)

```text
src/main/java/org/example/memoria/
├── model/
│   ├── Nivel.java               Fácil, Intermedio, Avanzado (filas, columnas, parejas)
│   ├── Bloque.java              Símbolo y si está emparejado (Serializable)
│   ├── Partida.java             Estado y reglas de la partida (Serializable) + validación
│   ├── ResultadoSeleccion.java  IGNORADA, PRIMER_BLOQUE, PAREJA, NO_PAREJA, PARTIDA_COMPLETA
│   ├── ArchivoPartida.java      Guardar (ObjectOutputStream) y cargar (ObjectInputStream)
│   └── PartidaException.java    Error de guardado o recuperación con mensaje para el usuario
├── controller/
│   └── MemoriaController.java   Botones, clics en bloques, PauseTransition y actualización de la vista
├── MemoriaApplication.java
└── Launcher.java

src/main/resources/org/example/memoria/
├── memoria-view.fxml            ComboBox de nivel, botones, GridPane del tablero y Labels
└── estilos.css
```

## Documentación

- 📄 [Informe final del Miniproyecto 3 (PDF)](docs/evidencias/Informe-final.pdf)
- [Diagrama UML de clases](docs/uml_clases.md)
- [Pruebas en la interfaz](docs/pruebas.md)
