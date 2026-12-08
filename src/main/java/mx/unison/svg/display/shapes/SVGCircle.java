package mx.unison.svg.display.shapes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/**
 * Representación gráfica de un elemento SVG {@code <circle>}.
 */
public class SVGCircle extends SVGShape {

  private final double cx;
  private final double cy;
  private final double radius;

  /**
   * Crea un círculo SVG definido por su centro y radio.
   *
   * @param cx coordenada X del centro
   * @param cy coordenada Y del centro
   * @param radius radio del círculo (debe ser mayor que cero)
   * @param fillColor color de relleno o {@code null}
   * @param strokeColor color de contorno o {@code null}
   * @param strokeWidth grosor del contorno
   * @throws IllegalArgumentException si {@code radius <= 0}
   */
  public SVGCircle(
      double cx,
      double cy,
      double radius,
      Color fillColor,
      Color strokeColor,
      float strokeWidth) {
    super(fillColor, strokeColor, strokeWidth);
    if (radius <= 0) {
      throw new IllegalArgumentException("El radio del círculo debe ser mayor que cero: " + radius);
    }
    this.cx = cx;
    this.cy = cy;
    this.radius = radius;
  }

  /**
   * Dibuja el círculo sobre el contexto Java 2D.
   *
   * @param g2d contexto gráfico Java 2D
   */
  @Override
  public void draw(Graphics2D g2d) {
    Ellipse2D circle = new Ellipse2D.Double(cx - radius, cy - radius, radius * 2.0, radius * 2.0);
    paintShape(g2d, circle);
  }

  /** @return coordenada X del centro */
  public double getCx() {
    return cx;
  }

  /** @return coordenada Y del centro */
  public double getCy() {
    return cy;
  }

  /** @return radio del círculo */
  public double getRadius() {
    return radius;
  }
}
