import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

public static void main(String[] args) {
    String directory = "";
    for(int i=0; i<args.length; i++){
        if(args[i].equals("--directory")){
            if(i<args.length-1){
                directory = args[i+1];
            }
        }
    }
    try {
        Router router = new Router();
        router.get("/", _ -> HttpResponse.ok().build());
        router.get("/user-agent", request -> {
           Optional<String> str = request.getHeader("user-agent");
           return HttpResponse.ok()
                   .header("Content-Type", "text/plain")
                   .body(str.orElse("null-user-agent"))
                   .build();
        });
        router.getPrefix("/echo/", request -> {
            String str = request.getPath().substring("/echo/".length());
            boolean supportsZip = request.getHeader("accept-encoding").map(v -> v.contains("gzip"))
                    .orElse(false);
            HttpResponse.Builder builder = HttpResponse.ok()
                    .header("Content-Type", "text/plain");
            if(supportsZip) {
                builder = builder.header("Content-Encoding", "gzip");
                builder = builder.body(CompressionUtils.compressToGzip(str));
            }
            else {
                builder.body(str);
            }
            return builder.build();
        });
        String dir = directory;
        router.getPrefix("/files/", request -> {
            String fileName = request.getPath().substring("/files/".length());
            Path path = Paths.get(dir, fileName);
            if(Files.exists(path)){
                return HttpResponse.ok()
                        .header("Content-Type", "application/octet-stream")
                        .body(Files.readAllBytes(path))
                        .build();
            }
            else {
                return HttpResponse.notFound().build();
            }
        });
        router.postPrefix("/files/", request -> {
            String fileName = request.getPath().substring("/files/".length());
            Path path = Paths.get(dir, fileName);
            Files.writeString(path, request.getBody());
            return HttpResponse.created().build();
        });
        new HttpServer(4221, router).start();
    } catch (IOException e) {
        System.out.println("IOException: " + e.getMessage());
    }
}
