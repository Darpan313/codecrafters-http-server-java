import java.io.IOException;

public static void main(String[] args) {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    System.out.println("Logs from your program will appear here!");

    try {
        Router router = new Router();
        router.setFallback(_ -> HttpResponse.ok().build());
        new HttpServer(4221, router).start();
    } catch (IOException e) {
        System.out.println("IOException: " + e.getMessage());
    }
}
