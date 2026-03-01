package Servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/verifyOtp")
public class OTPVerifyServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        if (session == null) {
            res.sendRedirect("login.html");
            return;
        }

        String sessionOtp = (String) session.getAttribute("otp");
        String userOtp = req.getParameter("otp");
        Long otpTime = (Long) session.getAttribute("otpTime");

        // OTP expire check (2 min)
        if (otpTime == null || System.currentTimeMillis() - otpTime > 2 * 60 * 1000) {
            session.invalidate();
            res.getWriter().println("OTP expired. Please login again.");
            return;
        }

        if (sessionOtp != null && sessionOtp.equals(userOtp)) {
            session.removeAttribute("otp");
            session.removeAttribute("otpTime");
            session.setAttribute("loggedIn", true);


            res.sendRedirect("student.html");
 // dashboard
        } else {
            res.getWriter().println("Invalid OTP");
        }
    }
}
