package server;

import java.io.Serializable;

public class Response implements Serializable {
    private static final long serialVersion = 1L;
    private boolean success;
    private String message;
    private Object data;
    private String requestID;

    public Response () {}

    public Response (boolean success, String message) {
        this.message = message;
        this.success = success;
    }

    public Response (boolean success, String message, Object data) {
        this.message = message;
        this.success = success;
        this.data = success;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setRequestID(String requestID) {
        this.requestID = requestID;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Object getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    public String getRequestID() {
        return requestID;
    }

    public boolean isSuccess() {
        return success;
    }
}
