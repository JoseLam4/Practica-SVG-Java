package mx.unison.svg.display.shapes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;

/**
 * Abstracción común para todos los elementos gráficos SVG representables mediante Java 2D.
 *
 * <p>Encapsula los atributos de estilo compartidos ({@code fill}, {@code stroke} y
 * {@code stroke-width}) y define el contrato polimórfico {@link #draw(Graphics2D)}.
 */
public abstract class SVGShape {

  private final Color fillColor;
  private final Color strokeColor;
  private final float strokeWidth;

  /**
   * Inicializa los atributos de estilo comunes de una figura SVG.
   *
   * @param fillColor color de relleno, o {@code null} si {@code fill="none"}
   * @param strokeColor color de contorno, o {@code null} si no tiene contorno
   * @param strokeWidth grosor del contorno en píxeles (si es menor o igual a 0, no se traza)
   */
  protected SVGShape(Color fillColor, Color strokeColor, float strokeWidth) {
    this.fillColor = fillColor;
    this.strokeColor = strokeColor;
    this.strokeWidth = Math.max(0.0f, strokeWidth);
  }

  /**
   * Obtiene el color de relleno configurado.
   *
   * @return color de relleno o {@code null} si no tiene relleno
   */
  public Color getFillColor() {
    return fillColor;
  }

  /**
   * Obtiene el color de contorno configurado.
   *
   * @return color de contorno o {@code null} si no tiene contorno
   */
  public Color getStrokeColor() {
    return strokeColor;
  }

  /**
   * Obtiene el grosor del contorno.
   *
   * @return grosor del trazo en píxeles
   */
  public float getStrokeWidth() {
    return strokeWidth;
  }

  /**
   * Dibuja una figura Java 2D aplicando primero el relleno (si existe) y después el contorno (si
   * existe y su grosor es mayor que cero).
   *
   * @param g2d contexto gráfico Java 2D
   * @param shape geometría a dibujar
   */
  protected void paintShape(Graphics2D g2d, Shape shape) {
    if (fillColor != null) {
      g2d.setColor(fillColor);
      g2d.fill(shape);
    }
    if (strokeColor != null && strokeWidth > 0.0f) {
      g2d.setColor(strokeColor);
      g2d.setStroke(new BasicStroke(strokeWidth));
      g2d.draw(shape);
    }
  }

  /**
   * Representa gráficamente el elemento SVG sobre el contexto Java 2D proporcionado.
   *
   * @param g2d contexto gráfico Java 2D
   */
  public abstract void draw(Graphics2D g2d);
}
