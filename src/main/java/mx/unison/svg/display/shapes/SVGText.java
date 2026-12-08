package mx.unison.svg.display.shapes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.font.GlyphVector;

/**
 * Representación gráfica de un elemento SVG {@code <text>}.
 *
 * <p>Las coordenadas {@code (x, y)} establecen el punto de inicio sobre la línea base del texto,
 * coincidiendo con la convención de {@link Graphics2D#drawString(String, float, float)}.
 */
public class SVGText extends SVGShape {

  private final double x;
  private final double y;
  private final String content;
  private final String fontFamily;
  private final float fontSize;
  private final int fontStyle;

  /**
   * Crea un elemento de texto SVG.
   *
   * @param x coordenada X del inicio del texto
   * @param y coordenada Y de la línea base del texto
   * @param content texto a mostrar
   * @param fontFamily familia tipográfica (por ejemplo, {@code "Arial"})
   * @param fontSize tamaño de fuente en píxeles (debe ser mayor que cero)
   * @param fontStyle estilo de fuente Java AWT ({@link Font#PLAIN}, {@link Font#BOLD}, etc.)
   * @param fillColor color de relleno del texto o {@code null}
   * @param strokeColor color opcional del contorno del texto o {@code null}
   * @param strokeWidth grosor del contorno
   * @throws IllegalArgumentException si el contenido está vacío o {@code fontSize <= 0}
   */
  public SVGText(
      double x,
      double y,
      String content,
      String fontFamily,
      float fontSize,
      int fontStyle,
      Color fillColor,
      Color strokeColor,
      float strokeWidth) {
    super(fillColor, strokeColor, strokeWidth);
    if (content == null || content.isBlank()) {
      throw new IllegalArgumentException("El contenido del elemento <text> no puede estar vacío.");
    }
    if (fontSize <= 0) {
      throw new IllegalArgumentException(
          "El tamaño de fuente debe ser mayor que cero: " + fontSize);
    }
    this.x = x;
    this.y = y;
    this.content = content;
    this.fontFamily = (fontFamily == null || fontFamily.isBlank()) ? Font.SANS_SERIF : fontFamily;
    this.fontSize = fontSize;
    this.fontStyle = fontStyle;
  }

  /**
   * Dibuja el texto en el contexto Java 2D respetando la línea base {@code (x, y)}.
   *
   * @param g2d contexto gráfico Java 2D
   */
  @Override
  public void draw(Graphics2D g2d) {
    Font font = new Font(fontFamily, fontStyle, Math.max(1, Math.round(fontSize)))
        .deriveFont(fontSize);
    g2d.setFont(font);

    if (getFillColor() != null) {
      g2d.setColor(getFillColor());
      g2d.drawString(content, (float) x, (float) y);
    }

    if (getStrokeColor() != null && getStrokeWidth() > 0.0f) {
      GlyphVector gv = font.createGlyphVector(g2d.getFontRenderContext(), content);
      Shape outline = gv.getOutline((float) x, (float) y);
      g2d.setColor(getStrokeColor());
      g2d.setStroke(new BasicStroke(getStrokeWidth()));
      g2d.draw(outline);
    }
  }

  /** @return coordenada X */
  public double getX() {
    return x;
  }

  /** @return coordenada Y (línea base) */
  public double getY() {
    return y;
  }

  /** @return texto contenido */
  public String getContent() {
    return content;
  }

  /** @return familia tipográfica */
  public String getFontFamily() {
    return fontFamily;
  }

  /** @return tamaño de fuente */
  public float getFontSize() {
    return fontSize;
  }
}
