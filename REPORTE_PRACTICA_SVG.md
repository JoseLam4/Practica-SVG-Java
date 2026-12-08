# Reporte Técnico: Implementación de Elementos Gráficos SVG en Java

**Estudiante:** Tirado Lam José Carlos  
**Matrícula:** 225213509  
**Curso:** Desarrollo de Sistemas III — Universidad de Sonora  
**Fecha:** 8 de diciembre de 2026

---

## 1. Análisis del código fuente original (Actividad 1)

Antes de extender el proyecto `java_svg_files`, se examinó su arquitectura actual en el paquete `mx.unison.svg.display`:

1. **Carga y procesamiento de archivos SVG:** `DisplayDiagram` recibe la ruta del archivo `.svg` como argumento e instancia un componente Swing `SVGDiagram(File)`. En su constructor, `SVGDiagram` utiliza `SAXParserFactory` y `SAXParser` en dos pasadas: la primera (con un `DefaultHandler` anónimo) lee `width` y `height` de `<svg>`, y la segunda usa `TagsHandler` para recopilar las figuras.
2. **Responsabilidades del analizador SAX (`TagsHandler`):** escucha eventos `startElement`, `characters` y `endElement`. Originalmente solo capturaba `<line>` y `<circle>` copiando sus atributos en objetos `Properties` guardados en `ArrayList<Properties>`; el método `characters(...)` estaba vacío.
3. **Identificación de elementos y atributos:** en `startElement(...)` se normaliza el nombre de etiqueta (`localName` o `qName`) y se copian los pares atributo–valor mediante `copyAttributes(...)` incluyendo la clave `"type"`.
4. **Almacenamiento de datos geométricos:** originalmente todas las propiedades se guardaban como texto sin validar dentro de `ArrayList<Properties>`, y se interpretaban repetitivamente en cada invocación de `paintComponent(...)`.
5. **Dibujo con Java 2D:** `SVGDiagram.paintComponent(Graphics)` convertía el contexto a `Graphics2D` y utilizaba condicionales `if (type.equals(...))` para invocar `drawLine`, `fillOval` y `drawOval`.
6. **Clases a extender o incorporar:** era necesario extender `TagsHandler` (para soportar `polyline`, `rect`, `ellipse`, `text` y capturar texto con `characters`), refactorizar `SVGDiagram` manteniendo su arquitectura SAX + Swing, corregir defectos en `DisplayDiagram` y `colors.properties`, centralizar la interpretación de colores/números (`SVGColorParser`) e introducir una jerarquía polimórfica de figuras (`SVGShape` y `SVGShapeFactory`).

---

## 2. Decisiones de diseño

Se preservó la arquitectura original del proyecto (**SAXParser → TagsHandler → SVGDiagram → DisplayDiagram**) extendiéndola con principios de programación orientada a objetos:

- **Abstracción polimórfica (`mx.unison.svg.display.shapes.SVGShape`):** encapsula los atributos comunes de estilo (`fillColor`, `strokeColor`, `strokeWidth`), ofrece un método auxiliar reutilizable `paintShape(Graphics2D, Shape)` y declara el método abstracto `draw(Graphics2D)`.
- **Clases concretas con responsabilidad única:**
  - `SVGLine` y `SVGCircle`: encapsulan y mantienen la funcionalidad original.
  - `SVGPolyline`: interpreta listas de vértices de longitud arbitraria (`points`), construye un `Path2D.Double` abierto para el contorno (`stroke`) y, cuando `fill` está presente, aprovecha el cierre implícito del relleno en `Graphics2D.fill(Shape)` conforme a la especificación SVG.
  - `SVGRect`: valida `width > 0` y `height > 0`, soporta esquinas redondeadas opcionales (`rx`, `ry`) mediante `RoundRectangle2D.Double` (aplicando la regla SVG de igualar `rx`/`ry` si solo se especifica uno y limitándolos a la mitad de la dimensión).
  - `SVGEllipse`: valida `rx > 0` y `ry > 0`, calcula el rectángulo delimitador `(cx - rx, cy - ry, 2*rx, 2*ry)` y dibuja mediante `Ellipse2D.Double`.
  - `SVGText`: recibe el contenido textual capturado por SAX en `TagsHandler.characters(...)`, aplica `font-family`, `font-size`, `font-weight`/`font-style` y `fill`, y dibuja respetando que `(x, y)` corresponde a la **línea base** mediante `Graphics2D.drawString(...)`.
- **Fábrica y resiliencia (`SVGShapeFactory`):** transforma cada `Properties` de `TagsHandler` en su instancia `SVGShape` al cargar el documento (una sola vez, no en cada repintado), aplica valores predeterminados de SVG (`fill="black"` por defecto si se omite, `stroke="none"`, `stroke-width=1`, coordenadas `0`) y descarta con advertencia en `Logger` cualquier elemento con atributos inválidos sin detener la aplicación.
- **Reutilización de colores y parseo (`SVGColorParser`):** unifica la lectura de `colors.properties` (corrigiendo el carácter sobrante `)` en `darkmagenta`), soporta nombres CSS/HTML, `#RRGGBB`, `#RGB`, `0xRRGGBB`, `rgb(r,g,b)` y `none`, además de conversión segura de valores numéricos con sufijo opcional `px`.
- **Respeto estricto del orden del documento:** `TagsHandler` y `SVGDiagram` almacenan los elementos en `List` respetando el orden exacto del XML, lo que garantiza que las figuras posteriores se dibujen sobre las anteriores.

---

## 3. Diagrama de clases (Entregable 3)

![Diagrama de clases del visualizador SVG extendido](evidencias/diagrama_clases.png)

```mermaid
classDiagram
    class DisplayDiagram {
        +main(args: String[]) void
        -exportDiagram(svgFile: File, outputPng: File) void
    }
    class SVGDiagram {
        -int svgW
        -int svgH
        -ArrayList~Properties~ shapes
        -List~SVGShape~ drawableShapes
        -SVGColorParser colorParser
        +SVGDiagram(file: File)
        +getPreferredSize() Dimension
        +getDrawableShapes() List~SVGShape~
        +renderToImage() BufferedImage
        #paintComponent(g: Graphics) void
    }
    class TagsHandler {
        -Set~String~ SUPPORTED_TAGS
        -ArrayList~Properties~ shapes
        -StringBuilder textBuffer
        -boolean inTextElement
        +getShapes() ArrayList~Properties~
        +startElement(...) void
        +characters(ch: char[], start: int, length: int) void
        +endElement(...) void
    }
    class SVGColorParser {
        -Properties webColors
        +parseColor(colorString: String) Color
        +parseDouble(value: String, defaultValue: double) double
        +parseRequiredDouble(value: String) Double
        +parseFloat(value: String, defaultValue: float) float
    }
    class SVGShapeFactory {
        -SVGColorParser colorParser
        +createShape(props: Properties) SVGShape
        +parsePoints(pointsAttr: String) List~Point2D.Double~
    }
    class SVGShape {
        <<abstract>>
        -Color fillColor
        -Color strokeColor
        -float strokeWidth
        #paintShape(g2d: Graphics2D, shape: Shape) void
        +draw(g2d: Graphics2D)* void
    }
    class SVGLine {
        -double x1, y1, x2, y2
        +draw(g2d: Graphics2D) void
    }
    class SVGCircle {
        -double cx, cy, radius
        +draw(g2d: Graphics2D) void
    }
    class SVGPolyline {
        -List~Point2D.Double~ points
        +draw(g2d: Graphics2D) void
        +getPoints() List~Point2D.Double~
    }
    class SVGRect {
        -double x, y, width, height, rx, ry
        +draw(g2d: Graphics2D) void
    }
    class SVGEllipse {
        -double cx, cy, rx, ry
        +draw(g2d: Graphics2D) void
    }
    class SVGText {
        -double x, y, fontSize
        -String content, fontFamily
        -int fontStyle
        +draw(g2d: Graphics2D) void
    }

    DisplayDiagram --> SVGDiagram : crea
    SVGDiagram ..> TagsHandler : usa SAX
    SVGDiagram --> SVGColorParser : usa
    SVGDiagram ..> SVGShapeFactory : construye
    SVGDiagram "1" --> "0..*" SVGShape : dibuja en orden
    SVGShapeFactory --> SVGColorParser : usa
    SVGShapeFactory ..> SVGShape : instancia
    SVGShape <|-- SVGLine
    SVGShape <|-- SVGCircle
    SVGShape <|-- SVGPolyline
    SVGShape <|-- SVGRect
    SVGShape <|-- SVGEllipse
    SVGShape <|-- SVGText
```

---

## 4. Pruebas realizadas y evidencias de ejecución (Entregables 2 y 4)

### 4.1 Archivo de pruebas `svg/test_shapes.svg`
Se construyó `svg/test_shapes.svg` (XML válido con `xmlns="http://www.w3.org/2000/svg"` y dimensiones `800×580`) integrando:
- 3 rectángulos (`<rect>`): marco general redondeado, rectángulo amarillo estándar y rectángulo verde con esquinas redondeadas (`rx="20" ry="20"`).
- 2 elipses (`<ellipse>`): una horizontal (`rx="95" ry="45"`) y una vertical (`rx="45" ry="68"`).
- 2 polilíneas (`<polyline>`): una abierta de 5 vértices sin relleno (`fill="none"`) y otra de 4 vértices con relleno (`fill="khaki" stroke="crimson"`).
- 8 elementos de texto (`<text>`) con distintos tamaños (`14`, `15`, `16`, `22`, `26`), fuentes (`Arial`, `Georgia`, `Consolas`) y colores, incluyendo una línea de referencia en `y=510` para verificar la alineación de la línea base.
- 4 líneas (`<line>`) y 2 círculos (`<circle>`) superpuestos para verificar la funcionalidad original y el orden de dibujo.

### 4.2 Comparación: Aplicación Java vs. Navegador Web (Microsoft Edge)

![Comparación lado a lado entre la aplicación Java 2D y Microsoft Edge](evidencias/comparacion_java_vs_navegador.png)

**Prueba de regresión con el archivo original `svg/figuras.svg` (círculos, rectángulos y líneas):**

![Renderizado de svg/figuras.svg con la aplicación Java](evidencias/java_figuras.png)

### 4.3 Diferencias observadas entre Java 2D y el navegador

| Aspecto | Observación | Posible causa |
| --- | --- | --- |
| **Extremos de trazo (*line cap*)** | Los extremos de la polilínea azul y de las líneas se ven ligeramente más proyectados en Java 2D que en Edge. | `new BasicStroke(strokeWidth)` en Java 2D utiliza `CAP_SQUARE` por defecto (proyecta medio grosor en cada extremo), mientras que el estándar SVG usa `stroke-linecap="butt"` (`CAP_BUTT`). |
| **Uniones de vértices (*line join*)** | En los picos agudos del zigzag azul, la punta del ángulo varía ligeramente. | Java 2D usa `miterlimit=10.0f` por defecto frente a `stroke-miterlimit="4"` de SVG. |
| **Renderizado tipográfico** | El ancho total del texto y el suavizado de bordes difieren sutilmente en `Arial`, `Georgia` y `Consolas`. | Microsoft Edge emplea Skia + DirectWrite con ClearType y métricas CSS, mientras que Swing/Java 2D utiliza el motor de fuentes AWT (`KEY_TEXT_ANTIALIASING_ON`). |

### 4.4 Pruebas unitarias automatizadas (JUnit 5)
Se implementaron 5 pruebas automatizadas en `src/test/java/mx/unison/svg/display/SVGDiagramTest.java` ejecutadas mediante `./gradlew test` (**BUILD SUCCESSFUL**, 5/5 pruebas exitosas):
- Parseo de colores (`navy`, `darkmagenta`, `#RRGGBB`, `#RGB`, `rgb()`, `none` y color inválido).
- Carga, conteo de tipos, orden de aparición y renderizado de `svg/test_shapes.svg`.
- Interpretación y validación de `points` en `SVGPolyline`.
- Validación de dimensiones/radios y redondeo `rx`/`ry` en `SVGRect` y `SVGEllipse`.
- Resiliencia ante elementos SVG malformados (dimensiones negativas, `rx="abc"`, polilínea con un solo punto, texto en blanco) verificando que los elementos válidos se dibujen sin interrumpir la ejecución.

---

## 5. Dificultades encontradas y limitaciones

### Dificultades encontradas y resueltas
- **Defectos previos en el proyecto base:** en el `SVGDiagram` original, `strokeColor` quedaba en `null` al fallar `Color.decode` con nombres de color en `<line>`, `colors.properties` tenía un paréntesis erróneo en `darkmagenta = #8b008b)`, y `DisplayDiagram` llamaba `setVisible(true)` antes de `pack()`. Todos se corrigieron al integrar la nueva arquitectura.
- **Fragmentación de texto en SAX:** el analizador SAX puede invocar `characters(...)` múltiples veces para un mismo nodo `<text>`, por lo que se utilizó un `StringBuilder` acumulado hasta `endElement(...)`.
- **Relleno vs. contorno abierto en `polyline`:** se verificó que `Path2D.Double` sin `closePath()` rellena el área implícitamente cerrada en `fill(path)` y mantiene el trazo abierto en `draw(path)`.

### Limitaciones conocidas (dentro del alcance de la práctica)
- No se implementan hojas de estilo CSS externas ni el atributo `style="..."` inline.
- No se soportan transformaciones (`transform`), gradientes, opacidad (`fill-opacity`/`stroke-opacity`), elementos `<polygon>` ni rutas `<path>`.
- Las dimensiones admiten valores numéricos simples (y opcionalmente sufijo `px`), no unidades relativas (`%`, `em`, `cm`).

---

## 6. Respuestas a las preguntas de reflexión (Sección 9)

1. **¿Qué ventajas ofrece utilizar SAX para procesar documentos SVG?**  
   SAX procesa el XML de forma secuencial basada en eventos (*streaming*) sin construir el árbol DOM completo en memoria. Esto reduce significativamente el consumo de memoria en documentos SVG grandes, permite filtrar únicamente los elementos de interés (`line`, `circle`, `polyline`, `rect`, `ellipse`, `text`) y conserva de forma natural el orden exacto de aparición de las etiquetas.

2. **¿Qué diferencias existen entre interpretar la información geométrica de un elemento y representarlo gráficamente?**  
   *Interpretar* (parsing y construcción del modelo) consiste en leer cadenas de texto XML, convertirlas a tipos numéricos/colores, aplicar valores predeterminados y validar restricciones del dominio (por ejemplo, `width > 0`, `rx > 0` o pares de coordenadas válidos). *Representar gráficamente* (renderizado) consiste en traducir ese modelo geométrico ya validado a primitivas de la API gráfica (`Rectangle2D`, `Ellipse2D`, `Path2D`, `Font`) y enviarlas a `Graphics2D`. Separar ambas etapas evita repetir el parseo en cada repintado de Swing y mejora la mantenibilidad y facilidad de prueba.

3. **¿Cómo contribuye el polimorfismo a simplificar la representación de distintos elementos gráficos?**  
   Al definir la clase abstracta `SVGShape` con el método `draw(Graphics2D)`, `SVGDiagram.paintComponent` recorre una sola lista `List<SVGShape>` y ejecuta `shape.draw(g2d)` sin necesidad de cadenas de `if/else` ni comprobaciones de tipo (`instanceof`). Cada subclase encapsula su propia geometría y lógica de trazado, cumpliendo el principio abierto/cerrado (*Open/Closed Principle*).

4. **¿Por qué es importante conservar el orden de los elementos dentro de un documento SVG?**  
   SVG utiliza el **modelo del pintor** (*painter's model*): los elementos se dibujan secuencialmente de atrás hacia adelante en el orden en que aparecen en el XML. Si el orden se altera, un fondo (`<rect>`) podría cubrir texto o figuras que debían quedar al frente, cambiando completamente la imagen resultante.

5. **¿Qué modificaciones serían necesarias para incorporar nuevos elementos como `circle`, `polygon` o `path`?**  
   Gracias al diseño polimórfico, incorporar un nuevo elemento (por ejemplo, `polygon` o `path`) requiere cambios acotados y localizados:
   - Agregar el nombre de la etiqueta al conjunto `SUPPORTED_TAGS` en `TagsHandler`.
   - Crear una nueva subclase de `SVGShape` (por ejemplo, `SVGPolygon` usando `Path2D.Double` con `closePath()`, o `SVGPath` interpretando comandos `M`, `L`, `C`, `Z`).
   - Registrar su creación en `SVGShapeFactory.createShape(...)`.  
   No es necesario modificar `SVGDiagram.paintComponent(...)` ni las clases de las demás figuras.
