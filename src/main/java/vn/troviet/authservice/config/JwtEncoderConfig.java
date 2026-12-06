package vn.troviet.authservice.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration(proxyBeanMethods = false)
@Profile("!provision")
public class JwtEncoderConfig {

    @Bean
    JwtEncoder jwtEncoder(
            @Value("${troviet.jwt.public-key:file:./secrets/jwt-public.pem}") Resource publicKey,
            @Value("${troviet.jwt.private-key:file:./secrets/jwt-private.pem}") Resource privateKey
    ) throws IOException {
        try (var publicInput = publicKey.getInputStream(); var privateInput = privateKey.getInputStream()) {
            var verificationKey = RsaKeyConverters.x509().convert(publicInput);
            var signingKey = RsaKeyConverters.pkcs8().convert(privateInput);
            if (signingKey.getModulus().bitLength() < 2048 || !signingKey.getModulus().equals(verificationKey.getModulus())) {
                throw new IllegalArgumentException("JWT signing requires a matching RSA key pair of at least 2048 bits.");
            }
            return NimbusJwtEncoder.withKeyPair(verificationKey, signingKey).build();
        }
    }
}
