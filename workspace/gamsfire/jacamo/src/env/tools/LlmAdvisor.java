// CArtAgO artifact of llmAdvisor (EnvironmentApplication): the emulated LLM of
// the shared runtime (src/java/gamsfire/Advisor.java).
package tools;

import cartago.*;

public class LlmAdvisor extends Artifact {

    void init() {
    }

    @OPERATION
    void classifyKind(String text, OpFeedbackParam<String> result) {
        result.set(gamsfire.Advisor.classifyKind(text));
    }

    @OPERATION
    void classifyLandmark(String text, OpFeedbackParam<String> result) {
        result.set(gamsfire.Advisor.classifyLandmark(text));
    }

    @OPERATION
    void classifyConfidence(String text, OpFeedbackParam<Double> result) {
        result.set(gamsfire.Advisor.classifyConfidence(text));
    }

    @OPERATION
    void proposeRoute(String landmark, String purpose, int rank, OpFeedbackParam<String> result) {
        result.set(gamsfire.Advisor.proposeRoute(landmark, purpose, rank));
    }

    @OPERATION
    void proposeScanTarget(int rank, OpFeedbackParam<String> result) {
        result.set(gamsfire.Advisor.proposeScanTarget(rank));
    }
}
