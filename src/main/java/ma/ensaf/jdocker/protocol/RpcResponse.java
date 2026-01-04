package ma.ensaf.jdocker.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RpcResponse {
    public String id;
    public String status; // OK | ERROR | STREAM | DONE
    public String type;
    public Object payload;

    public RpcResponse() {}
}
