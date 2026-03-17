package br.com.ctfpost.controllers;

import javax.crypto.AEADBadTagException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

import br.com.ctfpost.enums.Challenge;
import br.com.ctfpost.repository.ChallengeRepository;
import br.com.ctfpost.repository.UserRepository;
import br.com.ctfpost.utils.AppStringUtil;
import br.com.ctfpost.utils.CryptographyUtils;
import br.com.ctfpost.models.park.EncryptDecryptModel;

@RestController()
@RequestMapping("symmetric-cryptography")
public class SymmetricCryptographyController extends BaseController {

    @Autowired
    private UserRepository _userRepository;

    @Autowired
    private ChallengeRepository _challengeRepository;

    @GetMapping("get-key")
    public ResponseEntity<?> getKey(HttpServletRequest request) {

        var loggedUser = getLoggedUser(request, _userRepository);
        if (loggedUser == null)
            return ResponseEntity.status(401).body("Não autorizado.");

        try {
            if (loggedUser.symmetric_key == null || loggedUser.symmetric_key.isEmpty())
                return ResponseEntity.status(400).body("É necessário gerar a chave antes de prosseguir.");

            return ResponseEntity.ok(loggedUser.symmetric_key);
        } catch (

        Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.internalServerError().body(ex.getMessage());
        }
    }

    @GetMapping("get-ciphered-text")
    public ResponseEntity<?> getCipheredText(HttpServletRequest request) {

        var loggedUser = getLoggedUser(request, _userRepository);
        if (loggedUser == null)
            return ResponseEntity.status(401).body("Não autorizado.");

        try {
            if (loggedUser.symmetric_text == null || loggedUser.symmetric_text.isEmpty())
                return ResponseEntity.status(400).body("É necessário gerar a chave antes de prosseguir.");

            var text = "Envie o texto criptografado '" + loggedUser.symmetric_text + "' para obter a flag";
            var cipheredText = CryptographyUtils.AesEncrypt(text, loggedUser.symmetric_key);

            return ResponseEntity.ok(cipheredText);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.internalServerError().body(ex.getMessage());
        }
    }

    @PostMapping("get-flag")
    public ResponseEntity<?> getFlag(@RequestBody EncryptDecryptModel model, HttpServletRequest request) {

        var loggedUser = getLoggedUser(request, _userRepository);
        if (loggedUser == null)
            return ResponseEntity.status(401).body("Não autorizado.");

        if (model.text == null || model.text.isEmpty())
            return ResponseEntity.status(400).body("Informe o texto encriptado.");

        try {
            if (loggedUser.symmetric_text == null || loggedUser.symmetric_text.isEmpty())
                return ResponseEntity.status(400).body("É necessário gerar a chave antes de prosseguir.");

            var symmetric_text = CryptographyUtils.AesDecrypt(model.text, loggedUser.symmetric_key);
            if (symmetric_text.equals(loggedUser.symmetric_text)) {
                var challenge = _challengeRepository.getUserChallenges(loggedUser.id).stream()
                        .filter(p -> p.challenge_id == Challenge.SymmetricCryptographic.getValue()).findFirst().get();
                return ResponseEntity.ok(challenge.flag);
            }

            return ResponseEntity.status(400).body("O texto está incorreto.");
        } catch (AEADBadTagException ex) {
            return ResponseEntity.internalServerError().body("Erro no texto enviado.");
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.internalServerError().body(ex.getMessage());
        }
    }

    @PostMapping("generate-key")
    public ResponseEntity<?> generateKey(HttpServletRequest request) {

        var loggedUser = getLoggedUser(request, _userRepository);
        if (loggedUser == null)
            return ResponseEntity.status(401).body("Não autorizado.");

        try {

            var key = CryptographyUtils.generateAesKeyBase64();
            var symmetricText = AppStringUtil.generateRandomChars(30);
            _userRepository.updateSymmetricKey(loggedUser.id, key, symmetricText);

            return ResponseEntity.ok(key);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.internalServerError().body(ex.getMessage());
        }
    }

    @PostMapping("encrypt")
    public ResponseEntity<?> encrypt(@RequestBody EncryptDecryptModel model, HttpServletRequest request) {

        var loggedUser = getLoggedUser(request, _userRepository);
        if (loggedUser == null)
            return ResponseEntity.status(401).body("Não autorizado.");

        if (model.privateKey == null || model.privateKey.isEmpty())
            return ResponseEntity.status(400).body("Informe a chave privada.");

        if (model.text == null || model.text.isEmpty())
            return ResponseEntity.status(400).body("Informe o texto a ser encriptado.");

        try {

            var result = CryptographyUtils.AesEncrypt(model.text, model.privateKey);
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.internalServerError().body(ex.getMessage());
        }
    }

    @PostMapping("decrypt")
    public ResponseEntity<?> decrypt(@RequestBody EncryptDecryptModel model, HttpServletRequest request) {

        var loggedUser = getLoggedUser(request, _userRepository);
        if (loggedUser == null)
            return ResponseEntity.status(401).body("Não autorizado.");

        if (model.privateKey == null || model.privateKey.isEmpty())
            return ResponseEntity.status(400).body("Informe a chave privada.");

        if (model.text == null || model.text.isEmpty())
            return ResponseEntity.status(400).body("Informe o texto a ser desencriptado.");

        try {

            var result = CryptographyUtils.AesDecrypt(model.text, model.privateKey);
            return ResponseEntity.ok(result);
        } catch (AEADBadTagException ex) {
            return ResponseEntity.internalServerError().body("Erro na chave ou no texto enviado.");
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.internalServerError().body(ex.getMessage());
        }
    }
}