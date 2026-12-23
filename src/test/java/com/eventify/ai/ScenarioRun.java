package com.eventify.ai;

public record ScenarioRun(Scenario scenario, int status, String location, String pageInfo,
                          String verdict, String explanation) {

    public boolean matched() {
        if (status != scenario.expectedStatus()) {
            return false;
        }
        String expected = scenario.expectedRedirect();
        return expected == null || location.startsWith(expected) || location.startsWith(expected.split("#")[0]);
    }

    public String actual() {
        return location.isBlank() ? String.valueOf(status) : status + " → " + location;
    }

    public boolean appBug() {
        return !matched() && "UYGULAMA_HATASI".equals(verdict);
    }

    public ScenarioRun withVerdict(String newVerdict, String newExplanation) {
        return new ScenarioRun(scenario, status, location, pageInfo, newVerdict, newExplanation);
    }

    public String result() {
        if (matched()) {
            return "✅ Geçti";
        }
        if (appBug()) {
            return scenario.critical() ? "❌ Uygulama hatası (kritik)" : "⚠️ Uygulama hatası";
        }
        return "🔎 Beklenti hatalıydı";
    }
}
