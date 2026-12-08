package mx.unison.svg.display.shapes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.Collections;
import java.util.List;

/**
 * Representación gráfica de un elemento SVG {@code <polyline>}, compuesto por una secuencia de
 * segmentos conectados.
 *
 * <p>El contorno permanece abierto al trazar el borde ({@code stroke}); si se especifica un
 * relleno ({@code fill}), Java 2D cierra implícitamente la región interior tal como lo establece
 * la especificación SVG.
 */
public class SVGPolyline extends SVGShape {

  private final List<Point2D.Double> points;

  /**
   * Crea una polilínea SVG a partir de su lista de vértices.
   *
   * @param points lista ordenada de al menos dos vértices
   * @param fillColor color de relleno o {@code null} si {@code fill="none"}
   * @param strokeColor color del contorno o {@code null}
   * @param strokeWidth grosor del contorno
   * @throws IllegalArgumentException si {@code points} es nulo o contiene menos de dos vértices
   */
  public SVGPolyline(
      List<Point2D.Double> points, Color fillColor, Color strokeColor, float strokeWidth) {
    super(fillColor, strokeColor, strokeWidth);
    if (points == null || points.size() < 2) {
      throw new IllegalArgumentException(
          "Una polilínea requiere al menos 2 vértices.");
    }
    this.points = List.copyOf(points);
  }

  /**
   * Dibuja la polilínea mediante {@link Path2D.Double} sobre el contexto Java 2D.
   *
   * @param g2d contexto gráfico Java 2D
   */
  @Override
  public void draw(Graphics2D g2d) {
    Path2D.Double path = new Path2D.Double();
    Point2D.Double first = points.get(0);
    path.moveTo(first.x, first.y);
    for (int i = 1; i < points.size(); i++) {
      Point2D.Double pt = points.get(i);
      path.lineTo(pt.x, pt.y);
    }
    paintShape(g2d, path);
  }

  /**
   * Retorna la lista inmutable de vértices de la polilínea.
   *
   * @return lista de puntos
   */
  public List<Point2D.Double> getPoints() {
    return Collections.unmodifiableList(points);
  }
}
