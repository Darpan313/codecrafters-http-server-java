import java.io.IOException;

public static void main(String[] args) {
    System.out.println("Logs from your program will appear here!");

    try {
        Router router = new Router();
        router.get("/", _ -> HttpResponse.ok().build());
        router.getPrefix("/echo/", request -> {
            String str = request.getPath().substring("/echo/".length());
            return HttpResponse.ok()
                    .header("Content-Type", "text/plain")
                    .body(str)
                    .build();
        });
        new HttpServer(4221, router).start();
    } catch (IOException e) {
        System.out.println("IOException: " + e.getMessage());
    }
}
