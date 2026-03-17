package br.com.ctfpost.utils;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class CryptographyUtils {

    private static final String ALG_AES = "AES/GCM/NoPadding";
    private static final int TAG_LENGTH = 128;
    private static final int IV_LENGTH = 12;

    private static final String ALG_RSA = "RSA/ECB/PKCS1Padding";
    private static final int KEY_SIZE = 2048;

    public static String generateAesKeyBase64() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256, SecureRandom.getInstanceStrong());
        SecretKey key = keyGen.generateKey();
        byte[] keyBytes = key.getEncoded();
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    public static String AesEncrypt(String text, String base64Key) throws Exception {
        if (text == null || text.isEmpty())
            throw new IllegalArgumentException("Texto não pode ser nulo/vazio");

        byte[] chaveBytes = Base64.getDecoder().decode(base64Key);
        SecretKey key = new SecretKeySpec(chaveBytes, "AES");

        byte[] iv = new byte[IV_LENGTH];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALG_AES);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        byte[] ciphertext = cipher.doFinal(text.getBytes("UTF-8"));

        byte[] resultado = new byte[IV_LENGTH + ciphertext.length];
        System.arraycopy(iv, 0, resultado, 0, IV_LENGTH);
        System.arraycopy(ciphertext, 0, resultado, IV_LENGTH, ciphertext.length);
        return Base64.getEncoder().encodeToString(resultado);
    }

    public static String AesDecrypt(String cipherText, String base64Key) throws Exception {
        if (cipherText == null || cipherText.isEmpty())
            throw new IllegalArgumentException("Texto cifrado inválido");

        byte[] chaveBytes = Base64.getDecoder().decode(base64Key);
        SecretKey key = new SecretKeySpec(chaveBytes, "AES");

        // Extrai IV e ciphertext
        byte[] dados = Base64.getDecoder().decode(cipherText);
        if (dados.length < IV_LENGTH)
            throw new IllegalArgumentException("Dados inválidos");

        byte[] iv = new byte[IV_LENGTH];
        System.arraycopy(dados, 0, iv, 0, IV_LENGTH);
        byte[] ciphertext = new byte[dados.length - IV_LENGTH];
        System.arraycopy(dados, IV_LENGTH, ciphertext, 0, ciphertext.length);

        // Decriptografa
        Cipher cipher = Cipher.getInstance(ALG_AES);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        byte[] plaintext = cipher.doFinal(ciphertext);

        return new String(plaintext, "UTF-8");
    }

    public static KeyPair generateRsaKeys() throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(KEY_SIZE);
        return keyGen.generateKeyPair();
    }
}