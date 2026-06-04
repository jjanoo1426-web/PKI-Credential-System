import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

public class CertificateAuthority {

    public static void issueCertificate(
            String universityName) {

        try {

            byte[] publicKeyBytes =
                    Files.readAllBytes(
                            Paths.get(
                                    "keys/"
                                    + universityName
                                    + "_public.key"));

            byte[] privateKeyBytes =
                    Files.readAllBytes(
                            Paths.get(
                                    "keys/ca_private.key"));

            PKCS8EncodedKeySpec keySpec =
                    new PKCS8EncodedKeySpec(
                            privateKeyBytes);

            KeyFactory keyFactory =
                    KeyFactory.getInstance("EC");

            PrivateKey caPrivateKey =
                    keyFactory.generatePrivate(
                            keySpec);

            Signature signature =
                    Signature.getInstance(
                            "SHA256withECDSA");

            signature.initSign(
                    caPrivateKey);

            signature.update(
                    publicKeyBytes);

            byte[] certSignature =
                    signature.sign();

            String certificate =
                    "University:"
                    + universityName

                    + "\n-----PUBLICKEY-----\n"

                    + Base64.getEncoder()
                            .encodeToString(
                                    publicKeyBytes)

                    + "\n-----SIGNATURE-----\n"

                    + Base64.getEncoder()
                            .encodeToString(
                                    certSignature);

            Files.write(
                    Paths.get(
                            "certificates/"
                            + universityName
                            + ".cert"),
                    certificate.getBytes());

            System.out.println(
                    universityName
                    + " certificate issued successfully!");
        }

        catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        issueCertificate(
                "KAU");

        issueCertificate(
                "KSU");

        issueCertificate(
                "UQU");
    }
}