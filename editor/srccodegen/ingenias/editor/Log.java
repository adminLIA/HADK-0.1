package ingenias.editor;

import java.io.PrintWriter;

;

public class Log {
  private static Log instance;

  private static PrintWriter out = null;
  private static PrintWriter error = null;
  private static StringBuffer altbuffer = new StringBuffer();

  /**
   * Shows the messages in the language of the tool (the editor sets it to
   * ingenias.editor.i18n.Translator::tr); the messages are written in English.
   * What is recorded (startRecording) stays in English.
   */
  private static java.util.function.UnaryOperator<String> translator = java.util.function.UnaryOperator.identity();

  public static void setTranslator(java.util.function.UnaryOperator<String> t) {
    translator = t == null ? java.util.function.UnaryOperator.identity() : t;
  }

  private static String t(String message) {
    try {
      return message == null ? null : translator.apply(message);
    } catch (RuntimeException e) {
      return message;
    }
  }
  

  private Log(PrintWriter all) {
    this.out = all;
    this.error = all;
  }

  private Log(PrintWriter out, PrintWriter error) {
    this.out = out;
    this.error = error;
  }

  /** Messages already given in the current generation; null outside a generation. */
  private java.util.Set<String> givenInRun;

  /** From now on until endRun, each error or warning is shown once. */
  public synchronized void beginRun() {
    givenInRun = new java.util.HashSet<String>();
  }

  public synchronized void endRun() {
    givenInRun = null;
  }

  /** What is logged between startRecording and stopRecording: {ERROR|WARNING|SYS, message}. */
  private java.util.List<String[]> recorded;

  public synchronized void startRecording() {
    recorded = new java.util.ArrayList<String[]>();
  }

  public synchronized java.util.List<String[]> stopRecording() {
    java.util.List<String[]> r = recorded == null ? new java.util.ArrayList<String[]>() : recorded;
    recorded = null;
    return r;
  }

  private synchronized void record(String level, String message, String diagram, String element) {
    if (recorded == null)
      return;
    String where = (diagram == null || diagram.isBlank() ? "" : " [diagram " + diagram + "]")
                   + (element == null || element.isBlank() ? "" : " [element " + element + "]");
    recorded.add(new String[] {level, (message == null ? "" : message.trim()) + where});
  }

  /** Whether a message was already given in this generation (and records it). */
  private synchronized boolean repeated(String message) {
    return givenInRun != null && !givenInRun.add(message);
  }

  public void log(String message) {
    this.out.println(t(message));
    this.out.flush();
  }

  public void clearError() {
    altbuffer = new StringBuffer();
  }

  public void logERROR(Throwable e) {
    String location = this.getTrace(e);
    if (location.length() == 0) {
      this.logERROR(e.toString());
    }
    else {
      this.logERROR(e.toString() + " located at \n" + location + "\n");
    }
  }

  protected String getTrace(Throwable e) {
    StackTraceElement[] stes = e.getStackTrace();
    StringBuffer result = new StringBuffer();
    int k = 0;
    while (k < stes.length) {
      result.append(stes[k].getFileName() + " at " + stes[k].getLineNumber() +
                    "\n");
      k++;
    }
    return result.toString();
  }
  
  public void logWARNING(String message, String diagramName, String entity) {
	    if (repeated("W" + message + diagramName + entity)) return;
	    record("WARNING", message, diagramName, entity);
	    Exception e = new Exception();
	    java.lang.StackTraceElement[] stes = e.getStackTrace();
	    StringBuffer trace = new StringBuffer();
	    java.util.Date cdate = new java.util.Date();
	    java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("HH:mm");
	    String sb = df.format(cdate);
	     altbuffer.append("[" + sb + "] " + t("WARNING") + ": " + withLocation(message, diagramName, entity));
	    this.flushErrors();
	  }
  
  public void logWARNING(String message, String diagramName) {
	    if (repeated("W" + message + diagramName)) return;
	    record("WARNING", message, diagramName, null);
	    Exception e = new Exception();
	    java.lang.StackTraceElement[] stes = e.getStackTrace();
	    StringBuffer trace = new StringBuffer();
	    java.util.Date cdate = new java.util.Date();
	    java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("HH:mm");
	    String sb = df.format(cdate);
	     altbuffer.append("[" + sb + "] " + t("WARNING") + ": " + withLocation(message, diagramName, null));
	    this.flushErrors();
	  }

  public void logWARNING(String message) {
    if (repeated("W" + message)) return;
    record("WARNING", message, null, null);
    Exception e = new Exception();
    java.lang.StackTraceElement[] stes = e.getStackTrace();
    StringBuffer trace = new StringBuffer();
//    trace.append(stes[stes.length-1].getClassName()+stes[stes.length-1].getLineNumber())
    java.util.Date cdate = new java.util.Date();
    java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("HH:mm");
    String sb = df.format(cdate);
/*    String location = ". Produced by " + stes[1].getFileName() +
        " at line number " + stes[1].getLineNumber() + "\n";
    if (stes[1].getLineNumber() == -1) {

      // No debug information available
      message = message + ". (No debug information available)";
    }
    else {
      message = message + location;

    }*/

      altbuffer.append("[" + sb + "] " + t("WARNING") + ": " + t(message));
    this.flushErrors();
  }
  
 
  public void logERROR(String message) {
    if (repeated("E" + message)) return;
    record("ERROR", message, null, null);
    Exception e = new Exception();
    java.lang.StackTraceElement[] stes = e.getStackTrace();
    StringBuffer trace = new StringBuffer();
//    trace.append(stes[stes.length-1].getClassName()+stes[stes.length-1].getLineNumber())
    java.util.Date cdate = new java.util.Date();
    java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("HH:mm");
    String sb = df.format(cdate);
    // where the error was raised, for the developers, out of the Logs tab
    System.err.println("ERROR: " + message + " (raised at " + stes[1].getFileName() +
                       ":" + stes[1].getLineNumber() + ")");
    altbuffer.append("[" + sb + "] " + t("ERROR") + ": " + t(message));

    this.flushErrors();
  }

  public void logSYS(String message) {
    record("SYS", message, null, null);
    java.util.Date cdate = new java.util.Date();
    java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("HH:mm");
    String sb = df.format(cdate);

    altbuffer.append("[" + sb + "] " + t(message));
    this.flushErrors();
  }

  public void println(String arg) {

  }

  public String getErrors() {
    return altbuffer.toString();
  }

  /*
  protected void finalize() throws Throwable {

  }
  */
  public void flushErrors() {
    if (error != null) {
      error.println(altbuffer.toString());
      error.flush();
    }
    else {
      out.println(altbuffer.toString());
      out.flush();
    }
    this.clearError();
  }

  public static void initInstance(PrintWriter out) {
    instance = new Log(out);
  }

  public static void initInstance(PrintWriter out, PrintWriter error) {
    instance = new Log(out, error);
  }
  
  public static boolean isInstantiated(){
	  return instance!=null;
  }

  public static Log getInstance() {
    if (instance == null) {
      throw new RuntimeException(
          "You cannot use the Log before initialising it");
    }
    return instance;
  }


public void logERROR(String message, String graphid, String relid) {
	if (repeated("E" + message + graphid + relid)) return;
	record("ERROR", message, graphid, relid);
	Exception e = new Exception();
    java.lang.StackTraceElement[] stes = e.getStackTrace();
    StringBuffer trace = new StringBuffer();
//    trace.append(stes[stes.length-1].getClassName()+stes[stes.length-1].getLineNumber())
    java.util.Date cdate = new java.util.Date();
    java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("HH:mm");
    String sb = df.format(cdate);

    /*String location = ". Produced by " + stes[1].getFileName() +
        " at line number " + stes[1].getLineNumber() + "\n";
    if (stes[1].getLineNumber() == -1) {
      // No debug information available
      message = message + ". (No debug information available)";
    }
    else {
      message = message + location;

    }*/
    altbuffer.append("[" + sb + "] " + t("ERROR") + ": " + withLocation(message, graphid, relid));

    this.flushErrors();
	
}

/**
 * The message followed by links to the diagram and the element it refers to
 * (the Logs tab opens them when clicked); the empty ones are left out.
 */
private static String withLocation(String message, String diagram, String element) {
    StringBuilder where = new StringBuilder();
    if (diagram != null && !diagram.isBlank())
        where.append(t("diagram")).append(" <a href=\"http://app/").append(diagram).append("\">").append(diagram).append("</a>");
    if (element != null && !element.isBlank()) {
        if (where.length() > 0)
            where.append(", ");
        where.append(t("element")).append(" <a href=\"http://ent/").append(element).append("\">").append(element).append("</a>");
    }
    String text = message == null ? "" : t(message.trim());
    if (where.length() == 0)
        return text;
    if (!text.endsWith(".") && !text.endsWith(":"))
        text = text + ".";
    return text + " (" + where + ")";
}

public void debug(String name, String string) {
	
	
}

}