package lt.viko.eif.efurmanova.IS_2PD.aes.service;

import lt.viko.eif.efurmanova.IS_2PD.aes.model.Mode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AesServiceTest {

    private final AesService aesService = new AesService();

    @Test
    void shouldEncryptAndDecryptWithEcb() throws Exception {
        String plainText = "Labas pasauli";
        String key = "manoRaktas";

        String encrypted = aesService.encrypt(plainText, key, Mode.ECB, 128);
        String decrypted = aesService.decrypt(encrypted, key, Mode.ECB, 128);

        assertEquals(plainText, decrypted);
    }

    @Test
    void shouldEncryptAndDecryptWithCbc() throws Exception {
        String plainText = "Testinis tekstas";
        String key = "slaptas";

        String encrypted = aesService.encrypt(plainText, key, Mode.CBC, 192);
        String decrypted = aesService.decrypt(encrypted, key, Mode.CBC, 192);

        assertEquals(plainText, decrypted);
    }

    @Test
    void shouldEncryptAndDecryptWithCfb() throws Exception {
        String plainText = "Dar vienas tekstas";
        String key = "kitasRaktas";

        String encrypted = aesService.encrypt(plainText, key, Mode.CFB, 256);
        String decrypted = aesService.decrypt(encrypted, key, Mode.CFB, 256);

        assertEquals(plainText, decrypted);
    }

    @Test
    void shouldRejectWrongCbcFormat() {
        assertThrows(IllegalArgumentException.class,
                () -> aesService.decrypt("blogas-formatas", "raktas", Mode.CBC, 128));
    }
}
