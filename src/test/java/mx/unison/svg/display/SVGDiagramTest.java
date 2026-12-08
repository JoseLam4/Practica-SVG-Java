package mx.unison.svg.display;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import mx.unison.svg.display.shapes.SVGCircle;
import mx.unison.svg.display.shapes.SVGEllipse;
import mx.unison.svg.display.shapes.SVGLine;
import mx.unison.svg.display.shapes.SVGPolyline;
import mx.unison.svg.display.shapes.SVGRect;
import mx.unison.svg.display.shapes.SVGShape;
import mx.unison.svg.display.shapes.SVGShapeFactory;
import mx.unison.svg.display.shapes.SVGText;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pruebas unitarias para el procesamiento SAX, validación de atributos y renderizado Java 2D de
 * los elementos SVG soportados.
 */
class SVGDiagramTest {

  @Test
  void testColorParserSupportsNamedHexRgbAndNone() {
    SVGColorParser parser = new SVGColorParser();
    assertEquals(new Color(0x00, 0x00, 0x80), parser.parseColor("navy"));
    assertEquals(new Color(0x8b, 0x00, 0x8b), parser.parseColor("darkmagenta"));
    assertEquals(new Color(0xff, 0x00, 0xaa), parser.parseColor("#ff00aa"));
    assertEquals(new Color(0xff, 0x00, 0x00), parser.parseColor("#f00"));
    assertEquals(new Color(10, 20, 30), parser.parseColor("rgb(10, 20, 30)"));
    assertNull(parser.parseColor("none"));
    assertNull(parser.parseColor("color_inexistente"));
  }

  @Test
  void testLoadAndRenderTestShapesSvg() {
    File svgFile = new File("svg/test_shapes.svg");
    assertTrue(svgFile.exists(), "Debe existir svg/test_shapes.svg");

    SVGDiagram diagram = new SVGDiagram(svgFile);
    assertEquals(800, diagram.getPreferredSize().width);
    assertEquals(580, diagram.getPreferredSize().height);

    List<SVGShape> shapes = diagram.getDrawableShapes();
    assertTrue(shapes.stream().filter(SVGRect.class::isInstance).count() >= 2);
    assertTrue(shapes.stream().filter(SVGEllipse.class::isInstance).count() >= 2);
    assertTrue(shapes.stream().filter(SVGPolyline.class::isInstance).count() >= 2);
    assertTrue(shapes.stream().filter(SVGText.class::isInstance).count() >= 2);
    assertTrue(shapes.stream().filter(SVGLine.class::isInstance).count() >= 1);
    assertTrue(shapes.stream().filter(SVGCircle.class::isInstance).count() >= 1);

    // Verificar orden de aparición: el primer elemento es el marco <rect>
    assertInstanceOf(SVGRect.class, shapes.get(0));
    assertInstanceOf(SVGText.class, shapes.get(1));

    // Renderizar sin excepciones y verificar imagen no vacía
    BufferedImage img = diagram.renderToImage();
    assertEquals(800, img.getWidth());
    assertEquals(580, img.getHeight());
  }

  @Test
  void testPolylineParsingAndValidation() {
    SVGShapeFactory factory = new SVGShapeFactory(new SVGColorParser());
    Properties valid = new Properties();
    valid.setProperty("type", "polyline");
    valid.setProperty("points", "50,50 100,100 150,50 200,100");
    valid.setProperty("fill", "none");
    valid.setProperty("stroke", "blue");
    valid.setProperty("stroke-width", "3");

    SVGShape shape = factory.createShape(valid);
    SVGPolyline polyline = assertInstanceOf(SVGPolyline.class, shape);
    assertEquals(4, polyline.getPoints().size());
    assertNull(polyline.getFillColor());
    assertEquals(Color.BLUE, polyline.getStrokeColor());
    assertEquals(3.0f, polyline.getStrokeWidth());

    // Coordenadas impares -> descartada de forma segura
    Properties invalid = new Properties();
    invalid.setProperty("type", "polyline");
    invalid.setProperty("points", "50,50 100");
    assertNull(factory.createShape(invalid));
  }

  @Test
  void testRectAndEllipseValidation() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new SVGRect(0, 0, -10, 50, 0, 0, Color.YELLOW, Color.BLACK, 1f));
    assertThrows(
        IllegalArgumentException.class,
        () -> new SVGEllipse(100, 100, 0, 50, Color.BLUE, Color.BLACK, 1f));

    SVGRect rounded = new SVGRect(10, 20, 100, 60, 15, 0, Color.GREEN, Color.BLACK, 2f);
    assertEquals(15.0, rounded.getRx());
    assertEquals(15.0, rounded.getRy(), "Si solo se indica rx, ry debe igualarse a rx");
  }

  @Test
  void testInvalidElementsDoNotCrashApplication(@TempDir Path tempDir) throws Exception {
    String svgWithErrors =
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
            + "<svg width=\"300\" height=\"200\" xmlns=\"http://www.w3.org/2000/svg\">\n"
            + "  <rect x=\"10\" y=\"10\" width=\"-50\" height=\"30\" fill=\"red\"/>\n"
            + "  <ellipse cx=\"50\" cy=\"50\" rx=\"abc\" ry=\"20\" fill=\"blue\"/>\n"
            + "  <polyline points=\"10,10\" stroke=\"black\"/>\n"
            + "  <text x=\"10\" y=\"50\">   </text>\n"
            + "  <rect x=\"20\" y=\"20\" width=\"100\" height=\"50\" fill=\"gold\"/>\n"
            + "  <text x=\"25\" y=\"50\" font-family=\"Arial\" font-size=\"14\">Texto válido</text>\n"
            + "</svg>\n";
    Path file = tempDir.resolve("mixed_invalid.svg");
    Files.writeString(file, svgWithErrors, StandardCharsets.UTF_8);

    SVGDiagram diagram = new SVGDiagram(file.toFile());
    assertEquals(2, diagram.getDrawableShapes().size());
    assertInstanceOf(SVGRect.class, diagram.getDrawableShapes().get(0));
    SVGText text = assertInstanceOf(SVGText.class, diagram.getDrawableShapes().get(1));
    assertEquals("Texto válido", text.getContent());
    assertNotNull(diagram.renderToImage());
  }
}
