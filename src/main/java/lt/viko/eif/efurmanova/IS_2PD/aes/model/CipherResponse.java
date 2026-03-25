package lt.viko.eif.efurmanova.IS_2PD.aes.model;

public class CipherResponse {

    private String result;
    private String message;
    private String savedPath;

    public CipherResponse() {
    }

    public CipherResponse(String result, String message) {
        this.result = result;
        this.message = message;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSavedPath() {
        return savedPath;
    }

    public void setSavedPath(String savedPath) {
        this.savedPath = savedPath;
    }
}
