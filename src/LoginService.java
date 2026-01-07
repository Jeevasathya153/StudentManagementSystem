import java.util.Scanner;

public class LoginService {

    // Hardcoded Admin Credentials
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    public static int loginMenu(Scanner sc) {
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║       STUDENT MANAGEMENT INFORMATION SYSTEM           ║");
        System.out.println("╠═══════════════════════════════════════════════════════╣");
        System.out.println("║           1. Admin Login                              ║");
        System.out.println("║           2. Student Login                            ║");
        System.out.println("║           3. Exit                                     ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.print("Enter choice: ");
        return sc.nextInt();
    }

    public static boolean adminLogin(Scanner sc) {
        sc.nextLine();
        System.out.print("Enter Admin Username: ");
        String user = sc.nextLine();

        System.out.print("Enter Admin Password: ");
        String pass = sc.nextLine();

        if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
            System.out.println("✅ Admin Login Successful!");
            return true;
        } else {
            System.out.println("❌ Invalid Admin Credentials");
            return false;
        }
    }

    public static String studentLogin(Scanner sc, StudentService service) {
        sc.nextLine();
        System.out.print("Enter Student ID: ");
        String id = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        if (service.authenticateStudent(id, email)) {
            System.out.println("✅ Student Login Successful!");
            return id;
        } else {
            System.out.println("❌ Invalid Student Credentials");
            return null;
        }
    }
}
