package mx.unison.svg.display.shapes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/**
 * Representación gráfica de un elemento SVG {@code <ellipse>}.
 */
public class SVGEllipse extends SVGShape {

  private final double cx;
  private final double cy;
  private final double rx;
  private final double ry;

  /**
   * Crea una elipse SVG definida por su centro y sus radios horizontal y vertical.
   *
   * @param cx coordenada X del centro
   * @param cy coordenada Y del centro
   * @param rx radio horizontal (debe ser mayor que cero)
   * @param ry radio vertical (debe ser mayor que cero)
   * @param fillColor color de relleno o {@code null}
   * @param strokeColor color de contorno o {@code null}
   * @param strokeWidth grosor del contorno
   * @throws IllegalArgumentException si {@code rx <= 0} o {@code ry <= 0}
   */
  public SVGEllipse(
      double cx,
      double cy,
      double rx,
      double ry,
      Color fillColor,
      Color strokeColor,
      float strokeWidth) {
    super(fillColor, strokeColor, strokeWidth);
    if (rx <= 0 || ry <= 0) {
      throw new IllegalArgumentException(
          "Los radios de la elipse deben ser mayores que cero: rx=" + rx + ", ry=" + ry);
    }
    this.cx = cx;
    this.cy = cy;
    this.rx = rx;
    this.ry = ry;
  }

  /**
   * Calcula la región rectangular delimitadora y dibuja la elipse con Java 2D.
   *
   * @param g2d contexto gráfico Java 2D
   */
  @Override
  public void draw(Graphics2D g2d) {
    Ellipse2D ellipse = new Ellipse2D.Double(cx - rx, cy - ry, rx * 2.0, ry * 2.0);
    paintShape(g2d, ellipse);
  }

  /** @return coordenada X del centro */
  public double getCx() {
    return cx;
  }

  /** @return coordenada Y del centro */
  public double getCy() {
    return cy;
  }

  /** @return radio horizontal */
  public double getRx() {
    return rx;
  }

  /** @return radio vertical */
  public double getRy() {
    return ry;
  }
}
