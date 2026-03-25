package lt.viko.eif.efurmanova.IS_2PD.aes.service;

import lt.viko.eif.efurmanova.IS_2PD.aes.model.CipherRequest;
import lt.viko.eif.efurmanova.IS_2PD.aes.model.CipherResponse;
import lt.viko.eif.efurmanova.IS_2PD.aes.model.Mode;
import lt.viko.eif.efurmanova.IS_2PD.aes.model.OperationType;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Service
public class AesService {

    private static final int IV_LENGTH = 16;

    public CipherResponse process(CipherRequest request) {
        validateRequest(request);

        try {
            if (request.getOperationType() == OperationType.ENCRYPT) {
                String result = encrypt(request.getText(), request.getKey(), request.getMode(), request.getKeyLength());
                return new CipherResponse(result, "Tekstas sėkmingai užšifruotas.");
            }

            String result = decrypt(request.getText(), request.getKey(), request.getMode(), request.getKeyLength());
            return new CipherResponse(result, "Tekstas sėkmingai iššifruotas.");
        } catch (Exception exception) {
            throw new IllegalArgumentException("Nepavyko apdoroti duomenų: " + exception.getMessage(), exception);
        }
    }

    private void validateRequest(CipherRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Užklausa negali būti tuščia.");
        }
        if (request.getKey() == null || request.getKey().trim().isEmpty()) {
            throw new IllegalArgumentException("Slaptas raktas negali būti tuščias.");
        }
        if (request.getText() == null || request.getText().isEmpty()) {
            throw new IllegalArgumentException("Teksto laukas negali būti tuščias.");
        }
        if (request.getMode() == null) {
            throw new IllegalArgumentException("Pasirinkite šifravimo modą.");
        }
        if (request.getKeyLength() != 128 && request.getKeyLength() != 192 && request.getKeyLength() != 256) {
            throw new IllegalArgumentException("Rakto ilgis turi būti 128, 192 arba 256 bitų.");
        }
    }

    public String encrypt(String text, String key, Mode mode, int keyLength) throws Exception {
        SecretKeySpec secretKey = createKey(key, keyLength);
        Cipher cipher = Cipher.getInstance(buildTransformation(mode));

        if (mode == Mode.ECB) {
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        }

        byte[] iv = generateIv();
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(iv));
        byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));

        return Base64.getEncoder().encodeToString(iv) + ":" + Base64.getEncoder().encodeToString(encrypted);
    }

    public String decrypt(String encryptedText, String key, Mode mode, int keyLength) throws Exception {
        SecretKeySpec secretKey = createKey(key, keyLength);
        Cipher cipher = Cipher.getInstance(buildTransformation(mode));

        if (mode == Mode.ECB) {
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decoded = Base64.getDecoder().decode(encryptedText.trim());
            return new String(cipher.doFinal(decoded), StandardCharsets.UTF_8);
        }

        String[] parts = encryptedText.trim().split(":", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("CBC ir CFB modams tekstas turi būti formatu IV:DUOMENYS.");
        }

        byte[] iv = Base64.getDecoder().decode(parts[0]);
        byte[] encrypted = Base64.getDecoder().decode(parts[1]);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));
        return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
    }

    public String explainKeyTransformation(int keyLength) {
        return "Vartotojo raktas paverčiamas į SHA-256 maišą ir paimami pirmi "
                + (keyLength / 8)
                + " baitų, kad raktas tiksliai atitiktų pasirinktą AES ilgį.";
    }

    private SecretKeySpec createKey(String userKey, int keyLength) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashed = digest.digest(userKey.getBytes(StandardCharsets.UTF_8));
        byte[] finalKey = Arrays.copyOf(hashed, keyLength / 8);
        return new SecretKeySpec(finalKey, "AES");
    }

    private String buildTransformation(Mode mode) {
        if (mode == Mode.CBC) {
            return "AES/CBC/PKCS5Padding";
        }
        if (mode == Mode.CFB) {
            return "AES/CFB/NoPadding";
        }
        return "AES/ECB/PKCS5Padding";
    }

    private byte[] generateIv() {
        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        return iv;
    }
}
