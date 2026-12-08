package mx.unison.svg.display;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la interfaz gráfica Swing para visualizar archivos SVG.
 */
public class DisplayDiagram {

  /**
   * Inicia el visualizador SVG para el archivo indicado por línea de comandos.
   *
   * <p>Uso estándar: {@code java mx.unison.svg.display.DisplayDiagram <archivo.svg>}<br>
   * Uso opcional para exportar captura PNG: {@code java mx.unison.svg.display.DisplayDiagram
   * <archivo.svg> --export <salida.png>}
   *
   * @param args argumentos de línea de comandos
   */
  public static void main(String[] args) {
    if (args.length != 1 && !(args.length == 3 && "--export".equals(args[1]))) {
      System.out.println("Usage: java DisplayDiagram <svg-file> [--export <output.png>]");
      System.exit(1);
    }

    File file = new File(args[0]);
    if (!file.exists() || !file.isFile()) {
      System.err.println("Error: el archivo SVG no existe: " + file.getAbsolutePath());
      System.exit(1);
    }

    Path path = Path.of(args[0]).toAbsolutePath();
    System.out.println(path);

    if (args.length == 3) {
      exportDiagram(file, new File(args[2]));
      return;
    }

    SwingUtilities.invokeLater(
        () -> {
          JFrame frame = new JFrame("SVG Diagram Viewer - " + file.getName());
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.add(new SVGDiagram(file));
          frame.setResizable(false);
          frame.pack();
          frame.setLocationRelativeTo(null);
          frame.setVisible(true);
        });
  }

  private static void exportDiagram(File svgFile, File outputPng) {
    SVGDiagram diagram = new SVGDiagram(svgFile);
    BufferedImage image = diagram.renderToImage();
    try {
      File parent = outputPng.getParentFile();
      if (parent != null) {
        parent.mkdirs();
      }
      ImageIO.write(image, "png", outputPng);
      System.out.println("Imagen exportada en: " + outputPng.getAbsolutePath());
    } catch (IOException ex) {
      System.err.println("Error al exportar imagen PNG: " + ex.getMessage());
      System.exit(1);
    }
  }
}
