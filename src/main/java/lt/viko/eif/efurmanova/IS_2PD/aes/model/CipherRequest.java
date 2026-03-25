package lt.viko.eif.efurmanova.IS_2PD.aes.model;

public class CipherRequest {
    protected Mode mode = Mode.ECB;
    protected int keyLength = 128;
    protected OperationType operationType = OperationType.ENCRYPT;
    protected String fileName = "cipher_result";
    private String text;
    private String key;


    public String toString() {
        return "Request mode='" + mode + "', keySize=" + keyLength +
                ", operation='" + operationType + "', textLength=" +
                (text != null ? text.length() : 0) + "}";
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public int getKeyLength() {
        return keyLength;
    }

    public void setKeyLength(int keyLength) {
        this.keyLength = keyLength;
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public void setOperationType(OperationType operationType) {
        this.operationType = operationType;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
