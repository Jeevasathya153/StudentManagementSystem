import com.mongodb.client.MongoCollection;
import org.bson.Document;

public class StudentService {
    private MongoCollection<Document> studentCollection;

    public StudentService() {
        studentCollection = MongoDBConnection.getCollection();
    }

    // ================= BASIC CRUD =================
    public void addStudent(Student student) {
        Document doc = new Document("id", student.getId())
                .append("name", student.getName())
                .append("age", student.getAge())
                .append("department", student.getDepartment())
                .append("email", student.getEmail())
                .append("semester", student.getSemester())
                .append("cgpa", student.getCgpa())
                .append("attendance", student.getAttendance())
                .append("totalFees", student.getTotalFees())
                .append("paidFees", student.getPaidFees())
                .append("scholarshipType", student.getScholarshipType())
                .append("scholarshipAmount", student.getScholarshipAmount())
                .append("scholarshipStatus", student.getScholarshipStatus());
        studentCollection.insertOne(doc);
        System.out.println("✅ Student added successfully!");
    }

    public void viewStudents() {
        System.out.println("\n========== ALL STUDENTS ==========");
        for (Document doc : studentCollection.find()) {
            System.out.printf("ID: %-10s | Name: %-15s | Dept: %-10s | Sem: %d | CGPA: %.2f | Attendance: %.1f%%\n",
                doc.getString("id"), doc.getString("name"), doc.getString("department"),
                doc.getInteger("semester", 1), doc.getDouble("cgpa") != null ? doc.getDouble("cgpa") : 0.0,
                doc.getDouble("attendance") != null ? doc.getDouble("attendance") : 0.0);
        }
    }

    public void searchStudent(String id) {
        Document student = studentCollection.find(new Document("id", id)).first();
        if (student != null) {
            printStudentDetails(student);
        } else {
            System.out.println("❌ Student not found.");
        }
    }

    public void updateStudent(String id, String newName, Integer newAge, String newDept, String newEmail) {
        Document query = new Document("id", id);
        Document updateFields = new Document();
        if (newName != null && !newName.isEmpty()) updateFields.append("name", newName);
        if (newAge != null) updateFields.append("age", newAge);
        if (newDept != null && !newDept.isEmpty()) updateFields.append("department", newDept);
        if (newEmail != null && !newEmail.isEmpty()) updateFields.append("email", newEmail);

        if (!updateFields.isEmpty()) {
            studentCollection.updateOne(query, new Document("$set", updateFields));
            System.out.println("✅ Student updated successfully!");
        } else {
            System.out.println("⚠️ No fields to update.");
        }
    }

    public void deleteStudent(String id) {
        studentCollection.deleteOne(new Document("id", id));
        System.out.println("✅ Student deleted successfully!");
    }

    // ================= ACADEMIC MANAGEMENT =================
    public void updateAcademics(String id, Integer semester, Double cgpa, Double attendance) {
        Document query = new Document("id", id);
        Document updateFields = new Document();
        if (semester != null) updateFields.append("semester", semester);
        if (cgpa != null) updateFields.append("cgpa", cgpa);
        if (attendance != null) updateFields.append("attendance", attendance);

        if (!updateFields.isEmpty()) {
            studentCollection.updateOne(query, new Document("$set", updateFields));
            System.out.println("✅ Academics updated!");
        }
    }

    public void viewAttendanceReport() {
        System.out.println("\n========== ATTENDANCE REPORT ==========");
        System.out.printf("%-10s | %-15s | %-10s | %s\n", "ID", "Name", "Attendance", "Status");
        System.out.println("----------------------------------------------------");
        for (Document doc : studentCollection.find()) {
            double att = doc.getDouble("attendance") != null ? doc.getDouble("attendance") : 0.0;
            String status = att >= 75 ? "✅ OK" : "⚠️ LOW";
            System.out.printf("%-10s | %-15s | %.1f%%      | %s\n",
                doc.getString("id"), doc.getString("name"), att, status);
        }
    }

    // ================= FEE MANAGEMENT =================
    public void updateFees(String id, Double totalFees, Double paidFees) {
        Document query = new Document("id", id);
        Document updateFields = new Document();
        if (totalFees != null) updateFields.append("totalFees", totalFees);
        if (paidFees != null) updateFields.append("paidFees", paidFees);

        if (!updateFields.isEmpty()) {
            studentCollection.updateOne(query, new Document("$set", updateFields));
            System.out.println("✅ Fee details updated!");
        }
    }

    public void viewFeeReport() {
        System.out.println("\n========== FEE REPORT ==========");
        System.out.printf("%-10s | %-15s | %-10s | %-10s | %-10s | %s\n", 
            "ID", "Name", "Total", "Paid", "Scholarship", "Due");
        System.out.println("--------------------------------------------------------------------------------");
        for (Document doc : studentCollection.find()) {
            double total = doc.getDouble("totalFees") != null ? doc.getDouble("totalFees") : 50000.0;
            double paid = doc.getDouble("paidFees") != null ? doc.getDouble("paidFees") : 0.0;
            double scholarship = doc.getDouble("scholarshipAmount") != null ? doc.getDouble("scholarshipAmount") : 0.0;
            double due = total - paid - scholarship;
            String status = due <= 0 ? "✅ PAID" : "₹" + due;
            System.out.printf("%-10s | %-15s | ₹%-9.0f | ₹%-9.0f | ₹%-9.0f | %s\n",
                doc.getString("id"), doc.getString("name"), total, paid, scholarship, status);
        }
    }

    // ================= SCHOLARSHIP MANAGEMENT =================
    public void applyScholarship(String id, String type, double amount) {
        Document query = new Document("id", id);
        Document updateFields = new Document()
                .append("scholarshipType", type)
                .append("scholarshipAmount", amount)
                .append("scholarshipStatus", "PENDING");
        studentCollection.updateOne(query, new Document("$set", updateFields));
        System.out.println("✅ Scholarship application submitted! Status: PENDING");
    }

    public void updateScholarshipStatus(String id, String status) {
        Document query = new Document("id", id);
        studentCollection.updateOne(query, new Document("$set", new Document("scholarshipStatus", status)));
        System.out.println("✅ Scholarship status updated to: " + status);
    }

    public void viewScholarshipReport() {
        System.out.println("\n========== SCHOLARSHIP REPORT ==========");
        System.out.printf("%-10s | %-15s | %-12s | %-10s | %s\n", "ID", "Name", "Type", "Amount", "Status");
        System.out.println("-----------------------------------------------------------------------");
        for (Document doc : studentCollection.find()) {
            String type = doc.getString("scholarshipType") != null ? doc.getString("scholarshipType") : "NONE";
            double amt = doc.getDouble("scholarshipAmount") != null ? doc.getDouble("scholarshipAmount") : 0.0;
            String status = doc.getString("scholarshipStatus") != null ? doc.getString("scholarshipStatus") : "N/A";
            System.out.printf("%-10s | %-15s | %-12s | ₹%-9.0f | %s\n",
                doc.getString("id"), doc.getString("name"), type, amt, status);
        }
    }

    public void viewPendingScholarships() {
        System.out.println("\n========== PENDING SCHOLARSHIP APPLICATIONS ==========");
        for (Document doc : studentCollection.find(new Document("scholarshipStatus", "PENDING"))) {
            System.out.printf("ID: %s | Name: %s | Type: %s | Amount: ₹%.0f\n",
                doc.getString("id"), doc.getString("name"), 
                doc.getString("scholarshipType"), doc.getDouble("scholarshipAmount"));
        }
    }

    // ================= STUDENT PORTAL =================
    public void viewMyDetails(String id) {
        Document student = studentCollection.find(new Document("id", id)).first();
        if (student != null) {
            printStudentDetails(student);
        } else {
            System.out.println("❌ Student not found.");
        }
    }

    public void viewMyFees(String id) {
        Document doc = studentCollection.find(new Document("id", id)).first();
        if (doc != null) {
            double total = doc.getDouble("totalFees") != null ? doc.getDouble("totalFees") : 50000.0;
            double paid = doc.getDouble("paidFees") != null ? doc.getDouble("paidFees") : 0.0;
            double scholarship = doc.getDouble("scholarshipAmount") != null ? doc.getDouble("scholarshipAmount") : 0.0;
            System.out.println("\n╔═══════════════ MY FEE DETAILS ═══════════════╗");
            System.out.printf("  Total Fees      : ₹%.0f\n", total);
            System.out.printf("  Paid Fees       : ₹%.0f\n", paid);
            System.out.printf("  Scholarship     : ₹%.0f\n", scholarship);
            System.out.printf("  Due Amount      : ₹%.0f\n", total - paid - scholarship);
            System.out.println("╚═══════════════════════════════════════════════╝");
        }
    }

    public void viewMyScholarship(String id) {
        Document doc = studentCollection.find(new Document("id", id)).first();
        if (doc != null) {
            System.out.println("\n╔═══════════════ MY SCHOLARSHIP ═══════════════╗");
            System.out.printf("  Type   : %s\n", doc.getString("scholarshipType") != null ? doc.getString("scholarshipType") : "NONE");
            System.out.printf("  Amount : ₹%.0f\n", doc.getDouble("scholarshipAmount") != null ? doc.getDouble("scholarshipAmount") : 0.0);
            System.out.printf("  Status : %s\n", doc.getString("scholarshipStatus") != null ? doc.getString("scholarshipStatus") : "N/A");
            System.out.println("╚═══════════════════════════════════════════════╝");
        }
    }

    public void viewMyAcademics(String id) {
        Document doc = studentCollection.find(new Document("id", id)).first();
        if (doc != null) {
            double att = doc.getDouble("attendance") != null ? doc.getDouble("attendance") : 0.0;
            System.out.println("\n╔═══════════════ MY ACADEMICS ═══════════════╗");
            System.out.printf("  Semester   : %d\n", doc.getInteger("semester", 1));
            System.out.printf("  CGPA       : %.2f\n", doc.getDouble("cgpa") != null ? doc.getDouble("cgpa") : 0.0);
            System.out.printf("  Attendance : %.1f%% %s\n", att, att >= 75 ? "✅" : "⚠️ Low Attendance!");
            System.out.println("╚═════════════════════════════════════════════╝");
        }
    }

    // ================= HELPER METHODS =================
    private void printStudentDetails(Document doc) {
        double total = doc.getDouble("totalFees") != null ? doc.getDouble("totalFees") : 50000.0;
        double paid = doc.getDouble("paidFees") != null ? doc.getDouble("paidFees") : 0.0;
        double scholarship = doc.getDouble("scholarshipAmount") != null ? doc.getDouble("scholarshipAmount") : 0.0;
        
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║            STUDENT INFORMATION                   ║");
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.printf("  ID          : %s\n", doc.getString("id"));
        System.out.printf("  Name        : %s\n", doc.getString("name"));
        System.out.printf("  Age         : %d\n", doc.getInteger("age", 0));
        System.out.printf("  Department  : %s\n", doc.getString("department"));
        System.out.printf("  Email       : %s\n", doc.getString("email"));
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.println("║            ACADEMIC DETAILS                      ║");
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.printf("  Semester    : %d\n", doc.getInteger("semester", 1));
        System.out.printf("  CGPA        : %.2f\n", doc.getDouble("cgpa") != null ? doc.getDouble("cgpa") : 0.0);
        System.out.printf("  Attendance  : %.1f%%\n", doc.getDouble("attendance") != null ? doc.getDouble("attendance") : 0.0);
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.println("║            FEE DETAILS                           ║");
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.printf("  Total Fees  : ₹%.0f\n", total);
        System.out.printf("  Paid Fees   : ₹%.0f\n", paid);
        System.out.printf("  Scholarship : ₹%.0f\n", scholarship);
        System.out.printf("  Due Fees    : ₹%.0f\n", total - paid - scholarship);
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.println("║            SCHOLARSHIP DETAILS                   ║");
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.printf("  Type        : %s\n", doc.getString("scholarshipType") != null ? doc.getString("scholarshipType") : "NONE");
        System.out.printf("  Amount      : ₹%.0f\n", scholarship);
        System.out.printf("  Status      : %s\n", doc.getString("scholarshipStatus") != null ? doc.getString("scholarshipStatus") : "N/A");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }

    public boolean authenticateStudent(String id, String email) {
        Document query = new Document("id", id).append("email", email);
        return studentCollection.find(query).first() != null;
    }

    public boolean studentExists(String id) {
        return studentCollection.find(new Document("id", id)).first() != null;
    }
}
