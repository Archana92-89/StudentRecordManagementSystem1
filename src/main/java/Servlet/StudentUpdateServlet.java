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
import util.PdfGenerate;
import util.EmailSend;

@WebServlet("/updateStudent")
public class StudentUpdateServlet extends HttpServlet {

    // ✅ GET → POST (405 fix)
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
            String rollStr = request.getParameter("rollNo");
            if (rollStr == null || rollStr.trim().isEmpty()) {
                out.println("<h3 style='color:red'>Roll No is missing ❌</h3>");
                out.println("<a href='student.html'>Go Back</a>");
                return;
            }
            int rollNo = Integer.parseInt(rollStr);

            // ✅ 2️⃣ Other parameters
            String name = request.getParameter("name");
            String className = request.getParameter("className");
            String course = request.getParameter("course");
            String email = request.getParameter("email");

            String marksStr = request.getParameter("marks");
            if (marksStr == null || marksStr.trim().isEmpty()) {
                out.println("<h3>Marks missing ❌</h3>");
                return;
            }
            int marks = Integer.parseInt(marksStr);

            Connection con = DBConnection.getConnection();

            // ✅ 3️⃣ UPDATE query
            String updateSql =
                "UPDATE ARCHANA1.STUDENT SET NAME=?, CLASSNAME=?, COURSE=?, EMAIL=?, MARKS=? WHERE ROLLNO=?";

            PreparedStatement ps = con.prepareStatement(updateSql);
            ps.setString(1, name);
            ps.setString(2, className);
            ps.setString(3, course);
            ps.setString(4, email);
            ps.setInt(5, marks);
            ps.setInt(6, rollNo);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                // ✅ 4️⃣ Fetch UPDATED record
                String fetchSql = "SELECT * FROM ARCHANA1.STUDENT WHERE ROLLNO=?";
                PreparedStatement fetchPs = con.prepareStatement(fetchSql);
                fetchPs.setInt(1, rollNo);
                ResultSet rs = fetchPs.executeQuery();

                // ✅ 5️⃣ Generate PDF
                String pdfPath = PdfGenerate.createPDF(rs);

                // ✅ 6️⃣ Email
                if (email != null && !email.trim().isEmpty()) {

                    String subject = "Student Record Updated";
                    String message =
                            "Hello " + name + ",\n\n" +
                            "Your student record has been updated successfully.\n\n" +
                            "Updated Details:\n" +
                            "Roll No : " + rollNo + "\n" +
                            "Name    : " + name + "\n" +
                            "Class   : " + className + "\n" +
                            "Course  : " + course + "\n" +
                            "Marks   : " + marks + "\n\n" +
                            "Attached PDF contains updated record.\n\n" +
                            "Regards.";

                    EmailSend.sendEmailWithAttachment(
                            email,
                            subject,
                            message,
                            pdfPath
                    );
                }

                out.println("<h2 style='color:green'>Student Updated Successfully ✅</h2>");
                out.println("<h3>PDF Generated & Email Sent 📄📧</h3>");

            } else {
                out.println("<h3>Student Not Found ❌</h3>");
            }

            out.println("<br><a href='student.html'>⬅ Go Back</a>");
            con.close();

        } catch (NumberFormatException e) {
            out.println("<h3>Invalid Number Format ❌</h3>");
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }
}
