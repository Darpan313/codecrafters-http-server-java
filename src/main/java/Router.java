import java.util.LinkedHashMap;
import java.util.Map;

public class Router {
    private Map<RouteKey, Handler> routes;
    private Map<RouteKey, Handler> prefixRoutes = new LinkedHashMap<>();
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
        prefixRoutes.put(new RouteKey("GET", prefix), handler);
        return this;
    }

    public Router postPrefix(String prefix, Handler handler){
        prefixRoutes.put(new RouteKey("POST", prefix), handler);
        return this;
    }

    public Router setFallback(Handler handler){
        fallback = handler;
        return  this;
    }

    public Handler resolve(HttpRequest request){
        RouteKey key = new RouteKey(request.getMethod(), request.getPath());
        if(routes.containsKey(key)){
            return routes.get(key);
        }
        else{
            for(Map.Entry<RouteKey, Handler> entry:prefixRoutes.entrySet()){
                if(entry.getKey().method().equals(request.getMethod()) &&
                        request.getPath().startsWith(entry.getKey().path())){
                    return entry.getValue();
                }
            }
        }
        return fallback;
    }

    record RouteKey(String method, String path) {}
}
