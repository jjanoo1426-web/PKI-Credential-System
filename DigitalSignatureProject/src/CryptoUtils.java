import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.ECGenParameterSpec;

public class CryptoUtils {

    public static KeyPair generateECCKeyPair()
            throws Exception {

        KeyPairGenerator keyGen =
                KeyPairGenerator.getInstance("EC");

        ECGenParameterSpec ecSpec =
                new ECGenParameterSpec(
                        "secp256r1");

        keyGen.initialize(ecSpec);

        return keyGen.generateKeyPair();
    }

    public static void saveKey(
            String path,
            byte[] key)
            throws Exception {

        FileOutputStream fos =
                new FileOutputStream(path);

        fos.write(key);

        fos.close();
    }

    public static void generateUniversityKeys(
            String universityName)
            throws Exception {

        KeyPair universityKeys =
                generateECCKeyPair();

        saveKey(
                "keys/"
                + universityName
                + "_public.key",

                universityKeys
                        .getPublic()
                        .getEncoded()
        );

        saveKey(
                "keys/"
                + universityName
                + "_private.key",

                universityKeys
                        .getPrivate()
                        .getEncoded()
        );
    }

    public static void main(String[] args) {

        try {

            new File("keys").mkdirs();

            KeyPair caKeys =
                    generateECCKeyPair();

            saveKey(
                    "keys/ca_public.key",

                    caKeys
                            .getPublic()
                            .getEncoded()
            );

            saveKey(
                    "keys/ca_private.key",

                    caKeys
                            .getPrivate()
                            .getEncoded()
            );

            generateUniversityKeys(
                    "KAU");

            generateUniversityKeys(
                    "KSU");

            generateUniversityKeys(
                    "UQU");

            System.out.println(
                    "Keys generated successfully!"
            );
        }

        catch (Exception e) {

            e.printStackTrace();
        }
    }
}