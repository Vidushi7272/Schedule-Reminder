package com.vidushi.schedulereminder.Service;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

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
}
