import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;

public class AuditLogger {

    public static void logVerification(
            String universityName,
            boolean result) {

        try {

            new File("logs").mkdirs();

            FileWriter writer =
                    new FileWriter(
                            "logs/verification_log.txt",
                            true);

            String status;

            if (result) {

                status =
                        "Verification Successful";
            }

            else {

                status =
                        "Verification Failed";
            }

            writer.write(
                    LocalDateTime.now()
                    + " | University: "
                    + universityName
                    + " | "
                    + status
                    + "\n");

            writer.close();
        }

        catch (Exception e) {

            e.printStackTrace();
        }
    }
}