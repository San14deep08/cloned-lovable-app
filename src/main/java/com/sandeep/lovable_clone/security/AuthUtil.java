package com.sandeep.lovable_clone.security;

import com.sandeep.lovable_clone.entity.User;
import com.sandeep.lovable_clone.entity.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AuthUtil {
    @Value("${jwt.secret-key}")
    String jwtSecretKey;

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }

   // public String generate

//    public AuthUtil(){
//        this.jwtSecretKey=generateSecretKey();
//    }
//
    //    private Key getKey() {
//        byte[]keyBytes= Decoders.BASE64.decode(jwtSecretKey);
//        return Keys.hmacShaKeyFor(keyBytes);
//    }
//    private String generateSecretKey(){
//        try {
//            KeyGenerator keyGen=KeyGenerator.getInstance("HmacSHA256");
//            SecretKey secretKey=keyGen.generateKey();
//            System.out.println("Secret Key : "+secretKey.toString());
//            return Base64.getEncoder().encodeToString((secretKey.getEncoded()));
//
//        } catch (NoSuchAlgorithmException e) {
//            throw new RuntimeException("Error generating secret key "+e);
//
//        }
//    }

    public String generateJwtToken(User user){
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("userId",user.getId().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+1000*60*10))
                .signWith(getSecretKey())
                .compact();
    }


    public UserPrincipal verifyJwtToken(String jwtToken){
        Claims claims = Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(jwtToken)
                .getPayload();

        Long userId = Long.valueOf(claims.get("userId").toString());
        String username = claims.getSubject();
        return new UserPrincipal(User.builder().id(userId).username(username).build(),new ArrayList<>());

    }


    public Long getCurrentUserId(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null && !(authentication.getPrincipal() instanceof UserPrincipal userPrincipal))
            throw new AuthenticationCredentialsNotFoundException("Invalid username or password");

        UserPrincipal userPrincipal= (UserPrincipal) authentication.getPrincipal();
        System.out.println("userId Security: "+ userPrincipal.getUser().getId());
        return userPrincipal.getUser().getId();
    }


}
