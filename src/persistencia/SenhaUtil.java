/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 *
 * @author Eryck
 */
public class SenhaUtil {

    private SenhaUtil() {
    }

    public static String gerarHash(String senhaPura) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            String saltB64 = Base64.getEncoder().encodeToString(salt);
            String hashB64 = sha256(saltB64, senhaPura);
            return saltB64 + ":" + hashB64;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algoritmo SHA-256 indisponível.", e);
        }
    }

    public static boolean verificarSenha(String senhaDigitada, String senhaArmazenada) {
        if (senhaDigitada == null || senhaArmazenada == null) {
            return false;
        }
        if (!senhaArmazenada.contains(":")) {
            return senhaDigitada.equals(senhaArmazenada);
        }
        try {
            String[] partes = senhaArmazenada.split(":", 2);
            String hashCalculado = sha256(partes[0], senhaDigitada);
            return hashCalculado.equals(partes[1]);
        } catch (NoSuchAlgorithmException e) {
            return false;
        }
    }

    private static String sha256(String salt, String senha) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest((salt + senha).getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(digest);
    }
}   