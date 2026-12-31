package pl.kurs.aggregator;

public class ApiServerException extends RuntimeException {
    private final int code;
    private final String body;

    public ApiServerException(int code, String body) {
        super("KOD BŁĘDU SERWERA: " + code + ", " + "TREŚĆ: " + body);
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
