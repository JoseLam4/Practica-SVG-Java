package mx.unison.svg.display.shapes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;

/**
 * Representación gráfica de un elemento SVG {@code <line>}.
 */
public class SVGLine extends SVGShape {

  private final double x1;
  private final double y1;
  private final double x2;
  private final double y2;

  /**
   * Crea un segmento de línea SVG entre dos puntos.
   *
   * @param x1 coordenada X inicial
   * @param y1 coordenada Y inicial
   * @param x2 coordenada X final
   * @param y2 coordenada Y final
   * @param strokeColor color del trazo
   * @param strokeWidth grosor del trazo
   */
  public SVGLine(
      double x1, double y1, double x2, double y2, Color strokeColor, float strokeWidth) {
    super(null, strokeColor, strokeWidth);
    this.x1 = x1;
    this.y1 = y1;
    this.x2 = x2;
    this.y2 = y2;
  }

  /**
   * Dibuja la línea sobre el contexto Java 2D.
   *
   * @param g2d contexto gráfico Java 2D
   */
  @Override
  public void draw(Graphics2D g2d) {
    paintShape(g2d, new Line2D.Double(x1, y1, x2, y2));
  }

  /** @return coordenada X inicial */
  public double getX1() {
    return x1;
  }

  /** @return coordenada Y inicial */
  public double getY1() {
    return y1;
  }

  /** @return coordenada X final */
  public double getX2() {
    return x2;
  }

  /** @return coordenada Y final */
  public double getY2() {
    return y2;
  }
}
