package ingenias.jade.components;

/** LlmAdvisor for the IAF: the emulated LLM of the shared runtime (src/gamsfire/Advisor.java). */
public class LlmAdvisorAppImp extends LlmAdvisorApp {

    public LlmAdvisorAppImp() {
        super();
    }

    public java.lang.String classifyKind(java.lang.String text) {
        return gamsfire.Advisor.classifyKind(text);
    }

    public java.lang.String classifyLandmark(java.lang.String text) {
        return gamsfire.Advisor.classifyLandmark(text);
    }

    public double classifyConfidence(java.lang.String text) {
        return gamsfire.Advisor.classifyConfidence(text);
    }

    public java.lang.String proposeRoute(java.lang.String landmark, java.lang.String purpose, int rank) {
        return gamsfire.Advisor.proposeRoute(landmark, purpose, rank);
    }

    public java.lang.String proposeScanTarget(int rank) {
        return gamsfire.Advisor.proposeScanTarget(rank);
    }
}
