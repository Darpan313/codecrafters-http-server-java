import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

public class HttpRequest {
    private String method;
    private String path;
    private String httpVersion;
    private Map<String, String> headers;
    private String body;

    private HttpRequest(String method, String path, String httpVersion, Map<String, String> headers, String body) {
        this.method = method;
        this.path = path;
        this.httpVersion = httpVersion;
        this.headers = headers;
        this.body = body;
    }

    public String getPath() {
        return path;
    }

    public String getMethod() {
        return method;
    }

    public String getHttpVersion() {
        return httpVersion;
    }

    public Optional<String> getHeader(String name) {
        return Optional.ofNullable(headers.get(name));
    }

    public String getBody() {
        return body;
    }

    public static HttpRequest parse(InputStream in) throws IOException {
        BufferedReader buf = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        return new HttpRequest("GET", "/", "HTTP/1.1", Map.of(), "");
    }

}
