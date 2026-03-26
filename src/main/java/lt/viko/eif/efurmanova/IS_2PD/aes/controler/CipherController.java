package lt.viko.eif.efurmanova.IS_2PD.aes.controler;

import lt.viko.eif.efurmanova.IS_2PD.aes.model.CipherRequest;
import lt.viko.eif.efurmanova.IS_2PD.aes.model.CipherResponse;
import lt.viko.eif.efurmanova.IS_2PD.aes.model.Mode;
import lt.viko.eif.efurmanova.IS_2PD.aes.model.OperationType;
import lt.viko.eif.efurmanova.IS_2PD.aes.service.AesService;
import lt.viko.eif.efurmanova.IS_2PD.aes.service.FileService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Controller
public class CipherController {

    private final AesService aesService;
    private final FileService fileService;

    public CipherController(AesService aesService, FileService fileService) {
        this.aesService = aesService;
        this.fileService = fileService;
    }

    @ModelAttribute("modes")
    public List<Mode> modes() {
        return Arrays.asList(Mode.values());
    }

    @ModelAttribute("operations")
    public List<OperationType> operations() {
        return Arrays.asList(OperationType.values());
    }

    @ModelAttribute("keyLengths")
    public List<Integer> keyLengths() {
        return Arrays.asList(128, 192, 256);
    }

    @GetMapping({"/"})
    public String showMainPage(Model model) {
        if (!model.containsAttribute("cipherRequest")) {
            model.addAttribute("cipherRequest", new CipherRequest());
        }
        model.addAttribute("keyExplanation", aesService.explainKeyTransformation(128));
        return "page";
    }

    @PostMapping("/process")
    public String process(
            @ModelAttribute CipherRequest cipherRequest,
            @RequestParam(name = "inputFile", required = false) MultipartFile inputFile,
            Model model
    ) throws IOException {
        prepareInput(cipherRequest, inputFile);
        model.addAttribute("cipherRequest", cipherRequest);

        try {
            CipherResponse response = aesService.process(cipherRequest);
            model.addAttribute("result", response.getResult());
            model.addAttribute("successMessage", response.getMessage());
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
        }

        model.addAttribute("keyExplanation", aesService.explainKeyTransformation(cipherRequest.getKeyLength()));
        return "page";
    }

    @PostMapping("/save")
    public String saveFile(@ModelAttribute CipherRequest cipherRequest, Model model) throws IOException {
        model.addAttribute("cipherRequest", cipherRequest);
        model.addAttribute("keyExplanation", aesService.explainKeyTransformation(cipherRequest.getKeyLength()));

        if (cipherRequest.getText() == null || cipherRequest.getText().trim().isEmpty()) {
            model.addAttribute("errorMessage", "Nėra ką saugoti faile. Pirmiausia atlikite šifravimą arba dešifravimą.");
            return "page";
        }

        String savedPath = fileService.saveToFile(cipherRequest.getFileName(), cipherRequest.getText());
        model.addAttribute("result", cipherRequest.getText());
        model.addAttribute("successMessage", "Rezultatas išsaugotas faile: " + savedPath);
        return "page";
    }

    private void prepareInput(CipherRequest cipherRequest, MultipartFile inputFile) throws IOException {
        if (inputFile != null && !inputFile.isEmpty()) {
            cipherRequest.setText(fileService.readFromFile(inputFile));
        }
    }
}
