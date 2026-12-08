package mx.unison.svg.display.shapes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Representación gráfica de un elemento SVG {@code <rect>}, con soporte opcional para esquinas
 * redondeadas mediante los atributos {@code rx} y {@code ry}.
 */
public class SVGRect extends SVGShape {

  private final double x;
  private final double y;
  private final double width;
  private final double height;
  private final double rx;
  private final double ry;

  /**
   * Crea un rectángulo SVG validando sus dimensiones y radios de esquina.
   *
   * @param x coordenada X de la esquina superior izquierda
   * @param y coordenada Y de la esquina superior izquierda
   * @param width ancho del rectángulo (debe ser mayor que cero)
   * @param height alto del rectángulo (debe ser mayor que cero)
   * @param rx radio horizontal opcional para esquinas redondeadas (0 o mayor)
   * @param ry radio vertical opcional para esquinas redondeadas (0 o mayor)
   * @param fillColor color de relleno o {@code null}
   * @param strokeColor color de contorno o {@code null}
   * @param strokeWidth grosor del contorno
   * @throws IllegalArgumentException si {@code width <= 0} o {@code height <= 0}
   */
  public SVGRect(
      double x,
      double y,
      double width,
      double height,
      double rx,
      double ry,
      Color fillColor,
      Color strokeColor,
      float strokeWidth) {
    super(fillColor, strokeColor, strokeWidth);
    if (width <= 0 || height <= 0) {
      throw new IllegalArgumentException(
          "Las dimensiones del rectángulo deben ser mayores que cero: width="
              + width
              + ", height="
              + height);
    }
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;

    double effRx = Math.max(0.0, rx);
    double effRy = Math.max(0.0, ry);
    if (effRx > 0 && effRy == 0) {
      effRy = effRx;
    } else if (effRy > 0 && effRx == 0) {
      effRx = effRy;
    }
    this.rx = Math.min(effRx, width / 2.0);
    this.ry = Math.min(effRy, height / 2.0);
  }

  /**
   * Dibuja el rectángulo (o rectángulo con esquinas redondeadas) sobre el contexto Java 2D.
   *
   * @param g2d contexto gráfico Java 2D
   */
  @Override
  public void draw(Graphics2D g2d) {
    Shape rect =
        (rx > 0.0 || ry > 0.0)
            ? new RoundRectangle2D.Double(x, y, width, height, rx * 2.0, ry * 2.0)
            : new Rectangle2D.Double(x, y, width, height);
    paintShape(g2d, rect);
  }

  /** @return coordenada X */
  public double getX() {
    return x;
  }

  /** @return coordenada Y */
  public double getY() {
    return y;
  }

  /** @return ancho del rectángulo */
  public double getWidth() {
    return width;
  }

  /** @return alto del rectángulo */
  public double getHeight() {
    return height;
  }

  /** @return radio horizontal de redondeo */
  public double getRx() {
    return rx;
  }

  /** @return radio vertical de redondeo */
  public double getRy() {
    return ry;
  }
}
