package ingenias.exception;

public class CannotLoadDiagram extends Exception {

  public CannotLoadDiagram() {
  }

  public CannotLoadDiagram(String message) {
    super(message);
  }

  public CannotLoadDiagram(String message, Throwable cause) {
    super(message, cause);
  }

  public CannotLoadDiagram(Throwable cause) {
    super(cause);
  }
}