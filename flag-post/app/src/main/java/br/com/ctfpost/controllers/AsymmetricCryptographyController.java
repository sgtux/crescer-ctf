package br.com.ctfpost.controllers;

import java.security.InvalidKeyException;
import java.security.spec.InvalidKeySpecException;

import javax.crypto.AEADBadTagException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ctfpost.enums.Challenge;
import br.com.ctfpost.models.park.EncryptDecryptModel;
import br.com.ctfpost.repository.ChallengeRepository;
import br.com.ctfpost.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import br.com.ctfpost.utils.AppStringUtil;
import br.com.ctfpost.utils.CryptographyUtils;

@RestController()
@RequestMapping("asymmetric-cryptography")
public class AsymmetricCryptographyController extends BaseController {

    @Autowired
    private UserRepository _userRepository;

    @Autowired
    private ChallengeRepository _challengeRepository;

    @GetMapping("get-keys")
    public ResponseEntity<?> getKeys(HttpServletRequest request) {

        var loggedUser = getLoggedUser(request, _userRepository);
        if (loggedUser == null)
            return ResponseEntity.status(401).body("Não autorizado.");

        try {
            if (loggedUser.asymmetric_text == null || loggedUser.asymmetric_text.isEmpty())
                return ResponseEntity.status(400).body("É necessário gerar as chaves antes de prosseguir.");

            EncryptDecryptModel model = new EncryptDecryptModel();
            model.serverPublicKey = loggedUser.asymmetric_server_public_key;
            model.privateKey = loggedUser.asymmetric_private_key;
            model.publicKey = loggedUser.asymmetric_public_key;

            return ResponseEntity.ok(model);
        } catch (Exception ex) {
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
            if (loggedUser.asymmetric_text == null || loggedUser.asymmetric_text.isEmpty())
                return ResponseEntity.status(400).body("É necessário gerar a chave antes de prosseguir.");

            var text = "Envie o texto criptografado '" + loggedUser.asymmetric_text + "' para obter a flag";
            var cipheredText = CryptographyUtils.RsaEncrypt(text, loggedUser.asymmetric_public_key);

            return ResponseEntity.ok(cipheredText);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.internalServerError().body(ex.getMessage());
        }
    }

    @PostMapping("generate-keys")
    public ResponseEntity<?> generateKeys(HttpServletRequest request) {

        var loggedUser = getLoggedUser(request, _userRepository);
        if (loggedUser == null)
            return ResponseEntity.status(401).body("Não autorizado.");

        try {

            var keys = CryptographyUtils.generateRsaKeys();
            String privateKeyBase64 = CryptographyUtils.privateKeyToBase64(keys.getPrivate());
            String publicKeyBase64 = CryptographyUtils.publicKeyToBase64(keys.getPublic());
            keys = CryptographyUtils.generateRsaKeys();
            String serverPrivateKeyBase64 = CryptographyUtils.privateKeyToBase64(keys.getPrivate());
            String serverPublicKeyBase64 = CryptographyUtils.publicKeyToBase64(keys.getPublic());
            var asymmetricText = AppStringUtil.generateRandomChars(30);

            _userRepository.updateAsymmetricKeys(loggedUser.id, privateKeyBase64, publicKeyBase64, asymmetricText,
                    serverPrivateKeyBase64, serverPublicKeyBase64);

            EncryptDecryptModel model = new EncryptDecryptModel();
            model.serverPublicKey = serverPublicKeyBase64;
            model.privateKey = privateKeyBase64;
            model.publicKey = publicKeyBase64;

            return ResponseEntity.ok(model);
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

        if (model.publicKey == null || model.publicKey.isEmpty())
            return ResponseEntity.status(400).body("Informe a chave pública.");

        if (model.text == null || model.text.isEmpty())
            return ResponseEntity.status(400).body("Informe o texto a ser encriptado.");

        try {

            var result = CryptographyUtils.RsaEncrypt(model.text, model.publicKey);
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

            var result = CryptographyUtils.RsaDecrypt(model.text, model.privateKey);
            return ResponseEntity.ok(result);
        } catch (InvalidKeyException ex) {
            return ResponseEntity.internalServerError().body("Erro na chave ou no texto enviado. Lembre-se que para descriptografar é necessáio utilizar uma chave privada");
        } catch (InvalidKeySpecException ex) {
            return ResponseEntity.internalServerError().body("Erro na chave ou no texto enviado. Lembre-se que para descriptografar é necessáio utilizar uma chave privada");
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
            if (loggedUser.asymmetric_text == null || loggedUser.asymmetric_text.isEmpty())
                return ResponseEntity.status(400).body("É necessário gerar a chave antes de prosseguir.");

            var asymmetric_text = CryptographyUtils.RsaDecrypt(model.text, loggedUser.asymmetric_server_private_key);
            if (asymmetric_text.equals(loggedUser.asymmetric_text)) {
                var challenge = _challengeRepository.getUserChallenges(loggedUser.id).stream()
                        .filter(p -> p.challenge_id == Challenge.AsymmetricCryptographic.getValue()).findFirst().get();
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
}