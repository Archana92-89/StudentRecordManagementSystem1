package Servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
@WebServlet("/google-callback")
public class GoogleCallbackServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String code = request.getParameter("code");

        if (code != null) {

            HttpSession session = request.getSession();
            session.setAttribute("loggedInUser", "googleUser"); 
            // ya email / name baad me set kar sakte ho

            response.sendRedirect("student.html");

        } else {
            response.getWriter().println("Google Login Failed");
        }
    }
}
