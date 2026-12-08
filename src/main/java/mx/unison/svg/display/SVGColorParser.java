package mx.unison.svg.display;

import java.awt.Color;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Utilidad reutilizable para interpretar colores y valores numéricos de atributos SVG.
 *
 * <p>Soporta nombres de colores HTML/CSS definidos en {@code colors.properties}, códigos
 * hexadecimales ({@code #RGB} y {@code #RRGGBB}), notación {@code 0xRRGGBB} y formato funcional
 * {@code rgb(r, g, b)}.
 */
public final class SVGColorParser {

  private static final Logger LOG = Logger.getLogger(SVGColorParser.class.getName());

  private final Properties webColors;

  /**
   * Crea un intérprete de colores cargando el catálogo desde {@code colors.properties}.
   */
  public SVGColorParser() {
    this.webColors = new Properties();
    loadColors();
  }

  private void loadColors() {
    File file = new File(System.getProperty("user.dir"), "colors.properties");
    if (!file.exists()) {
      LOG.warning("No se encontró colors.properties en: " + file.getAbsolutePath());
      return;
    }
    try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
      webColors.load(reader);
    } catch (IOException ex) {
      LOG.severe("Error al cargar colors.properties: " + ex.getMessage());
    }
  }

  /**
   * Interpreta una cadena de color SVG y devuelve su equivalente {@link Color}.
   *
   * <p>Si el valor es {@code null}, vacío, {@code "none"} o {@code "transparent"}, retorna
   * {@code null} para indicar ausencia de color.
   *
   * @param colorString valor del atributo {@code fill} o {@code stroke}
   * @return objeto {@link Color} correspondiente, o {@code null} si es {@code none} o inválido
   */
  public Color parseColor(String colorString) {
    if (colorString == null) {
      return null;
    }
    String normalized = colorString.trim().toLowerCase();
    if (normalized.isEmpty() || normalized.equals("none") || normalized.equals("transparent")) {
      return null;
    }

    if (normalized.startsWith("rgb(") && normalized.endsWith(")")) {
      return parseRgb(normalized);
    }

    String hex;
    if (normalized.startsWith("#")) {
      hex = normalized.substring(1).trim();
    } else if (normalized.startsWith("0x")) {
      hex = normalized.substring(2).trim();
    } else {
      String propValue = webColors.getProperty(normalized);
      if (propValue == null) {
        LOG.warning("Color SVG desconocido: " + colorString);
        return null;
      }
      hex = propValue.trim();
      if (hex.startsWith("#")) {
        hex = hex.substring(1);
      }
    }

    hex = hex.replaceAll("[^0-9a-fA-F]", "");
    if (hex.length() == 3) {
      hex =
          ""
              + hex.charAt(0)
              + hex.charAt(0)
              + hex.charAt(1)
              + hex.charAt(1)
              + hex.charAt(2)
              + hex.charAt(2);
    }

    if (hex.length() != 6) {
      LOG.warning("Formato hexadecimal inválido para color: " + colorString);
      return null;
    }

    try {
      int r = Integer.parseInt(hex.substring(0, 2), 16);
      int g = Integer.parseInt(hex.substring(2, 4), 16);
      int b = Integer.parseInt(hex.substring(4, 6), 16);
      return new Color(r, g, b);
    } catch (NumberFormatException ex) {
      LOG.warning("Error al convertir color hexadecimal '" + colorString + "': " + ex.getMessage());
      return null;
    }
  }

  private Color parseRgb(String rgbString) {
    String inside = rgbString.substring(4, rgbString.length() - 1).trim();
    String[] parts = inside.split(",");
    if (parts.length != 3) {
      LOG.warning("Formato rgb() inválido: " + rgbString);
      return null;
    }
    try {
      int r = clampChannel(Integer.parseInt(parts[0].trim()));
      int g = clampChannel(Integer.parseInt(parts[1].trim()));
      int b = clampChannel(Integer.parseInt(parts[2].trim()));
      return new Color(r, g, b);
    } catch (NumberFormatException ex) {
      LOG.warning("Valores numéricos inválidos en rgb(): " + rgbString);
      return null;
    }
  }

  private static int clampChannel(int value) {
    return Math.max(0, Math.min(255, value));
  }

  /**
   * Convierte un atributo numérico SVG (opcionalmente con sufijo {@code px}) a {@code double}.
   *
   * @param value texto del atributo
   * @param defaultValue valor predeterminado si el atributo es nulo o inválido
   * @return número interpretado o {@code defaultValue}
   */
  public static double parseDouble(String value, double defaultValue) {
    if (value == null || value.isBlank()) {
      return defaultValue;
    }
    String cleaned = value.trim().replaceAll("(?i)px$", "").trim();
    try {
      double parsed = Double.parseDouble(cleaned);
      return Double.isFinite(parsed) ? parsed : defaultValue;
    } catch (NumberFormatException ex) {
      LOG.warning("Valor numérico inválido: '" + value + "'. Se usará " + defaultValue);
      return defaultValue;
    }
  }

  /**
   * Convierte un atributo numérico obligatorio SVG a {@link Double}.
   *
   * @param value texto del atributo
   * @return valor numérico o {@code null} si falta o no es válido
   */
  public static Double parseRequiredDouble(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    String cleaned = value.trim().replaceAll("(?i)px$", "").trim();
    try {
      double parsed = Double.parseDouble(cleaned);
      return Double.isFinite(parsed) ? parsed : null;
    } catch (NumberFormatException ex) {
      return null;
    }
  }

  /**
   * Convierte un atributo numérico SVG a {@code float}.
   *
   * @param value texto del atributo
   * @param defaultValue valor predeterminado si el atributo es nulo o inválido
   * @return número interpretado o {@code defaultValue}
   */
  public static float parseFloat(String value, float defaultValue) {
    return (float) parseDouble(value, defaultValue);
  }
}
