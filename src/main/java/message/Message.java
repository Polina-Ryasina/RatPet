package message;

public class Message {

    private final Type type;
    private final String message;

    public Message(Type type, String data) {
        this.type = type;
        this.message = data;
    }

    public String toString() {
        return type + "|" + message;
    }

    public static Message fromString(String message) {
        String[] parts = message.split("\\|");
        return new Message(Type.valueOf(parts[0]), parts[1]);
    }

    public Type getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

}
