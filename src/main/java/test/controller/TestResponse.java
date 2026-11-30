package test.controller;

/** Objet de test : message est volontairement une String sérialisée dans le JSON. */
public class TestResponse {
    private final String message;
    private final int count;

    public TestResponse(String message, int count) {
        this.message = message;
        this.count = count;
    }

    public String getMessage() {
        return message;
    }

    public int getCount() {
        return count;
    }
}
