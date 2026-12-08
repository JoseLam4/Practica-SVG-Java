package mx.unison.svg.display;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;
import javax.swing.JComponent;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import mx.unison.svg.display.shapes.SVGShape;
import mx.unison.svg.display.shapes.SVGShapeFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/**
 * Componente Swing encargado de analizar un documento SVG mediante SAX y dibujar sus elementos
 * gráficos utilizando Java 2D y polimorfismo a través de {@link SVGShape}.
 */
public class SVGDiagram extends JComponent {

  public static final Logger LOG = Logger.getLogger(SVGDiagram.class.getName());

  private static final int DEFAULT_WIDTH = 600;
  private static final int DEFAULT_HEIGHT = 400;

  private SAXParser parser = null;
  private int svgW = DEFAULT_WIDTH;
  private int svgH = DEFAULT_HEIGHT;

  private ArrayList<Properties> shapes;
  private final List<SVGShape> drawableShapes;
  private final SVGColorParser colorParser;

  /**
   * Crea el componente cargando las dimensiones y elementos gráficos del archivo SVG indicado.
   *
   * @param file archivo {@code .svg} a procesar y visualizar
   */
  public SVGDiagram(File file) {
    super();
    this.shapes = new ArrayList<>();
    this.drawableShapes = new ArrayList<>();
    this.colorParser = new SVGColorParser();

    SAXParserFactory factory = SAXParserFactory.newInstance();
    factory.setNamespaceAware(true);
    factory.setValidating(false);

    try {
      parser = factory.newSAXParser();
    } catch (Exception e) {
      LOG.severe("Error creating SAX parser: " + e.getMessage());
      return;
    }

    parseDimensions(file);
    parseShapes(file);
    buildDrawableShapes();
  }

  private void parseDimensions(File file) {
    try {
      LOG.info("Parsing SVG file: " + file.getAbsolutePath());
      parser.parse(
          file,
          new DefaultHandler() {
            @Override
            public void startElement(
                String uri, String localName, String qName, Attributes attributes)
                throws SAXException {
              String tag = (localName != null && !localName.isEmpty()) ? localName : qName;
              if ("svg".equalsIgnoreCase(tag)) {
                double w = SVGColorParser.parseDouble(attributes.getValue("width"), -1);
                double h = SVGColorParser.parseDouble(attributes.getValue("height"), -1);
                if (w > 0 && h > 0) {
                  svgW = (int) Math.ceil(w);
                  svgH = (int) Math.ceil(h);
                } else {
                  applyViewBoxFallback(attributes.getValue("viewBox"));
                }
                LOG.info("SVG Document -> Width: " + svgW + ", Height: " + svgH);
              }
            }
          });
    } catch (Exception e) {
      LOG.severe("Error getting SVG dimensions: " + e.getMessage());
    }
  }

  private void applyViewBoxFallback(String viewBox) {
    if (viewBox == null || viewBox.isBlank()) {
      return;
    }
    String[] parts = viewBox.trim().split("[\\s,]+");
    if (parts.length == 4) {
      double w = SVGColorParser.parseDouble(parts[2], DEFAULT_WIDTH);
      double h = SVGColorParser.parseDouble(parts[3], DEFAULT_HEIGHT);
      if (w > 0 && h > 0) {
        svgW = (int) Math.ceil(w);
        svgH = (int) Math.ceil(h);
      }
    }
  }

  private void parseShapes(File file) {
    TagsHandler tagsHandler = new TagsHandler();
    try {
      parser.reset();
      parser.parse(file, tagsHandler);
      shapes = tagsHandler.getShapes();
    } catch (Exception e) {
      LOG.severe("Error in SVG file: " + e.getMessage());
    }
  }

  private void buildDrawableShapes() {
    SVGShapeFactory shapeFactory = new SVGShapeFactory(colorParser);
    for (Properties shapeProps : shapes) {
      SVGShape shape = shapeFactory.createShape(shapeProps);
      if (shape != null) {
        drawableShapes.add(shape);
      }
    }
  }

  @Override
  public Dimension getPreferredSize() {
    return new Dimension(svgW, svgH);
  }

  /**
   * Retorna la lista inmutable de elementos gráficos válidos construidos a partir del SVG.
   *
   * @return lista ordenada de figuras {@link SVGShape}
   */
  public List<SVGShape> getDrawableShapes() {
    return Collections.unmodifiableList(drawableShapes);
  }

  /**
   * Renderiza el diagrama SVG en una imagen {@link BufferedImage} del tamaño del documento.
   *
   * @return imagen renderizada con todos los elementos gráficos del SVG
   */
  public BufferedImage renderToImage() {
    BufferedImage image = new BufferedImage(svgW, svgH, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2d = image.createGraphics();
    try {
      render(g2d);
    } finally {
      g2d.dispose();
    }
    return image;
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g.create();
    try {
      render(g2d);
    } finally {
      g2d.dispose();
    }
  }

  private void render(Graphics2D g2d) {
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2d.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g2d.setRenderingHint(
        RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

    g2d.setColor(Color.WHITE);
    g2d.fillRect(0, 0, svgW, svgH);

    for (SVGShape shape : drawableShapes) {
      shape.draw(g2d);
    }
  }
}
