package io.credora.credoramcpserver.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;

import java.io.IOException;

@Configuration
public class JwtConfig {

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.public-key-location}")
            Resource publicKeyResource,

            @Value("${credora.security.issuer}")
            String issuer,

            @Value("${spring.security.oauth2.resourceserver.jwt.audiences[0]}")
            String audience
    ) throws IOException {

        try (var inputStream = publicKeyResource.getInputStream()) {

            var publicKey = RsaKeyConverters.x509()
                    .convert(inputStream);

            var decoder = NimbusJwtDecoder
                    .withPublicKey(publicKey)
                    .signatureAlgorithm(SignatureAlgorithm.RS256)
                    .build();

            var issuerValidator =
                    JwtValidators.createDefaultWithIssuer(issuer);

            var audienceValidator =
                    new JwtAudienceValidator(audience);

            decoder.setJwtValidator(
                    new DelegatingOAuth2TokenValidator<>(
                            issuerValidator,
                            audienceValidator
                    )
            );

            return decoder;
        }
    }
}
