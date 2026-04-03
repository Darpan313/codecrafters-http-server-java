import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse {
    private final int statusCode;
    private final String reasonPhrase;
    private final LinkedHashMap<String, String> headers;
    private final byte[] body;

    private HttpResponse(int statusCode, String reasonPhrase, LinkedHashMap<String, String> headers, byte[] body) {
        this.statusCode = statusCode;
        this.reasonPhrase = reasonPhrase;
        this.headers = headers;
        this.body = body;
    }

    public void writeTo(OutputStream out) throws IOException {
        out.write(("HTTP/1.1 "+ statusCode+ " " + reasonPhrase + "\r\n").getBytes(StandardCharsets.UTF_8));
        for(Map.Entry<String, String> entry:headers.entrySet()){
            String key = entry.getKey();
            String val = entry.getValue();
            out.write((key + ": " + val + "\r\n").getBytes(StandardCharsets.UTF_8));
        }
        out.write("\r\n".getBytes(StandardCharsets.UTF_8));
        out.write(body);
        out.flush();
    }

    public HttpResponse withHeader(String name, String value){
        LinkedHashMap<String, String> updatedHeaders = new LinkedHashMap<>(headers);
        updatedHeaders.put(name, value);
        return new HttpResponse(statusCode, reasonPhrase, updatedHeaders, body);
    }

    public static Builder ok() {
        return new Builder(200, "OK");
    }
    public static Builder notFound() {
        return new Builder(404, "Not Found");
    }
    public static Builder created() {
        return new Builder(201, "Created");
    }

    public static class Builder{
        private int statusCode;
        private String reasonPhrase;
        private LinkedHashMap<String, String> headers = new LinkedHashMap<>();
        private byte[] body = new byte[0];

        Builder(int statusCode, String reasonPhrase){
            this.statusCode = statusCode;
            this.reasonPhrase = reasonPhrase;
        }
        public Builder header(String name, String value){
            this.headers.put(name, value);
            return this;
        }

        public Builder body(String text){
            this.body = text.getBytes(StandardCharsets.UTF_8);
            this.headers.put("Content-Length", String.valueOf(this.body.length));
            return this;
        }

        public Builder body(byte[] bytes){
            this.body = bytes;
            this.headers.put("Content-Length", String.valueOf(this.body.length));
            return this;
        }

        public HttpResponse build(){
            return new HttpResponse(statusCode, reasonPhrase, headers, body);
        }
    }
}
