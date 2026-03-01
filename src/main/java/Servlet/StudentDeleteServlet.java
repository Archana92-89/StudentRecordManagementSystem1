package Servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import util.DBConnection;
import util.EmailSend;
import util.PdfGenerate;

@WebServlet("/deleteStudent")
public class StudentDeleteServlet extends HttpServlet {

    // 🔹 GET → POST (405 fix)
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {

            // ✅ 1️⃣ SAFE rollNo fetch (NULL FIX)
            String rollNoStr = request.getParameter("rollNo");

            if (rollNoStr == null || rollNoStr.trim().isEmpty()) {
                out.println("<h3 style='color:red'>Roll No missing ❌</h3>");
                out.println("<a href='student.html'>Go Back</a>");
                return;
            }

            int rollNo = Integer.parseInt(rollNoStr);

            Connection con = DBConnection.getConnection();

            // ✅ 2️⃣ Fetch student BEFORE delete
            String name = null, className = null, course = null, email = null;
            int marks = 0;

            String fetchSql =
                "SELECT NAME, CLASSNAME, COURSE, EMAIL, MARKS FROM Archana1.STUDENT WHERE ROLLNO=?";
            PreparedStatement psFetch = con.prepareStatement(fetchSql);
            psFetch.setInt(1, rollNo);

            ResultSet rs = psFetch.executeQuery();

            if (!rs.next()) {
                out.println("<h3>No Student Found for Roll No: " + rollNo + "</h3>");
                return;
            }

            name = rs.getString("NAME");
            className = rs.getString("CLASSNAME");
            course = rs.getString("COURSE");
            email = rs.getString("EMAIL");
            marks = rs.getInt("MARKS");

            // ✅ 3️⃣ DELETE student
            String deleteSql = "DELETE FROM Archana1.STUDENT WHERE ROLLNO=?";
            PreparedStatement psDelete = con.prepareStatement(deleteSql);
            psDelete.setInt(1, rollNo);

            int rows = psDelete.executeUpdate();

            if (rows > 0) {

                out.println("<h2 style='color:green'>Student Deleted Successfully ✅</h2>");
                out.println("<p>Roll No: " + rollNo + "</p>");

                // ✅ 4️⃣ Fetch FULL DB for PDF
                String fullSql = "SELECT * FROM Archana1.STUDENT ORDER BY ROLLNO";
                PreparedStatement psFull = con.prepareStatement(
                        fullSql,
                        ResultSet.TYPE_SCROLL_INSENSITIVE,
                        ResultSet.CONCUR_READ_ONLY
                );

                ResultSet rsFull = psFull.executeQuery();

                // ✅ 5️⃣ Generate PDF
                String pdfPath = PdfGenerate.createPDF(rsFull);
                out.println("<p>PDF Generated 📄</p>");

                // ✅ 6️⃣ Email send
                if (email != null && !email.trim().isEmpty()) {

                    String subject = "Student Record Deleted";
                    String message =
                            "Hello " + name + ",\n\n" +
                            "Your record has been deleted successfully.\n\n" +
                            "Deleted Details:\n" +
                            "Roll No : " + rollNo + "\n" +
                            "Name    : " + name + "\n" +
                            "Class   : " + className + "\n" +
                            "Course  : " + course + "\n" +
                            "Marks   : " + marks + "\n\n" +
                            "Attached PDF contains remaining students.\n\n" +
                            "Regards.";

                    EmailSend.sendEmailWithAttachment(
                            email,
                            subject,
                            message,
                            pdfPath
                    );

                    out.println("<p>Email Sent to 📧 " + email + "</p>");
                }
            }

            out.println("<br><a href='student.html'>⬅ Back</a>");
            con.close();

        } catch (NumberFormatException e) {
            out.println("<h3>Invalid Roll Number ❌</h3>");
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }
}
