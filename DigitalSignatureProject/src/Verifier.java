import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Scanner;

public class Verifier {

    public static void verifyDiploma(
            String diplomaPath,
            String signaturePath,
            String certificatePath) {

        String universityName = "Unknown";

        try {

            String certificateContent =
                    Files.readString(Paths.get(certificatePath));

            String[] parts =
                    certificateContent.split(
                            "-----PUBLICKEY-----|-----SIGNATURE-----");

            if (parts.length < 3) {

                printFailed(
                        universityName,
                        "Invalid certificate format");

                return;
            }

            universityName =
                    parts[0]
                            .replace("University:", "")
                            .trim();

            String publicKeyBase64 =
                    parts[1].trim();

            String certificateSignatureBase64 =
                    parts[2].trim();

            byte[] caPublicKeyBytes =
                    Files.readAllBytes(
                            Paths.get("keys/ca_public.key"));

            KeyFactory keyFactory =
                    KeyFactory.getInstance("EC");

            PublicKey caPublicKey =
                    keyFactory.generatePublic(
                            new X509EncodedKeySpec(caPublicKeyBytes));

            byte[] universityPublicKeyBytes =
                    Base64.getDecoder()
                            .decode(publicKeyBase64);

            byte[] certificateSignatureBytes =
                    Base64.getDecoder()
                            .decode(certificateSignatureBase64);

            Signature certificateVerifier =
                    Signature.getInstance("SHA256withECDSA");

            certificateVerifier.initVerify(caPublicKey);
            certificateVerifier.update(universityPublicKeyBytes);

            boolean certificateValid =
                    certificateVerifier.verify(certificateSignatureBytes);

            if (!certificateValid) {

                printFailed(
                        universityName,
                        "Certificate signature is invalid");

                return;
            }

            String revokedList =
                    Files.readString(
                            Paths.get("crl/revoked_certs.txt"))
                            .toUpperCase();

            String normalizedUniversityName =
                    universityName.toUpperCase();

            if (revokedList.contains(
                    normalizedUniversityName)) {

                printFailed(
                        universityName,
                        "Certificate is revoked");

                return;
            }

            PublicKey universityPublicKey =
                    keyFactory.generatePublic(
                            new X509EncodedKeySpec(universityPublicKeyBytes));

            byte[] documentBytes =
                    Files.readAllBytes(Paths.get(diplomaPath));

            byte[] signatureBytes =
                    Files.readAllBytes(Paths.get(signaturePath));

            Signature diplomaVerifier =
                    Signature.getInstance("SHA256withECDSA");

            diplomaVerifier.initVerify(universityPublicKey);
            diplomaVerifier.update(documentBytes);

            boolean documentValid;

            try {

                documentValid =
                        diplomaVerifier.verify(signatureBytes);

            } catch (SignatureException e) {

                printFailed(
                        universityName,
                        "Invalid diploma signature format");

                return;
            }

            if (!documentValid) {

                printFailed(
universityName,
                        "Diploma content or signature was modified");

                return;
            }

            System.out.println("Final Verification Result: SUCCESS");
            System.out.println("Reason: Certificate and diploma signature are valid");

            AuditLogger.logVerification(
                    universityName,
                    true);

        } catch (Exception e) {

            printFailed(
                    universityName,
                    "Verification error: " + e.getMessage());
        }
    }

    public static void printFailed(
            String universityName,
            String reason) {

        System.out.println("Final Verification Result: FAILED");
        System.out.println("Reason: " + reason);

        AuditLogger.logVerification(
                universityName,
                false);
    }

    public static void main(String[] args) {

        Scanner input =
                new Scanner(System.in);

        System.out.println("Enter Diploma File Path:");
        String diplomaPath =
                input.nextLine();

        System.out.println("Enter Signature File Path:");
        String signaturePath =
                input.nextLine();

        System.out.println("Enter Certificate File Path:");
        String certificatePath =
                input.nextLine();

        verifyDiploma(
                diplomaPath,
                signaturePath,
                certificatePath);

        input.close();
    }
}