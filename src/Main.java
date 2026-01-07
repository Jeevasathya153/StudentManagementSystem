import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StudentService service = new StudentService();
        int loginChoice;

        do {
            loginChoice = LoginService.loginMenu(sc);

            switch (loginChoice) {

                // ================= ADMIN LOGIN =================
                case 1:
                    if (!LoginService.adminLogin(sc)) break;
                    adminMenu(sc, service);
                    break;

                // ================= STUDENT LOGIN =================
                case 2:
                    String sid = LoginService.studentLogin(sc, service);
                    if (sid != null) {
                        studentMenu(sc, service, sid);
                    }
                    break;

                case 3:
                    System.out.println("👋 Exiting... Thank you!");
                    MongoDBConnection.closeConnection();
                    break;

                default:
                    System.out.println("❌ Invalid Choice!");
            }
        } while (loginChoice != 3);
        sc.close();
    }

    // ================= ADMIN MENU =================
    static void adminMenu(Scanner sc, StudentService service) {
        int choice;
        do {
            System.out.println("\n╔═══════════════════════════════════════════════════════╗");
            System.out.println("║        STUDENT MANAGEMENT SYSTEM (ADMIN)              ║");
            System.out.println("╠═══════════════════════════════════════════════════════╣");
            System.out.println("║  STUDENT MANAGEMENT                                   ║");
            System.out.println("║    1. Add Student          2. View All Students       ║");
            System.out.println("║    3. Search Student       4. Update Student          ║");
            System.out.println("║    5. Delete Student                                  ║");
            System.out.println("╠═══════════════════════════════════════════════════════╣");
            System.out.println("║  ACADEMIC MANAGEMENT                                  ║");
            System.out.println("║    6. Update Academics     7. Attendance Report       ║");
            System.out.println("╠═══════════════════════════════════════════════════════╣");
            System.out.println("║  FEE MANAGEMENT                                       ║");
            System.out.println("║    8. Update Fees          9. Fee Report              ║");
            System.out.println("╠═══════════════════════════════════════════════════════╣");
            System.out.println("║  SCHOLARSHIP MANAGEMENT                               ║");
            System.out.println("║   10. View Pending        11. Approve/Reject          ║");
            System.out.println("║   12. Scholarship Report                              ║");
            System.out.println("╠═══════════════════════════════════════════════════════╣");
            System.out.println("║   13. Logout                                          ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝");
            System.out.print("Enter Choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: // Add Student
                    System.out.print("Enter ID: ");
                    String id = sc.nextLine();
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Age: ");
                    int age = sc.nextInt(); sc.nextLine();
                    System.out.print("Enter Department: ");
                    String dept = sc.nextLine();
                    System.out.print("Enter Email: ");
                    String email = sc.nextLine();
                    service.addStudent(new Student(id, name, age, dept, email));
                    break;

                case 2: // View All
                    service.viewStudents();
                    break;

                case 3: // Search
                    System.out.print("Enter ID to Search: ");
                    service.searchStudent(sc.nextLine());
                    break;

                case 4: // Update Student
                    System.out.print("Enter ID to Update: ");
                    String uid = sc.nextLine();
                    System.out.print("New Name (or press Enter to skip): ");
                    String newName = sc.nextLine();
                    System.out.print("New Age (or press Enter to skip): ");
                    String ageInput = sc.nextLine();
                    Integer newAge = ageInput.isEmpty() ? null : Integer.parseInt(ageInput);
                    System.out.print("New Department (or press Enter to skip): ");
                    String newDept = sc.nextLine();
                    System.out.print("New Email (or press Enter to skip): ");
                    String newEmail = sc.nextLine();
                    service.updateStudent(uid, newName.isEmpty() ? null : newName, newAge, 
                        newDept.isEmpty() ? null : newDept, newEmail.isEmpty() ? null : newEmail);
                    break;

                case 5: // Delete
                    System.out.print("Enter ID to Delete: ");
                    service.deleteStudent(sc.nextLine());
                    break;

                case 6: // Update Academics
                    System.out.print("Enter Student ID: ");
                    String acadId = sc.nextLine();
                    System.out.print("Semester (or Enter to skip): ");
                    String semInput = sc.nextLine();
                    Integer sem = semInput.isEmpty() ? null : Integer.parseInt(semInput);
                    System.out.print("CGPA (or Enter to skip): ");
                    String cgpaInput = sc.nextLine();
                    Double cgpa = cgpaInput.isEmpty() ? null : Double.parseDouble(cgpaInput);
                    System.out.print("Attendance % (or Enter to skip): ");
                    String attInput = sc.nextLine();
                    Double att = attInput.isEmpty() ? null : Double.parseDouble(attInput);
                    service.updateAcademics(acadId, sem, cgpa, att);
                    break;

                case 7: // Attendance Report
                    service.viewAttendanceReport();
                    break;

                case 8: // Update Fees
                    System.out.print("Enter Student ID: ");
                    String feeId = sc.nextLine();
                    System.out.print("Total Fees (or Enter to skip): ");
                    String totalInput = sc.nextLine();
                    Double total = totalInput.isEmpty() ? null : Double.parseDouble(totalInput);
                    System.out.print("Paid Fees (or Enter to skip): ");
                    String paidInput = sc.nextLine();
                    Double paid = paidInput.isEmpty() ? null : Double.parseDouble(paidInput);
                    service.updateFees(feeId, total, paid);
                    break;

                case 9: // Fee Report
                    service.viewFeeReport();
                    break;

                case 10: // View Pending Scholarships
                    service.viewPendingScholarships();
                    break;

                case 11: // Approve/Reject Scholarship
                    System.out.print("Enter Student ID: ");
                    String schId = sc.nextLine();
                    System.out.print("Enter Status (APPROVED/REJECTED): ");
                    String status = sc.nextLine().toUpperCase();
                    if (status.equals("APPROVED") || status.equals("REJECTED")) {
                        service.updateScholarshipStatus(schId, status);
                    } else {
                        System.out.println("❌ Invalid status!");
                    }
                    break;

                case 12: // Scholarship Report
                    service.viewScholarshipReport();
                    break;

                case 13:
                    System.out.println("👋 Admin Logged Out");
                    break;

                default:
                    System.out.println("❌ Invalid Choice!");
            }
        } while (choice != 13);
    }

    // ================= STUDENT MENU =================
    static void studentMenu(Scanner sc, StudentService service, String studentId) {
        int choice;
        do {
            System.out.println("\n╔═══════════════════════════════════════════════════════╗");
            System.out.println("║           STUDENT PORTAL - Welcome!                   ║");
            System.out.println("╠═══════════════════════════════════════════════════════╣");
            System.out.println("║    1. View My Profile                                 ║");
            System.out.println("║    2. View My Academics                               ║");
            System.out.println("║    3. View My Fee Details                             ║");
            System.out.println("║    4. View My Scholarship                             ║");
            System.out.println("║    5. Apply for Scholarship                           ║");
            System.out.println("║    6. Logout                                          ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝");
            System.out.print("Enter Choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    service.viewMyDetails(studentId);
                    break;

                case 2:
                    service.viewMyAcademics(studentId);
                    break;

                case 3:
                    service.viewMyFees(studentId);
                    break;

                case 4:
                    service.viewMyScholarship(studentId);
                    break;

                case 5: // Apply for Scholarship
                    System.out.println("\nScholarship Types: MERIT, NEED-BASED, SPORTS, MINORITY");
                    System.out.print("Enter Scholarship Type: ");
                    String type = sc.nextLine().toUpperCase();
                    System.out.print("Enter Requested Amount: ");
                    double amount = sc.nextDouble(); sc.nextLine();
                    service.applyScholarship(studentId, type, amount);
                    break;

                case 6:
                    System.out.println("👋 Logged Out from Student Portal");
                    break;

                default:
                    System.out.println("❌ Invalid Choice!");
            }
        } while (choice != 6);
    }
}
//java -cp "out;lib/*" Main