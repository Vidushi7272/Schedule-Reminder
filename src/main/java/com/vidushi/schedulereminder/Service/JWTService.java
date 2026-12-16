package com.vidushi.schedulereminder.Service;

import com.vidushi.schedulereminder.Module.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JWTService {
    private final SecretKey signingKey;
    public JWTService(@Value("${jwt.secret}") String secret){
    //@Value:- It allows Spring to inject a configuration value into a field or constructor.
    byte[] keyBytes= Decoders.BASE64.decode(secret);
    this.signingKey= Keys.hmacShaKeyFor(keyBytes);
    //converted the encoded key into bytes and then into SecretKey object because spring needs key object to operate
    }
    public String generateToken(Long userId, Role role){
        Date now= new Date();//new Date() creates a Date object representing the current time.
        Date expiry= new Date(now.getTime() + 30 * 60 * 1000);
        //now.getTime() returns the number of milliseconds elapsed since: 1 January 1970, 00:00:00 UTC
        // hence expiry time is 30 mins
        return Jwts.builder().subject(userId.toString()).claim("role", role.name()).issuedAt(now).expiration(expiry).signWith(signingKey).compact();
        //Jwts.builder() creates a JWT builder object.
        //The subject (sub) identifies who the token belongs to. The JWT subject is represented as a string claim.
        //A claim is simply a piece of information stored inside the JWT payload.
        //JWT has standard claims such as:
        //- sub – subject
        //- iat – issued at
        //- exp – expiration
        //But role is our own custom claim.
        //.compact()- combines:
        //1. Header
        //2. Payload
        //3. Signature
    }
    public Claims extractClaims(String token) {
        //Claims represent the information stored inside a JWT payload.
        //Jwts.parser() - Creates a JWT parser. - reads, verifies, and extracts information from a JSON Web Token (JWT).
        //.verifyWith(signingKey) - tells JJWT which key to trust when verifying the signature.
        //.build() - Builds the configured parser.
        //.parseSignedClaims(token) - JJWT:
        //1. Reads the JWT structure.
        //2. Checks the signature against our signing key.
        //3. Checks the expiration claim (exp).
        //4. Rejects invalid or expired tokens by throwing an exception.
        //5. Returns the parsed signed claims if successful.
        //.getPayload();
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    public boolean isTokenValid(String token) {
        try {
            //JWT can throw exceptions.
            //For example:
            //- Expired token.
            //- Invalid signature.
            //- Malformed token.
            extractClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    public Long extractUserId(Claims claims) {
        return Long.parseLong(claims.getSubject());
    }
    public Role extractRole(Claims claims) {
        try {
            return Role.valueOf(claims.get("role", String.class));
        }
        catch(IllegalArgumentException e){
            throw new IllegalArgumentException("Invalid role in JWT token");
        }
        //The Claims object stores JWT claims. Its get() method has an overloaded version that accepts:
        //- The claim name.
        //- The expected Java type.
        //"Get the claim named role and give me its value as a String."
        //valueOf() is a built-in Java method used to convert a String into an enum constant.
    }
}
