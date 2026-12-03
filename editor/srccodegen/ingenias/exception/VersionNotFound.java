package ingenias.exception;

public class VersionNotFound extends Exception {

  public VersionNotFound() {
  }

  public VersionNotFound(String message) {
    super(message);
  }

  public VersionNotFound(String message, Throwable cause) {
    super(message, cause);
  }

  public VersionNotFound(Throwable cause) {
    super(cause);
  }
}