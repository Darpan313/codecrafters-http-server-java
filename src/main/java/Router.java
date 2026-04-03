import java.util.LinkedHashMap;
import java.util.Map;

public class Router {
    private Map<RouteKey, Handler> routes;
    private Map<String, Handler> prefixRoutes = new LinkedHashMap<>();
    private Handler fallback;

    public Router() {
        this.routes = new LinkedHashMap<>();
        this.fallback = _ -> HttpResponse.notFound().build();
    }

    public Router get(String path, Handler handler){
        routes.put(new RouteKey("GET", path), handler);
        return this;
    }

    public Router getPrefix(String prefix, Handler handler){
        prefixRoutes.put(prefix, handler);
        return this;
    }

    public Router setFallback(Handler handler){
        fallback = handler;
        return  this;
    }

    public Handler resolve(HttpRequest request){
        return routes.getOrDefault(new RouteKey(request.getMethod(), request.getPath()), fallback);
    }

    record RouteKey(String method, String path) {}
}
