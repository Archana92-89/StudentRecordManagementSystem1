package Servlet;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/student")
public class StudentControllerServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        doPost(request, response); // 👈 GET ko POST me bhej do
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 🔐 session check
    	HttpSession session = request.getSession(false);

    	if (session == null || session.getAttribute("loggedInUser") == null) {
    	    response.sendRedirect("login.html");
    	    return;
    	}

        String action = request.getParameter("action");

        if ("add".equals(action)) {
            request.getRequestDispatcher("addStudent").forward(request, response);
        }
        else if ("update".equals(action)) {
            request.getRequestDispatcher("updateStudent").forward(request, response);
        }
        else if ("delete".equals(action)) {
            request.getRequestDispatcher("deleteStudent").forward(request, response);
        }
        else if ("view".equals(action)) {
            String rollNo = request.getParameter("rollNo");

            if (rollNo == null || rollNo.trim().isEmpty()) {
                response.getWriter().println("<h3>Roll No is missing ❌</h3><a href='student.html'>Go Back</a>");
                return;
            }

            // Forward with attribute
            request.setAttribute("rollNo", rollNo);
            request.getRequestDispatcher("viewStudent").forward(request, response);
        }


        else {
            response.getWriter().println("<h3>No Action Selected</h3>");
        }
    }
}
