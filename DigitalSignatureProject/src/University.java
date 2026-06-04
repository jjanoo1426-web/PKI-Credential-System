import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Scanner;

public class University {

    public static void signDiploma(
            String universityName,
            String studentFile,
            String studentName,
            String degree,
            String graduationYear) {

        try {

            new File("documents").mkdirs();
            new File("signatures").mkdirs();

            String diploma =
                    "University: "
                    + universityName
                    + "\n"

                    + "Student Name: "
                    + studentName
                    + "\n"

                    + "Degree: "
                    + degree
                    + "\n"

                    + "Graduation Year: "
                    + graduationYear;

            String diplomaPath =
                    "documents/"
                    + studentFile
                    + "_diploma.txt";

            String signaturePath =
                    "signatures/"
                    + studentFile
                    + ".sig";

            Files.write(
                    Paths.get(
                            diplomaPath),
                    diploma.getBytes());

            byte[] documentBytes =
                    Files.readAllBytes(
                            Paths.get(
                                    diplomaPath));

            byte[] privateKeyBytes =
                    Files.readAllBytes(
                            Paths.get(
                                    "keys/"
                                    + universityName
                                    + "_private.key"));

            PKCS8EncodedKeySpec keySpec =
                    new PKCS8EncodedKeySpec(
                            privateKeyBytes);

            KeyFactory keyFactory =
                    KeyFactory.getInstance(
                            "EC");

            PrivateKey universityPrivateKey =
                    keyFactory.generatePrivate(
                            keySpec);

            Signature signature =
                    Signature.getInstance(
                            "SHA256withECDSA");

            signature.initSign(
                    universityPrivateKey);

            signature.update(
                    documentBytes);

            byte[] digitalSignature =
                    signature.sign();

            Files.write(
                    Paths.get(
                            signaturePath),
                    digitalSignature);

            System.out.println(
                    "\nDiploma signed successfully!");

            System.out.println(
                    "Diploma File: "
                    + diplomaPath);

            System.out.println(
                    "Signature File: "
                    + signaturePath);

            System.out.println(
                    "Certificate File: certificates/"
                    + universityName
                    + ".cert");
        }

        catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        try {

            Scanner input =
                    new Scanner(System.in);

            System.out.println(
                    "Enter University Name:");

            String universityName =
                    input.nextLine()
                            .trim()
                            .toUpperCase();

            String privateKeyPath =
                    "keys/"
                    + universityName
                    + "_private.key";

            if (!Files.exists(
                    Paths.get(
                            privateKeyPath))) {

                System.out.println(
                        "University does not exist.");

                System.out.println(
                        "Missing key file: "
                        + privateKeyPath);
                        return;
            }

            System.out.println(
                    "Enter Student File Name:");

            String studentFile =
                    input.nextLine()
                            .trim()
                            .toLowerCase();

            System.out.println(
                    "Enter Student Full Name:");

            String studentName =
                    input.nextLine()
                            .trim();

            System.out.println(
                    "Enter Degree:");

            String degree =
                    input.nextLine()
                            .trim();

            System.out.println(
                    "Enter Graduation Year:");

            String graduationYear =
                    input.nextLine()
                            .trim();

            signDiploma(
                    universityName,
                    studentFile,
                    studentName,
                    degree,
                    graduationYear);

            input.close();
        }

        catch (Exception e) {

            e.printStackTrace();
        }
    }
}