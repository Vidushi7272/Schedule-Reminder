package com.vidushi.schedulereminder.Service;

import com.vidushi.schedulereminder.Module.Role;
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
    JWTService(@Value("${jwt.secret}") String secret){
    //@Value:- It allows Spring to inject a configuration value into a field or constructor.
    byte[] keyBytes= Decoders.BASE64.decode(secret);
    this.signingKey= Keys.hmacShaKeyFor(keyBytes);
    //converted the encoded key into bytes and then into SecretKey object because spring needs key object to operate
    }
    public SecretKey getSigningKey() {
        return signingKey;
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
}
