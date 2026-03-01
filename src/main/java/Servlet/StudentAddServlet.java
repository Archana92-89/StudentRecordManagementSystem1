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

@WebServlet("/addStudent")
public class StudentAddServlet extends HttpServlet {

    // ✅ GET → POST (405 fix)
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        doPost(request, response);
    }

    // ✅ ADD logic
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        Connection con = null;
        PreparedStatement ps = null;
        PreparedStatement fetchPs = null;
        ResultSet rs = null;

        try {
            // 🔐 NULL CHECK (IMPORTANT)
            String rollStr = request.getParameter("rollNo");
            String marksStr = request.getParameter("marks");

            if (rollStr == null || rollStr.trim().isEmpty()
                    || marksStr == null || marksStr.trim().isEmpty()) {

                out.println("<h3>Roll No / Marks missing ❌</h3>");
                return;
            }

            int rollNo = Integer.parseInt(rollStr);
            int marks = Integer.parseInt(marksStr);

            String name = request.getParameter("name");
            String className = request.getParameter("className");
            String course = request.getParameter("course");
            String email = request.getParameter("email");

            con = DBConnection.getConnection();

            // 🔹 INSERT
            String insertSql =
                "INSERT INTO ARCHANA1.STUDENT (ROLLNO, NAME, CLASSNAME, COURSE, EMAIL, MARKS) VALUES (?,?,?,?,?,?)";

            ps = con.prepareStatement(insertSql);
            ps.setInt(1, rollNo);
            ps.setString(2, name);
            ps.setString(3, className);
            ps.setString(4, course);
            ps.setString(5, email);
            ps.setInt(6, marks);

            int i = ps.executeUpdate();

            if (i > 0) {

                // 🔹 FETCH ALL
                String fetchSql = "SELECT * FROM ARCHANA1.STUDENT ORDER BY ROLLNO";
                fetchPs = con.prepareStatement(fetchSql);
                rs = fetchPs.executeQuery();

                // 🔹 PDF
                String pdfPath = PdfGenerate.createPDF(rs);

                if (pdfPath == null) {
                    out.println("<h3>PDF generation failed ❌</h3>");
                    return;
                }

                // 🔹 EMAIL
                if (email != null && !email.isEmpty()) {

                    String subject = "Student Record Added Successfully";
                    String message =
                            "Hello " + name + ",\n\n" +
                            "Your student record has been added successfully.\n" +
                            "Please find attached PDF containing student records.\n\n" +
                            "Thank you.";

                    EmailSend.sendEmailWithAttachment(
                            email,
                            subject,
                            message,
                            pdfPath
                    );
                }

                out.println("<h2>Student Added Successfully ✅</h2>");
                out.println("<h3>PDF Generated & Email Sent 📄📧</h3>");

            } else {
                out.println("<h2>Insertion Failed ❌</h2>");
            }

            out.println("<br><a href='student.html'>Go Back</a>");

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (ps != null) ps.close(); } catch (Exception e) {}
            try { if (fetchPs != null) fetchPs.close(); } catch (Exception e) {}
            try { if (con != null) con.close(); } catch (Exception e) {}
        }
    }
}
