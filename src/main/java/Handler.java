import java.io.IOException;

@FunctionalInterface
public interface Handler {
    HttpResponse handle(HttpRequest request) throws IOException;
}
