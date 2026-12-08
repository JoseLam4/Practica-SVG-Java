package mx.unison.svg.display;

import java.util.ArrayList;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

/**
 * Manejador SAX que recorre un documento SVG y recopila, respetando el orden de aparición, los
 * atributos y contenido textual de los elementos gráficos soportados ({@code line}, {@code circle},
 * {@code polyline}, {@code rect}, {@code ellipse} y {@code text}).
 */
public class TagsHandler extends DefaultHandler {

  public static final Logger LOG = Logger.getLogger(TagsHandler.class.getName());

  private static final Set<String> SUPPORTED_TAGS =
      Set.of("line", "circle", "polyline", "rect", "ellipse", "text");

  private final ArrayList<Properties> shapes;
  private Properties currentShape = null;
  private StringBuilder textBuffer = null;
  private boolean inTextElement = false;

  /**
   * Inicializa el manejador SAX con una lista vacía de elementos gráficos.
   */
  public TagsHandler() {
    super();
    this.shapes = new ArrayList<>();
  }

  /**
   * Retorna la lista de mapas de propiedades de los elementos gráficos encontrados en el orden en
   * que aparecen en el documento SVG.
   *
   * @return lista de propiedades de figuras SVG
   */
  public ArrayList<Properties> getShapes() {
    return shapes;
  }

  @Override
  public void setDocumentLocator(Locator locator) {
    super.setDocumentLocator(locator);
  }

  @Override
  public void startDocument() throws SAXException {
    super.startDocument();
  }

  @Override
  public void endDocument() throws SAXException {
    super.endDocument();
  }

  @Override
  public void startPrefixMapping(String prefix, String uri) throws SAXException {
    super.startPrefixMapping(prefix, uri);
  }

  @Override
  public void endPrefixMapping(String prefix) throws SAXException {
    super.endPrefixMapping(prefix);
  }

  @Override
  public void startElement(String uri, String localName, String qName, Attributes atts)
      throws SAXException {
    String tagName = resolveTagName(localName, qName);

    if (SUPPORTED_TAGS.contains(tagName)) {
      LOG.fine("Starting element " + tagName);
      currentShape = new Properties();
      currentShape.put("type", tagName);
      copyAttributes(atts, currentShape);
      shapes.add(currentShape);

      if (tagName.equals("text")) {
        inTextElement = true;
        textBuffer = new StringBuilder();
      }
    }
  }

  private void copyAttributes(Attributes atts, Properties myShape) {
    for (int i = 0; i < atts.getLength(); i++) {
      String name = atts.getLocalName(i);
      if (name == null || name.isEmpty()) {
        name = atts.getQName(i);
      }
      String value = atts.getValue(i);
      if (name != null && value != null) {
        myShape.put(name, value);
      }
    }
  }

  @Override
  public void characters(char[] ch, int start, int length) throws SAXException {
    if (inTextElement && textBuffer != null) {
      textBuffer.append(ch, start, length);
    }
  }

  @Override
  public void endElement(String uri, String localName, String qName) throws SAXException {
    String tagName = resolveTagName(localName, qName);
    if (tagName.equals("text") && inTextElement && currentShape != null && textBuffer != null) {
      String normalizedText = textBuffer.toString().trim().replaceAll("\\s+", " ");
      currentShape.put("textContent", normalizedText);
      inTextElement = false;
      textBuffer = null;
    }
    if (SUPPORTED_TAGS.contains(tagName)) {
      currentShape = null;
    }
  }

  @Override
  public void error(SAXParseException e) throws SAXException {
    LOG.log(Level.SEVERE, "Error SAX al procesar SVG: " + e.getMessage());
  }

  private static String resolveTagName(String localName, String qName) {
    if (localName != null && !localName.isEmpty()) {
      return localName.toLowerCase();
    }
    return qName != null ? qName.toLowerCase() : "";
  }
}
