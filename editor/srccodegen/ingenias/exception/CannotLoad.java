package ingenias.exception;

public class CannotLoad extends Exception {

  public CannotLoad() {
  }

  public CannotLoad(String message) {
    super(message);
  }

  public CannotLoad(String message, Throwable cause) {
    super(message, cause);
  }

  public CannotLoad(Throwable cause) {
    super(cause);
  }
}