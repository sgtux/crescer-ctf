package br.com.ctfpost.utils;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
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

        byte[] dados = Base64.getDecoder().decode(cipherText);
        if (dados.length < IV_LENGTH)
            throw new IllegalArgumentException("Dados inválidos");

        byte[] iv = new byte[IV_LENGTH];
        System.arraycopy(dados, 0, iv, 0, IV_LENGTH);
        byte[] ciphertext = new byte[dados.length - IV_LENGTH];
        System.arraycopy(dados, IV_LENGTH, ciphertext, 0, ciphertext.length);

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

    public static String RsaEncrypt(String text, String publicKeyBase64) throws Exception {
        PublicKey publicKey = publicKeyFromBase64(publicKeyBase64);
        Cipher cipher = Cipher.getInstance(ALG_RSA);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] ciphertext = cipher.doFinal(text.getBytes("UTF-8"));
        return Base64.getEncoder().encodeToString(ciphertext);
    }

    public static String RsaDecrypt(String textoCifrado, String privateKeyBase64) throws Exception {
        PrivateKey privateKey = privateKeyFromBase64(privateKeyBase64);
        byte[] ciphertext = Base64.getDecoder().decode(textoCifrado);
        Cipher cipher = Cipher.getInstance(ALG_RSA);
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] plaintext = cipher.doFinal(ciphertext);
        return new String(plaintext, "UTF-8");
    }

    public static String publicKeyToBase64(PublicKey publicKey) {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }

    public static String privateKeyToBase64(PrivateKey privateKey) {
        return Base64.getEncoder().encodeToString(privateKey.getEncoded());
    }

    public static PrivateKey privateKeyFromBase64(String privateKeyBase64) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(privateKeyBase64);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePrivate(keySpec);
    }

    public static PublicKey publicKeyFromBase64(String publicKeyBase64) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(publicKeyBase64);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(keySpec);
    }
}