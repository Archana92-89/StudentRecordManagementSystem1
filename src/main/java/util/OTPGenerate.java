package util;

import java.util.Random;

public class OTPGenerate {

    public static String generateOTP() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); // 6 digit
        return String.valueOf(otp);
    }
}
