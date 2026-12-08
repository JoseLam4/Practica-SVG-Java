package mx.unison.svg.display.shapes;

import java.awt.Color;
import java.awt.Font;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;
import mx.unison.svg.display.SVGColorParser;

/**
 * Fábrica encargada de transformar las propiedades extraídas por SAX ({@link Properties}) en
 * instancias concretas de {@link SVGShape}.
 *
 * <p>Valida los atributos geométricos y de estilo, aplica valores predeterminados de SVG cuando un
 * atributo está ausente y descarta de forma segura elementos con datos inválidos sin interrumpir la
 * ejecución de la aplicación.
 */
public final class SVGShapeFactory {

  private static final Logger LOG = Logger.getLogger(SVGShapeFactory.class.getName());
  private static final float DEFAULT_STROKE_WIDTH = 1.0f;
  private static final float DEFAULT_FONT_SIZE = 16.0f;

  private final SVGColorParser colorParser;

  /**
   * Crea una fábrica de figuras utilizando el intérprete de colores indicado.
   *
   * @param colorParser intérprete de colores SVG
   */
  public SVGShapeFactory(SVGColorParser colorParser) {
    this.colorParser = colorParser;
  }

  /**
   * Construye el objeto {@link SVGShape} correspondiente al mapa de propiedades del elemento SVG.
   *
   * @param props atributos del elemento recolectados por {@code TagsHandler}
   * @return instancia de {@link SVGShape} o {@code null} si el tipo no está soportado o sus datos
   *     son inválidos
   */
  public SVGShape createShape(Properties props) {
    if (props == null) {
      return null;
    }
    String type = props.getProperty("type");
    if (type == null || type.isBlank()) {
      return null;
    }

    try {
      switch (type.toLowerCase()) {
        case "line":
          return createLine(props);
        case "circle":
          return createCircle(props);
        case "polyline":
          return createPolyline(props);
        case "rect":
          return createRect(props);
        case "ellipse":
          return createEllipse(props);
        case "text":
          return createText(props);
        default:
          LOG.fine("Elemento SVG no soportado: " + type);
          return null;
      }
    } catch (IllegalArgumentException ex) {
      LOG.warning("Elemento <" + type + "> omitido por datos inválidos: " + ex.getMessage());
      return null;
    }
  }

  private SVGLine createLine(Properties props) {
    double x1 = SVGColorParser.parseDouble(props.getProperty("x1"), 0.0);
    double y1 = SVGColorParser.parseDouble(props.getProperty("y1"), 0.0);
    double x2 = SVGColorParser.parseDouble(props.getProperty("x2"), 0.0);
    double y2 = SVGColorParser.parseDouble(props.getProperty("y2"), 0.0);
    Color stroke = resolveStrokeColor(props);
    float strokeWidth = resolveStrokeWidth(props);
    return new SVGLine(x1, y1, x2, y2, stroke, strokeWidth);
  }

  private SVGCircle createCircle(Properties props) {
    double cx = SVGColorParser.parseDouble(props.getProperty("cx"), 0.0);
    double cy = SVGColorParser.parseDouble(props.getProperty("cy"), 0.0);
    Double r = SVGColorParser.parseRequiredDouble(props.getProperty("r"));
    if (r == null) {
      throw new IllegalArgumentException("Atributo obligatorio 'r' ausente o no numérico.");
    }
    return new SVGCircle(cx, cy, r, resolveFillColor(props), resolveStrokeColor(props),
        resolveStrokeWidth(props));
  }

  private SVGPolyline createPolyline(Properties props) {
    String pointsAttr = props.getProperty("points");
    List<Point2D.Double> points = parsePoints(pointsAttr);
    return new SVGPolyline(
        points, resolveFillColor(props), resolveStrokeColor(props), resolveStrokeWidth(props));
  }

  private SVGRect createRect(Properties props) {
    double x = SVGColorParser.parseDouble(props.getProperty("x"), 0.0);
    double y = SVGColorParser.parseDouble(props.getProperty("y"), 0.0);
    Double width = SVGColorParser.parseRequiredDouble(props.getProperty("width"));
    Double height = SVGColorParser.parseRequiredDouble(props.getProperty("height"));
    if (width == null || height == null) {
      throw new IllegalArgumentException(
          "Atributos obligatorios 'width' o 'height' ausentes o no numéricos.");
    }
    double rx = SVGColorParser.parseDouble(props.getProperty("rx"), 0.0);
    double ry = SVGColorParser.parseDouble(props.getProperty("ry"), 0.0);
    return new SVGRect(
        x, y, width, height, rx, ry, resolveFillColor(props), resolveStrokeColor(props),
        resolveStrokeWidth(props));
  }

  private SVGEllipse createEllipse(Properties props) {
    double cx = SVGColorParser.parseDouble(props.getProperty("cx"), 0.0);
    double cy = SVGColorParser.parseDouble(props.getProperty("cy"), 0.0);
    Double rx = SVGColorParser.parseRequiredDouble(props.getProperty("rx"));
    Double ry = SVGColorParser.parseRequiredDouble(props.getProperty("ry"));
    if (rx == null || ry == null) {
      throw new IllegalArgumentException(
          "Atributos obligatorios 'rx' o 'ry' ausentes o no numéricos.");
    }
    return new SVGEllipse(
        cx, cy, rx, ry, resolveFillColor(props), resolveStrokeColor(props),
        resolveStrokeWidth(props));
  }

  private SVGText createText(Properties props) {
    double x = SVGColorParser.parseDouble(props.getProperty("x"), 0.0);
    double y = SVGColorParser.parseDouble(props.getProperty("y"), 0.0);
    String content = props.getProperty("textContent");
    String fontFamily = props.getProperty("font-family", Font.SANS_SERIF);
    float fontSize = SVGColorParser.parseFloat(props.getProperty("font-size"), DEFAULT_FONT_SIZE);
    int fontStyle = resolveFontStyle(props.getProperty("font-weight"),
        props.getProperty("font-style"));
    return new SVGText(
        x,
        y,
        content,
        fontFamily,
        fontSize,
        fontStyle,
        resolveFillColor(props),
        resolveStrokeColor(props),
        resolveStrokeWidth(props));
  }

  /**
   * Interpreta el atributo SVG {@code points} en una lista ordenada de vértices.
   *
   * <p>Admite pares separados por comas y/o espacios (por ejemplo,
   * {@code "50,50 100,100 150,50"} o {@code "50 50 100 100"}).
   *
   * @param pointsAttr cadena del atributo {@code points}
   * @return lista de vértices parseados
   * @throws IllegalArgumentException si la cadena es nula, impar o contiene valores no numéricos
   */
  public static List<Point2D.Double> parsePoints(String pointsAttr) {
    if (pointsAttr == null || pointsAttr.isBlank()) {
      throw new IllegalArgumentException("El atributo 'points' está vacío o ausente.");
    }
    String[] tokens = pointsAttr.trim().split("[\\s,]+");
    if (tokens.length < 4 || tokens.length % 2 != 0) {
      throw new IllegalArgumentException(
          "El atributo 'points' debe contener al menos 2 pares de coordenadas (x,y): '"
              + pointsAttr
              + "'");
    }
    List<Point2D.Double> points = new ArrayList<>(tokens.length / 2);
    for (int i = 0; i < tokens.length; i += 2) {
      Double x = SVGColorParser.parseRequiredDouble(tokens[i]);
      Double y = SVGColorParser.parseRequiredDouble(tokens[i + 1]);
      if (x == null || y == null) {
        throw new IllegalArgumentException(
            "Coordenada inválida en 'points': (" + tokens[i] + ", " + tokens[i + 1] + ")");
      }
      points.add(new Point2D.Double(x, y));
    }
    return points;
  }

  private Color resolveFillColor(Properties props) {
    String fillAttr = props.getProperty("fill");
    if (fillAttr == null) {
      // Según la especificación SVG, el relleno predeterminado es negro.
      return Color.BLACK;
    }
    return colorParser.parseColor(fillAttr);
  }

  private Color resolveStrokeColor(Properties props) {
    String strokeAttr = props.getProperty("stroke");
    if (strokeAttr == null) {
      return null;
    }
    return colorParser.parseColor(strokeAttr);
  }

  private float resolveStrokeWidth(Properties props) {
    float width =
        SVGColorParser.parseFloat(props.getProperty("stroke-width"), DEFAULT_STROKE_WIDTH);
    return width < 0.0f ? DEFAULT_STROKE_WIDTH : width;
  }

  private int resolveFontStyle(String fontWeight, String fontStyleAttr) {
    int style = Font.PLAIN;
    if (fontWeight != null && fontWeight.trim().equalsIgnoreCase("bold")) {
      style |= Font.BOLD;
    }
    if (fontStyleAttr != null && fontStyleAttr.trim().equalsIgnoreCase("italic")) {
      style |= Font.ITALIC;
    }
    return style;
  }
}
