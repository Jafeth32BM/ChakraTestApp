package com.jafethBM.ChakrayTesting.services;

import org.springframework.stereotype.Service; // Importar esto
import java.security.spec.KeySpec;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.IvParameterSpec;

@Service
public class EncriptarAE256 {
    private SecretKeySpec secretKey;
    private static final String SECRET = "8Y{L6pgtlV$U4McHv6-9),NwK4$?](\\t";
    private static final String SALT = "=wtAj7n!Lk49\\{p.g&I15PF#eg:@!i|~";

    public EncriptarAE256() {
        SecretKeyFactory keyFactory;
        KeySpec keySpec;

        try {
            keyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            keySpec = new PBEKeySpec(SECRET.toCharArray(), SALT.getBytes(), 65536, 256);
            SecretKey tmp = keyFactory.generateSecret(keySpec);
            this.secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al inicializar la clave AES.", e);
        }
    }

    public String getAES(String data) {
        byte[] iv = new byte[16];

        try {
            IvParameterSpec ivParams = new IvParameterSpec(iv);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, this.secretKey, ivParams);
            byte[] encrypted = cipher.doFinal(data.getBytes("UTF-8"));
            return java.util.Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            System.err.println("Error while encrypting: " + e.toString());
        }
        return null;
    }
}