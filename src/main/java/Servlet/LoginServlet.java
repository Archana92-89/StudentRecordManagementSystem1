package Servlet;

import util.EmailSend;
import util.OTPGenerate;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String email = req.getParameter("email");

        if (email == null || email.isEmpty()) {
            res.getWriter().println("Email is required");
            return;
        }

        String otp = OTPGenerate.generateOTP();

        HttpSession session = req.getSession();
        session.setAttribute("otp", otp);
        session.setAttribute("email", email);
        session.setAttribute("otpTime", System.currentTimeMillis());

        EmailSend.sendEmail(
                email,
                "Login OTP",
                "Your OTP is: " + otp + "\nValid for 2 minutes."
        );

        res.sendRedirect("otp.html");
    }
}
