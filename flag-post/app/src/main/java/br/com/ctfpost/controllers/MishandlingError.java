package br.com.ctfpost.controllers;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.ctfpost.enums.Challenge;
import br.com.ctfpost.repository.ChallengeRepository;
import br.com.ctfpost.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;

@RestController()
@RequestMapping("mishandling-error")
public class MishandlingError extends BaseController {

    @Autowired
    private UserRepository _userRepository;

    @Autowired
    private ChallengeRepository _challengeRepository;

    @GetMapping("divide")
    public ResponseEntity<?> welcome(HttpServletRequest request, @RequestParam(required = false) String n1,
            @RequestParam(required = false) String n2) {

        var loggedUser = getLoggedUser(request, _userRepository);
        if (loggedUser == null)
            return ResponseEntity.status(401).body("Não autorizado.");

        var number1 = onlyNumbers(n1);
        var number2 = onlyNumbers(n2);

        try {
            return ResponseEntity.ok(number1 / number2);
        } catch (Exception ex) {
            var challenge = _challengeRepository.getUserChallenges(loggedUser.id).stream()
                    .filter(p -> p.challenge_id == Challenge.MishandlingError.getValue()).findFirst().get();
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            ex.printStackTrace(pw);
            return ResponseEntity.status(400).body(sw.toString() + challenge.flag);
        }
    }

    private int onlyNumbers(String value) {
        if (value == null)
            return 1;

        value = value.replaceAll("[^0-9]", "");

        if (value.isEmpty())
            return 1;

        return Integer.parseInt(value);
    }
}