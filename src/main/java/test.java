import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

public class test {
    public static void main(String[] args) {
        SecretKey key = Jwts.SIG.HS256.key().build();
        //Jwts.SIG.HS256 selects the HS256 signing algorithm.
        //.key() creates a key builder for that algorithm.
        //.build() generates the actual cryptographic key
        String secret = Encoders.BASE64.encode(key.getEncoded());
        //key.getEncoded() retrieves the raw key bytes.
        //Encoders.BASE64.encode(...) converts those bytes into a Base64 string.
        System.out.println(secret);
        //generated a cryptographically secure secret key for signing and verifying JWTs using HS256.
    }

}
