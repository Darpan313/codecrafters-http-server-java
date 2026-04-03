import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class HttpServer {
    private final int port;
    private final Router router;

    public HttpServer(int port, Router router) {
        this.port = port;
        this.router = router;
    }

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(port);
        serverSocket.setReuseAddress(true);
        while (true){
            Socket socket = serverSocket.accept();
            System.out.println("accepted new connection");
            new Thread(new ConnectionHandler(socket, router)).start();
        }
    }

    private static class ConnectionHandler implements Runnable {
        private final Socket socket;
        private final Router router;

        public ConnectionHandler(Socket socket, Router router) {
            this.socket = socket;
            this.router = router;
        }

        @Override
        public void run() {
            try(Socket s = this.socket){
                var in = s.getInputStream();
                var out = s.getOutputStream();
                while (true) {
                    HttpRequest request = HttpRequest.parse(in);
                    Handler handler = router.resolve(request);
                    HttpResponse response = handler.handle(request);
                    if(request.getHeader("connection").map(v -> v.contains("close")).orElse(false)){
                        response.withHeader("Connection", "close").writeTo(out);
                        break;
                    }
                    response.writeTo(out);
                }
            } catch (EOFException eof){
                System.out.println("Request stream ended");
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
