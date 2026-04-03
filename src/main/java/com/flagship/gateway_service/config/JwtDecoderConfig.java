package com.flagship.gateway_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class JwtDecoderConfig {

    @Bean
    public ReactiveJwtDecoder reactiveJwtDecoder() throws Exception {

        // Load PEM file from classpath or absolute path
        ClassPathResource resource = new ClassPathResource("keys/public.key");
        String key = Files.readString(resource.getFile().toPath());

        // Remove PEM header/footer and newlines
        key = key.replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(key);

        RSAPublicKey publicKey = (RSAPublicKey) KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(decoded));
       // In real banking systems. Use JWKS endpoint instead of file-based public key
      //  NimbusReactiveJwtDecoder.withJwkSetUri("https://auth.bank.com/.well-known/jwks.json").build(); // If you want to support JWKS / key rotation later, we can switch from static PEM to
        return NimbusReactiveJwtDecoder
                .withPublicKey(publicKey)
                .signatureAlgorithm(
                        org.springframework.security.oauth2.jose.jws.SignatureAlgorithm.RS512
                )
                .build();

    }

}