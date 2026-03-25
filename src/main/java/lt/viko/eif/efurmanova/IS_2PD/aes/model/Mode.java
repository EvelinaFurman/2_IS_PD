package lt.viko.eif.efurmanova.IS_2PD.aes.model;

public enum Mode {
    ECB("ECB - Electronic Codebook"),
    CBC("CBC - Cipher Block Chaining"),
    CFB("CFB - Cipher Feedback");

    Mode(String description) {
        this.description = description;
    }
    private final String description;

    public String getDescription() {
        return description;
    }
}

