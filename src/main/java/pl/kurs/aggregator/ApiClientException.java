package pl.kurs.aggregator;

public class ApiClientException extends RuntimeException {

    private final int code;
    private final String body;

    public ApiClientException(int code, String body) {
        super("KOD BŁĘDU KLIENTA: " + code + ", " + "TREŚĆ: " + body);
        this.code = code;
        this.body = body;
    }

    public int getCode() {
        return code;
    }

    public String getBody() {
        return body;
    }
}
