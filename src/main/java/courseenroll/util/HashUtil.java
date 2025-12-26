package courseenroll.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/*
    Utility class for hashing passwords
    Uses SHA-256 algorithm to hash passwords
*/
public final class HashUtil
{
    private HashUtil() {}

    // SHA-256 hashing algorithm to avoid storing plaintext 
    public static String sha256(String input)
    {
        try
        {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            
            for (byte b : digest)
            {
                sb.append(String.format("%02x", b));
            }
            
            return sb.toString();
        }
        catch (Exception ex)
        {
            return null;
        }
    }

    // Good practice to avoid timing attacks, prod ready fr
    public static boolean constantTimeEquals(String a, String b)
    {
        if (a == null || b == null || a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++)
        {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        
        return result == 0;
    }
}


