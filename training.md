# training.md — Bitácora de aprendizaje de Cincuentazo

> Cada concepto enseñado en el proyecto queda registrado aquí: fecha, concepto, explicación resumida
> y dónde se aplica en el código.

---

## 2026-12-02 — Baraja: `Suit`, `Rank`, `Card` y `Deck`

Archivos: `src/main/java/com/example/cincuentazo/model/`

### 1. Enum con campos y comportamiento (`Suit`, `Rank`)

Un `enum` en Java es una clase con un número fijo de instancias. `Suit` es el caso simple: solo nombra los cuatro palos.

`Rank` es más interesante porque cada constante lleva datos. Por ejemplo `ACE(1, 10)` crea el as con dos valores posibles, y `TWO(2)` crea el dos con uno solo. El constructor del enum recibe esos valores (`int...` acepta uno o más), los guarda en `possibleValues` y el método `possibleValues()` los expone.

**Por qué así:** la tabla de valores de las reglas (9 vale 0, J/Q/K valen -10, A vale 1 o 10) queda escrita una sola vez, al lado de la carta a la que pertenece. Si mañana cambia una regla, solo se toca `Rank`.

### 2. Responsabilidad única (SRP) y dónde vive la regla del As

Hay tres niveles de responsabilidad:

- `Rank` sabe **qué valores puede tener** una carta.
- `Card` sabe **qué carta es** (rango + palo).
- `GameState` (aún por escribir) sabe **cuál de esos valores conviene** según la suma de la mesa.

Así la carta no decide nada de la partida. Si el A dependiera de la carta, tendría que conocer la mesa y dejaría de ser un dato simple.

### 3. Registro inmutable con `record` (`Card`)

`public record Card(Rank rank, Suit suit)` declara en una línea:

- Campos `final` (no cambian una vez creada la carta).
- Constructor con los parámetros.
- Métodos de acceso `rank()` y `suit()`.
- `equals`, `hashCode` y `toString` automáticos (dos cartas iguales son iguales como valor, no por referencia).

El bloque `public Card { ... }` es el **constructor compacto**: aquí se validan los datos antes de guardarlos. `Objects.requireNonNull` lanza `NullPointerException` si llega un `null`, para que el error aparezca al crear la carta y no más tarde.

**Trade-off:** un `record` no puede tener campos extra que cambien con el tiempo. Para una carta eso es una ventaja, porque una carta no debería cambiar.

### 4. Inyección de dependencias del generador aleatorio (`Deck`)

`Deck` recibe el `Random` por el constructor, en vez de crear uno adentro (`new Random()`).

**Por qué:** en las pruebas unitarias podemos pasar `new Random(42)` y el barajado siempre da el mismo orden. Así una prueba que espera "la primera carta es X" no falla al azar. Este es el principio de **Dependency Inversion** en versión sencilla: la clase depende de una abstracción que alguien le entrega, no de la fuente concreta.

### 5. Mazo como lista con el tope al inicio (`Deck`)

El mazo es un `ArrayList<Card>`. Convención usada:

- **Tope del mazo = índice 0.** `draw()` saca `cards.remove(0)`.
- **Fondo del mazo = final de la lista.** `addToBottom()` agrega al final, que es lo que pide `agents.md` para las cartas de un jugador eliminado.

Para 52 cartas `remove(0)` es suficientemente rápido. Si en algún momento el mazo fuera muy grande, se usaría `ArrayDeque`.

### 6. Separación de operaciones de reciclaje (`Deck`)

Hay dos formas de devolver cartas al mazo, a propósito distintas:

- `addToBottom(List<Card>)`: las cartas de un jugador eliminado van **al final**, sin barajar (regla de `agents.md`).
- `refillAndShuffle(List<Card>)`: cuando el mazo se acaba, la pila de la mesa se **agrega y se baraja todo**.

`Deck` no sabe qué es la mesa. Quien decide qué cartas se reciclan es `GameState`, y así `Deck` solo hace operaciones sobre su lista.

### 7. Estado inválido con excepción no marcada (`Deck.draw`)

`draw()` lanza `IllegalStateException` si el mazo está vacío. Es una excepción **no marcada** (hereda de `RuntimeException`): no hace falta declararla con `throws` ni capturarla.

Es una decisión provisional. En la Fase 2 la reemplazaremos por una excepción propia (`EmptyDeckException`) para cumplir el requisito del enunciado, y `GameState` deberá revisar `isEmpty()` antes de robar.

### 8. Javadoc en métodos públicos

Cada clase y método público tiene Javadoc, como pide el enunciado. Los `@param`, `@return` y `@throws` documentan el contrato para quien use la clase (tu compañero en `GameState`), sin tener que leer la implementación.

---

## 2026-12-02 — Pruebas unitarias con JUnit 5 (`CardTest`, `DeckTest`)

Archivos: `src/test/java/com/example/cincuentazo/model/`

- **Prueba unitaria:** verifica una sola clase, sin JavaFX ni archivos. Cada método `@Test` arma un escenario, ejecuta una acción y comprueba un resultado con `assertEquals`, `assertThrows`, etc.
- **Arrange / Act / Assert:** cada prueba sigue esa estructura (preparar, actuar, verificar). Si una falla, el nombre del método dice qué regla se rompió (`faceCardsSubtractTen`, `drawOnEmptyDeckThrows`).
- **Semilla fija en `Random`:** `new Deck(new Random(42))` produce siempre el mismo orden. Por eso `sameSeedGivesSameOrder` es posible. Sin la inyección de `Random` de la clase `Deck`, estas pruebas serían intermitentes.
- **Probar el contrato, no la implementación:** `newDeckHas52DifferentCards` verifica que el mazo tiene 52 cartas distintas usando solo la API pública (`draw`, `isEmpty`), sin mirar la lista interna.
- **`maven-surefire-plugin` 3.x:** el motor de pruebas que trae Maven por defecto (2.12.4) no ejecuta JUnit 5 y reporta 0 pruebas sin error. Por eso se fijó la versión 3.2.5 en el `pom.xml`. Es un buen ejemplo de por qué una prueba que "no corre" no es señal de que todo esté bien: revisa siempre el conteo de `Tests run`.

## 2026-12-02 — Javadoc en `DeckImageService`

Archivo: `src/main/java/com/example/cincuentazo/service/deck/DeckImageService.java`

- **Javadoc:** documentación dentro del código que la herramienta `javadoc` convierte en HTML. Bloque `/** ... */`.
- **Niveles documentados:** clase, campo, constructor y método. Aquí se documenta clase + `CARD_IMAGE_PATH` + constructor + `getRankName`, `getSuitName`, `getCardImageName`, `getCardImagePath`.
- **Etiquetas usadas:** `@param`, `@return`, `@throws`, `@see`, y en línea `{@code ...}`, `{@link ...}`.
- **Qué documentar:** el **contrato** (qué recibe, qué devuelve, qué lanza, precondiciones), no repetir qué hace el código línea a línea. Un `@param x ... must not be null` + `@throws NullPointerException` deja claro el contrato.
- **Verificación de la implementación:** mapea `Suit`+`Rank` → `<suit>_<rank>` (sin extensión `.png`); los 52 nombres coinciden con los archivos de `src/main/resources/com/example/cincuentazo/playing-cards`; `Card` (record) ya valida que `rank`/`suit` no sean `null`, pero `getCardImage*` lanza `NullPointerException` si `card` es `null`; `case null, default` en el `switch` requiere **Java 21**, que coincide con `maven.compiler.source/target=21` en `pom.xml`. Solo construye nombres/rutas; no carga imágenes.
- **Estilo:** la Javadoc existente del proyecto (`Card`, `Rank`, `Suit`) está en inglés; se mantiene el mismo idioma.

## 2026-12-03 — Separación estructura (FXML) / estilo (CSS) en JavaFX

Archivos: `src/main/resources/com/example/cincuentazo/view/Game.fxml`, `src/main/resources/com/example/cincuentazo/css/style.css`

- **Qué va en FXML y qué va en CSS:** el FXML describe la **estructura y el layout** (contenedores, jerarquía, `alignment`, `spacing`, `padding`, tamaños preferidos) y el CSS describe la **apariencia** (colores, fuentes, bordes, sombras, cursores). El atributo `style="..."` es CSS incrustado en el FXML y se evita para no tener dos fuentes de verdad.
- **`fx:id` no es una clase CSS:** `fx:id="card"` solo sirve para inyectar el nodo en el controlador (`@FXML`). No activa el selector `.card`. Para CSS se usa `styleClass="..."`, que sí agrega la clase al nodo.
- **Clases implícitas de JavaFX:** todo `Button` ya trae la clase `button`, por eso `.button` se aplica aunque el FXML no declare `styleClass="button"`. El nodo raíz de cada `Scene` recibe la clase `root`.
- **Carga de la hoja de estilos:** `Navigator.show(...)` agrega `style.css` a cada `Scene`, por eso las reglas sirven para todas las vistas y no hace falta repetir `stylesheets` en cada FXML.
- **Cursor como presentación:** `<cursor><Cursor fx:constant="HAND"/></cursor>` es estilo embebido en el FXML; se reemplazó por `.clickable-card { -fx-cursor: hand; }` y `styleClass="clickable-card"` en las cartas/mazo clicables.
- **Propiedad inválida:** `-fx-transition` no existe en JavaFX CSS. JavaFX no soporta transiciones CSS; esa declaración se ignoraba y se eliminó junto con `.player-card`.
- **Mantener el layout en FXML:** mover tamaños y espaciados a CSS duplica la fuente de verdad y hace que la vista previa de Scene Builder (que edita FXML) no coincida con la app. Por eso el layout se queda en el FXML y al CSS solo pasa lo visual.
- **Estilos inline en Java:** `GameController.showGameOver` todavía usa `setStyle(...)` para el panel de fin de partida. Es el siguiente candidato a mover a clases CSS (`.modal-background`, `.modal-card`, etc.) para completar la separación.
- **Idioma de los comentarios:** los comentarios del código (CSS, FXML, Java) se escriben siempre en inglés; la documentación del proyecto (`training.md`, `agents.md`) se mantiene en español.

## 2026-12-03 — Estilos de `ToggleGroup` / `ToggleButton` en JavaFX

Archivos: `src/main/resources/com/example/cincuentazo/view/Welcome.fxml`, `src/main/resources/com/example/cincuentazo/css/style.css`

- **`ToggleGroup` no es un nodo:** no hereda de `Node`, por lo tanto no tiene `styleClass` ni acepta CSS. El grupo solo coordina qué `ToggleButton` está seleccionado; el estilo se aplica a los botones.
- **Clase CSS propia:** se agregó `styleClass="option-toggle"` a los tres `ToggleButton` y se definió `.option-toggle` en `style.css`. No basta `.button`, porque un `ToggleButton` trae la clase `toggle-button`, no `button`.
- **Pseudo-clase `:selected`:** JavaFX la activa cuando el `ToggleButton` está seleccionado. Permite pintar el estado activo (`-fx-background-color`, `-fx-text-fill`, borde) sin lógica Java.
- **Estados cubiertos:** reposo, `:hover`, `:selected` y `:selected:hover`; así el usuario ve qué opción está activa y cuál está bajo el cursor.

## 2026-12-03 — Pasar la cantidad de rivales de Welcome a Game

Archivos: `WelcomeController`, `Navigator`, `GameSetupAware`, `GameController`

- **El problema:** `WelcomeController.onStart` obtenía `cantidadBots` del `ToggleGroup`, pero lo descartaba; `Navigator.showGame()` no recibía parámetros y `GameController.configurarPartida(...)` nunca se llamaba. Por eso el FXML mostraba siempre los tres bots.
- **Flujo correcto:** `WelcomeController` lee el `userData` del `ToggleButton` seleccionado → `navigator.showGame(botCount)` → `Navigator` carga `Game.fxml` y llama `setBotCount(botCount)` → `GameController` muestra u oculta cada contenedor de bot.
- **Dependency Inversion:** en vez de que `Navigator` haga cast a `GameController`, se creó la interfaz `GameSetupAware` en `service.navigation`. El servicio de navegación depende de la abstracción y el controlador concreto la implementa; es el mismo patrón que `SummaryAware`.
- **Validación:** si no hay toggle seleccionado, `confirmAndStart` retorna sin navegar (ENTER también puede disparar la acción aunque el botón esté deshabilitado).

## 2026-12-03 — Centralizar la navegación en `Navigator`

Archivos: `Navigator`, `WelcomeController`, `GameController`

- **Problema:** `WelcomeController.onRules` y `GameController.onRules` repetían `FXMLLoader` + `Scene` + `Modality` + `showAndWait`; `GameController.onMenu` repetía la carga de `Welcome.fxml`.
- **Solución:** `Navigator.showRules()` centraliza la carga de `Rules.fxml`, la inyección del navegador, el CSS y la ventana modal (`initOwner`, `APPLICATION_MODAL`, `showAndWait`). Los controladores solo llaman `navigator.showRules()` o `navigator.showWelcome()`.
- **`createScene(Parent)`:** helper privado que crea la `Scene` y adjunta `style.css`; lo usan tanto las escenas principales como el modal, evitando duplicar la ruta del CSS.
- **Por qué modal y no cambio de escena:** Reglas se abre sobre la vista actual y su botón "Volver" cierra la ventana (`RuleController`), devolviendo al usuario al mismo punto. Si se reemplazara la escena principal, cerrar terminaría la app y se perdería la partida.
- **Ownership:** `initOwner(stage)` hace que el modal dependa de la ventana principal, y `APPLICATION_MODAL` bloquea la interacción con la ventana de atrás mientras está abierto.

## 2026-12-03 — Resaltar al jugador con el turno (`styleClass` dinámico)

Archivos: `GameController`, `style.css`

- **Problema:** el controlador nunca agregaba una clase CSS al contenedor del jugador activo, así que no había forma de iluminar su cuadro.
- **Una sola fuente de verdad:** `playerContainer(int)` traduce el índice del jugador (0 = humano, 1–3 = bots) al `VBox` correspondiente. `setActiveTurn` y `clearActiveTurn` se apoyan en ese método, en vez de repetir un `switch` en cada parte del flujo.
- **Clase CSS dinámica:** `setActiveTurn` primero limpia todos los contenedores y luego agrega `active-turn` al correcto con `getStyleClass().add(...)`. Así nunca quedan dos jugadores iluminados al mismo tiempo.
- **Hilo de UI:** los turnos de los bots corren en un hilo daemon; por eso la clase se modifica dentro de `Platform.runLater`, igual que el texto de estado. Modificar nodos de JavaFX fuera del hilo de la aplicación es un error.
- **Estados que limpian el resaltado:** `markEliminatedPlayer` quita la clase del jugador eliminado y `showGameOverForCurrentState` limpia todos los contenedores antes de navegar. El humano se resalta al inicio (`startNewGame`) y al recuperar su turno (`preparePlayerTurn`); cada bot se resalta al comenzar su turno.

## 2026-12-03 — Separar la lógica del juego en `GameState`

Archivos: `GameState`, `GameController`, `GameStateTest`

- **Problema:** `GameController` guardaba el mazo, las manos, la pila de la mesa, la suma, los jugadores activos y además las reglas (jugada válida, robo, eliminación, fin de juego). La vista y el modelo estaban acoplados: para probar una regla había que cargar JavaFX.
- **Solución (MVC):** `GameState` (modelo) concentra el estado y las reglas; `GameController` (controlador) traduce clics y turnos a llamadas del modelo y luego renderiza el resultado. `Game.fxml`/`style.css` siguen siendo la vista.
- **API del modelo:** `getPlayerHand()`, `getTableTopCard()`, `getCurrentSum()`, `canHumanPlay()`, `playHumanCard(...)`, `drawForHuman()`, `playBotCard(...)`, `drawForBot(...)`, `eliminatePlayer(...)`, `isGameOver()` y `getWinnerIndex()`.
- **Estado frente a vista:** `playBotCard` devuelve un `record BotPlay(Card card, int value)`. El controlador usa ese resultado para actualizar la imagen y la suma, pero el modelo no conoce `ImageView` ni `Label`.
- **Fase del turno:** `humanTurn` distingue “no debo robar” de “es mi turno”. Sin ese dato, al terminar de robar el humano podría jugar otra carta mientras los bots piensan. `drawForHuman()` pasa el turno a los bots y `beginHumanTurn()` lo devuelve al humano cuando termina la ronda.
- **Inyección de `Random`:** `GameState(int botCount, Random random)` permite repetir el reparto en pruebas; el controlador usa el constructor sin `Random`.
- **Pruebas sin JavaFX:** `GameStateTest` verifica reparto, suma inicial, jugada + robo, eliminación, fin de juego y jugadas de los bots sin instanciar el toolkit gráfico.
- **Threading:** el controlador sigue ejecutando los turnos de los bots en un hilo daemon y agenda los cambios de UI con `Platform.runLater`; el modelo se muta en secuencia (primero el hilo de bots, luego el hilo de JavaFX).

## 2026-12-03 — Fin de partida como escena (`GameOver.fxml`)

Archivos: `GameController`, `GameOverController`, `Navigator`, `GameOver.fxml`, `style.css`

- **Problema:** el fin de partida se mostraba como un modal construido a mano dentro de `Game.fxml`. Eso obligaba a mantener en el controlador un `VBox` overlay, estilos inline y un botón de reinicio que vivían solo para ese caso.
- **Solución:** `GameController.showGameOverForCurrentState()` arma el mensaje final y llama `navigator.showGameOver(message)`. El `Navigator` carga `GameOver.fxml`, inyecta el navegador y pasa el texto por la interfaz `SummaryAware`; el modal desaparece de `Game.fxml`.
- **Separación de responsabilidades:** el controlador del juego decide *cuándo* termina la partida y *qué* mensaje mostrar; `GameOverController` solo presenta ese mensaje y ofrece reiniciar. Ninguno de los dos construye escenas por su cuenta.
- **Reinicio con la misma configuración:** `Navigator` guarda `lastBotCount` cada vez que se llama `showGame(int)`. `showGame()` sin argumentos reutiliza ese valor, así el botón "Jugar de nuevo" conserva la cantidad de rivales elegida en lugar de volver siempre a tres.
- **`SummaryAware` frente a pasar datos por constructor:** no se puede pasar el mensaje al constructor del controlador porque el `FXMLLoader` lo instancia. La interfaz funciona como contrato de inyección posterior al `load()`, el mismo patrón que `Navigable` y `GameSetupAware`.
- **Ventaja de la escena separada:** el fin de partida tiene su propio FXML y CSS, se puede rediseñar sin tocar la mesa de juego y evita dejar nodos ocultos en `Game.fxml`.

## 2026-12-03 — Documentación con Javadoc

Archivos: todo `src/main/java`, `module-info.java` y clases de prueba

- **Qué se documentó:** cada clase, enum, record, constante pública, campo, constructor y método (público y privado) con un bloque `/** ... */`. Se usan `@param`, `@return`, `@throws`, `{@link ...}` y `{@code ...}` donde corresponde.
- **Por qué:** el enunciado exige Javadoc; además, es la documentación que IntelliJ muestra al autocompletar y permite generar HTML navegable con Maven.
- **Doclint:** el plugin de Javadoc valida que las etiquetas correspondan a parámetros reales y que la API pública tenga descripciones. Las dos advertencias iniciales eran constructores por defecto sin comentario; se resolvieron declarando el constructor público de `Main` y un constructor privado en `Launcher`.
- **Comprobación:** `mvn clean test javadoc:javadoc` generó `target/site/apidocs/index.html` y terminó con `BUILD SUCCESS` sin advertencias.

## 2026-12-03 — Limpieza de código y recursos sin uso

Archivos: `GameController.java`, `WelcomeController.java`, `RuleController.java`, `GameState.java`, `Game.fxml`, `Welcome.fxml`, `Rules.fxml`

- **Campos FXML:** un `@FXML` solo sirve si el controlador lee o modifica el nodo, o si el nodo se inyecta para poder usarlo después. `labelBot1..3`, `buttonRules`, `hboxPlayerHand` y `buttonAsOne` no se leían en ningún método, así que se eliminaron junto con su `fx:id`. El `fx:id` no es obligatorio para que FXML ejecute un `onAction`: el método se enlaza por nombre.
- **Imports:** al quitar `buttonClose` de `RuleController`, el import de `Button` dejó de usarse y se eliminó también. Un import sin uso no falla la compilación, pero ensucia el archivo y confunde sobre dependencias reales.
- **API del modelo:** `GameState.getTablePile()` devolvía una copia del montón, pero nadie la consumía; la vista solo necesita `getTableTopCard()`. Se retiró para no mantener código muerto.
- **Archivos:** `MenuController.java` era una clase vacía sin referencias y `back_dark.png` no se cargaba desde ningún recurso (solo se usa `back_light.png`). Ambos se eliminaron.
- **Recursos preservados:** los `.sketch` de `playing-cards/` se conservan porque `README.md` los documenta como fuentes originales del diseño de la baraja.
- **Verificación:** `mvn clean test javadoc:javadoc` terminó con `BUILD SUCCESS` y 32 pruebas aprobadas.

## 2026-12-04 — Excepciones marcadas, no marcadas y propias

Archivos: `model/exception/InvalidMoveException.java`, `model/exception/EmptyDeckException.java`, `Deck`, `GameState`, `GameController`, `DeckTest`, `GameStateTest`

- **Marcada (checked):** hereda de `Exception`. El compilador obliga a declararla con `throws` o a capturarla. Se usa cuando el error es esperado y quien llama debe reaccionar. Aquí: `InvalidMoveException`, lanzada por `GameState.playHumanCard` cuando la carta excede 50. `GameController.executePlayerMove` la captura y muestra un mensaje en la etiqueta de turno, en vez de dejar que la app falle.
- **No marcada (unchecked):** hereda de `RuntimeException`. No se declara ni se obliga a capturar. Se usa para estados que no deberían ocurrir si el código se usa bien. Aquí: `EmptyDeckException` reemplaza al `IllegalStateException` de `Deck.draw()`; `GameState` revisa `isEmpty()` antes de robar.
- **Propia:** cualquier clase que extiende `Exception` o `RuntimeException`. Da un nombre que expresa la regla del juego (`InvalidMoveException`) y se puede capturar por tipo, sin depender de mensajes de texto.
- **Marcada estándar:** `InterruptedException` de `Thread.sleep`. Antes `sleep(...)` la tragaba y devolvía `false`. Ahora `runBotsTurn()` la declara con `throws InterruptedException` y el hilo de los bots la maneja una sola vez en `initializeBotsTurn()`, restaurando el flag de interrupción con `Thread.currentThread().interrupt()`.
- **Regla práctica:** si el llamador puede y debe recuperarse (jugada inválida), marcada. Si es un bug de uso (mazo vacío sin revisar), no marcada. Los errores de argumentos (`IllegalArgumentException`) se dejan como no marcadas estándar.

## Próximos conceptos (pendientes)

- Fase 1: `Player` y `Table` (si se quiere separar aún más el modelo).
- Fase 3: hilos (`Platform.runLater`, sincronización del `GameState`).
