package Servlet;

import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/loginpassword")
public class LoginWithEmail extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Demo login (hardcoded)
        if (email.equals("admin@gmail.com") && password.equals("12345")) {

            HttpSession session = request.getSession();
            session.setAttribute("email", email);

            response.sendRedirect("student.html");

        } else {
            response.getWriter().println("Invalid Email or Password");
        }
    }
}
