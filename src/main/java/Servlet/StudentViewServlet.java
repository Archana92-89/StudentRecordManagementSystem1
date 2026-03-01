package Servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import util.DBConnection;
import util.PdfGenerate;
import util.EmailSend;

@WebServlet("/viewStudent")
public class StudentViewServlet extends HttpServlet {

    // ✅ GET → POST (405 fix)
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        Connection con = null;

        try {
            // ✅ 1️⃣ SAFE rollNo (NULL FIX)
        	String rollStr = request.getParameter("rollNo");
        	if (rollStr == null) {
        	    rollStr = (String) request.getAttribute("rollNo");
        	}


        	int rollNo = Integer.parseInt(rollStr);

            con = DBConnection.getConnection();

            String sql =
                "SELECT ROLLNO, NAME, CLASSNAME, COURSE, EMAIL, MARKS " +
                "FROM ARCHANA1.STUDENT WHERE ROLLNO=?";

            PreparedStatement ps = con.prepareStatement(
                    sql,
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_READ_ONLY
            );
            ps.setInt(1, rollNo);
            ResultSet rs = ps.executeQuery();

            boolean found = false;
            String userEmail = null;

            while (rs.next()) {
                found = true;

                int rno = rs.getInt("ROLLNO");
                String name = rs.getString("NAME");
                String className = rs.getString("CLASSNAME");
                String course = rs.getString("COURSE");
                String email = rs.getString("EMAIL");
                int marks = rs.getInt("MARKS");

                if (userEmail == null) userEmail = email;

                out.println("<hr>");
                out.println("Roll No: " + rno + "<br>");
                out.println("Name: " + name + "<br>");
                out.println("Class: " + className + "<br>");
                out.println("Course: " + course + "<br>");
                out.println("Email: " + email + "<br>");
                out.println("Marks: " + marks + "<br>");
            }

            if (found) {
                // ✅ 2️⃣ FULL DB PDF
                String fullDbSql =
                    "SELECT ROLLNO, NAME, CLASSNAME, COURSE, EMAIL, MARKS " +
                    "FROM ARCHANA1.STUDENT ORDER BY ROLLNO";

                PreparedStatement psFull = con.prepareStatement(
                        fullDbSql,
                        ResultSet.TYPE_SCROLL_INSENSITIVE,
                        ResultSet.CONCUR_READ_ONLY
                );
                ResultSet rsFull = psFull.executeQuery();

                String pdfPath = PdfGenerate.createPDF(rsFull);

                // ✅ 3️⃣ Email
                if (userEmail != null && !userEmail.trim().isEmpty()) {
                    String subject = "Student Records PDF";
                    String message =
                            "Hello,\n\n" +
                            "Attached is the PDF containing student records.\n\n" +
                            "Thank you.";

                    EmailSend.sendEmailWithAttachment(
                            userEmail,
                            subject,
                            message,
                            pdfPath
                    );

                    out.println("<h3>PDF sent to email: " + userEmail + " 📧</h3>");
                }

            } else {
                out.println("<h3>No Record Found ❌</h3>");
            }

            out.println("<br><a href='Record.html'>⬅ Go Back</a>");

        } catch (NumberFormatException e) {
            out.println("<h3>Invalid Roll No ❌</h3>");
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        } finally {
            try { if (con != null) con.close(); } catch (Exception e) {}
        }
    }
}
