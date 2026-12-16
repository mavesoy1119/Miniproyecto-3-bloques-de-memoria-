# Pruebas en la interfaz

Complementan las pruebas automáticas del README. Se ejecutaron desde la ventana del juego (`mvnw.cmd javafx:run`), cerrando y reabriendo la aplicación en P02. La columna *Evidencia* enlaza la captura de cada caso, guardada en [`docs/evidencias`](evidencias).

Fecha: 15/12/2026 · Equipo: Windows 11, JDK 17 (Corretto 17.0.20), JavaFX 21.0.6.

Resultado: **13 de 13 casos cumplen**, después de la corrección del tamaño de la ventana (ver abajo).

| Caso | Acción | Resultado esperado | Resultado obtenido | Evidencia |
|---|---|---|---|---|
| P01a | Nueva partida en Fácil, Intermedio y Avanzado | Tableros 2×4, 4×4 y 4×6 con todos los bloques en «?»; «Parejas · 0 de 4 / 8 / 12» | Los tres tableros aparecen completos y ocultos, con 0 de 4, 0 de 8 y 0 de 12. Antes de la corrección, Intermedio y Avanzado se veían cortados | [Fácil](evidencias/P01a_facil_2x4.jpg) · [Intermedio](evidencias/P01a_intermedio_4x4.jpg) · [Avanzado](evidencias/P01a_avanzado_4x6.jpg) |
| P01b | Voltear dos bloques iguales | Quedan verdes con ✓; intentos +1; parejas +1 | ★ y ★ quedan en verde con ✓, «¡Pareja encontrada!», intentos 4 → 5 y parejas 0 → 1 | [captura](evidencias/P01b_dos_iguales_pareja.jpg) |
| P01c | Voltear dos bloques distintos | Se ven un segundo y se ocultan; intentos +1 | ★ y ▲ se ven con «No coinciden.», intentos 0 → 1; al segundo vuelven a «?» | [durante](evidencias/P01c_dos_distintos_no_coinciden.jpg) · [después](evidencias/P01c_ocultos_tras_la_pausa.jpg) |
| P01d | Clic dos veces en el mismo bloque | Mensaje «no cuenta como jugada»; intentos sin cambio | «Ese bloque ya está volteado o emparejado: no cuenta como jugada.»; intentos sigue en 1 | [captura](evidencias/P01d_clic_repetido_no_cuenta.jpg) |
| P01e | Durante la pausa, clic en un tercer bloque | El tercer bloque no se voltea; intentos sin cambio | El tercer bloque sigue en «?» y los intentos siguen en 1 | [captura](evidencias/P01e_tercer_clic_en_la_pausa.jpg) |
| P01f | Con un bloque volteado y durante la pausa, mirar Guardar partida | Deshabilitado; se habilita al quedar listo el siguiente intento | Deshabilitado con un bloque volteado y durante la pausa; se habilita cuando los bloques se ocultan | [un bloque volteado](evidencias/P01f_guardar_deshabilitado_con_seleccion.jpg) · [en la pausa](evidencias/P01e_tercer_clic_en_la_pausa.jpg) · [habilitado](evidencias/P01c_ocultos_tras_la_pausa.jpg) |
| P01g | Completar un tablero | «¡Lo lograste! Encontraste las N parejas en X intentos.»; Guardar deshabilitado | Fácil: «¡Lo lograste! Encontraste las 4 parejas en 8 intentos.»; Guardar deshabilitado | [captura](evidencias/P01g_tablero_completo.jpg) |
| P02a | En Intermedio, fallar intentos, encontrar una pareja y pulsar Guardar | «Partida guardada…» | «Partida guardada. Puedes cerrar el juego y continuarla después.» con Intermedio, 3 intentos, 1 de 8 y la pareja ◆ en la fila 1, columnas 2 y 3 | [captura](evidencias/P02a_partida_guardada.jpg) |
| P02b | Cerrar la aplicación con la X, volver a ejecutarla y pulsar Continuar partida | Nivel Intermedio, la pareja visible en el mismo lugar, el resto oculto, mismos intentos | «Partida recuperada.»: Intermedio, 3 intentos, 1 de 8, ◆ ◆ en las mismas posiciones y los otros 14 bloques en «?» | [captura](evidencias/P02b_recuperada_tras_reabrir.jpg) |
| P02c | Voltear los bloques que antes de guardar eran ▲ (fila 1, col. 1) y ★ (fila 1, col. 4) | Los mismos símbolos en las mismas posiciones | Aparecen ▲ y ★ en esas posiciones; intentos 3 → 4 | [captura](evidencias/P02c_mismos_simbolos_mismas_posiciones.jpg) |
| P02d | Completar la partida recuperada | Mensaje de logro | «¡Lo lograste! Encontraste las 8 parejas en 17 intentos.» | [captura](evidencias/P02d_partida_recuperada_completada.jpg) |
| P03a | Sin `partida.dat`, pulsar Continuar partida y después Nueva partida | «No hay una partida guardada. Puedes iniciar una partida nueva.»; Nueva partida funciona | Aparece el mensaje en rojo; Nueva partida crea el tablero de Fácil | [mensaje](evidencias/P03a_sin_archivo_guardado.jpg) · [nueva partida](evidencias/P01a_facil_2x4.jpg) |
| P03b | Reemplazar el contenido de `partida.dat` con el texto «esto no es una partida guardada», pulsar Continuar y después Nueva partida | «El archivo de la partida guardada está dañado o no es válido…»; Nueva partida funciona | Aparece ese mensaje en rojo, la partida en pantalla no cambia y Nueva partida crea un tablero de Intermedio | [mensaje](evidencias/P03b_archivo_invalido.jpg) · [nueva partida](evidencias/P01a_intermedio_4x4.jpg) |

## Corrección encontrada en las pruebas: el tablero no cabía en la ventana

**Qué fallaba.** Al iniciar una partida en Intermedio o Avanzado (4 filas), los bloques quedaban encima de la línea de estado y del mensaje del turno, y la última fila se cortaba debajo de la leyenda ([Avanzado antes](evidencias/C1a_avanzado_antes_tablero_cortado.jpg), [Intermedio antes](evidencias/C1b_intermedio_antes_tablero_cortado.jpg)). En Fácil (2 filas) no pasaba.

**Causa.** La ventana toma su tamaño al abrirse, cuando el `GridPane` del tablero está vacío y solo ocupa su `minHeight` de 180 px, lo justo para 2 filas. Al crear 4 filas de botones la ventana no crece, el `VBox` comprime el `GridPane` y los botones se dibujan fuera de su espacio.

**Cambio realizado.** En `MemoriaController.iniciarTablero()` se agregó `ajustarVentana()`, que llama a `sizeToScene()` sobre la ventana después de crear los botones. Así la ventana se ajusta al tablero de cada nivel: crece en Intermedio y Avanzado y vuelve a reducirse en Fácil.

**Comprobación.** Repetimos P01a: en Avanzado se ven las 4 filas, la línea de estado, el mensaje «Selecciona el primer bloque.» y la leyenda ([Avanzado después](evidencias/P01a_avanzado_4x6.jpg)). Lo mismo en Intermedio, y al volver a Fácil la ventana se reduce. Las 18 pruebas automáticas siguen pasando.
