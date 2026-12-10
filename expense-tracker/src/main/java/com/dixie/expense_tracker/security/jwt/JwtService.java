package com.dixie.expense_tracker.security.jwt;

import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

//this class is responsible for generating and validating JWT tokens.

//  It uses the jjwt library to create and parse JWTs. The class has methods to generate a token, extract the username and expiration date from a token, and validate a token against a user's details.  

// It also handles the signing of the token using a secret key.
//what is signing of a token ? . in simple langugae it is like a digital signature that ensures the token has not been tampered with. When a token is signed, it means that the server has used a secret key to create a unique signature for that token. When the server receives the token later, it can verify the signature using the same secret key. If the signature matches, it confirms that the token is valid and has not been altered. If someone tries to change the token, the signature will not match, and the server will know that the token is invalid.

@Service
public class JwtService {

    private final String jwtSecret ; 
    private final long jwtExpiration ; 

    public JwtService(@Value("${app.jwt.secret}") String jwtSecret,@Value("${app.jwt.expiration}") long jwtExpiration) {
        this.jwtSecret = jwtSecret;
        this.jwtExpiration = jwtExpiration;
    }

    public String generateToken(UserDetails userDetails) {

        Date issuedAt = new Date() ; 
        Date expirationTime = new Date(issuedAt.getTime() + jwtExpiration) ; 

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(issuedAt)
                .expiration(expirationTime)
                .signWith(getSigningKey())
                .compact() ;        //compact converts the JWT to a string representation
    }

    public String extractUsername(String token) {

        return extractClaim(
                token,
                Claims::getSubject
        );
    }

    public Date extractExpiration(String token) {

        return extractClaim(
                token,
                Claims::getExpiration
        );
    }

    public boolean isTokenValid(
        String token,
        UserDetails userDetails
    ) {

        String username = extractUsername(token);

        return username.equalsIgnoreCase(
                userDetails.getUsername()
        ) && !isTokenExpired(token);
    }

    public long getJwtExpiration() {
        return jwtExpiration;
    }

    private boolean isTokenExpired(String token) {

        return extractExpiration(token)
                .before(new Date());
    }

    private <T> T extractClaim(
        String token,
        Function<Claims, T> claimsResolver
    ) {

        Claims claims = extractAllClaims(token);

        return claimsResolver.apply(claims);
    }
    
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {

        byte[] keyBytes =
                Decoders.BASE64.decode(jwtSecret);

        return Keys.hmacShaKeyFor(keyBytes);
    }
}



