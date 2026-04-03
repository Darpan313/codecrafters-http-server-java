import java.io.IOException;

public static void main(String[] args) {
    System.out.println("Logs from your program will appear here!");

    try {
        Router router = new Router();
        router.get("/", _ -> HttpResponse.ok().build());
        new HttpServer(4221, router).start();
    } catch (IOException e) {
        System.out.println("IOException: " + e.getMessage());
    }
}
