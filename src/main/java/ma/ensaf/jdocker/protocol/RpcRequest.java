package ma.ensaf.jdocker.protocol;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpcRequest {
    public String id;
    public String type;
    public Object payload;

    public RpcRequest() {}

    public RpcRequest(String id, String type, Object payload) {
        this.id = id;
        this.type = type;
        this.payload = payload;
    }
}
