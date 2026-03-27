package lt.viko.eif.efurmanova.IS_2PD.aes.service;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;



@Service
public class FileService {

    private static final String UPLOAD_FOLDER = "my_files";

    public FileService() {
        File folder = new File(UPLOAD_FOLDER);
        if (!folder.exists()) {
            boolean created = folder.mkdirs();
            if (!created) {
                throw new RuntimeException("Nepavyko sukurti aplanko: " + UPLOAD_FOLDER);
            }
        }
    }

    public String saveToFile(String fileName, String content) throws IOException {
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = "cipher_result";
        }

        fileName = fileName.replaceAll("[^a-zA-Z0-9-_]", "_");

        Path path = Paths.get(UPLOAD_FOLDER, fileName + ".txt");
        Files.writeString(path, content == null ? "" : content);

        return path.toString();
    }

    public String readFromFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return "";
        }
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }
}
