package com.nexuscore.auth.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CustomJwtAuthenticationConverter {

    public static JwtAuthenticationConverter create() {
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();

        // Converter que obtiene authorities desde claim "authorities" o "roles"
        Converter<Jwt, Collection<GrantedAuthority>> authoritiesConverter = jwt -> {
            // 1) Usa JwtGrantedAuthoritiesConverter para compatibilidad con scp/scope
            JwtGrantedAuthoritiesConverter delegate = new JwtGrantedAuthoritiesConverter();
            delegate.setAuthorityPrefix(""); // evita prefijos automáticos si quieres control total
            Collection<GrantedAuthority> granted = delegate.convert(jwt);

            // 2) Extrae claim "authorities" (lista de strings)
            Object authClaim = jwt.getClaim("authorities");
            Collection<String> auths = toStringCollection(authClaim);

            // 3) Extrae claim "roles" (lista de strings)
            Object rolesClaim = jwt.getClaim("roles");
            Collection<String> roles = toStringCollection(rolesClaim);

            // 4) Construye GrantedAuthority para cada valor (sin prefijo por defecto)
            Stream<GrantedAuthority> aStream = auths.stream().map(SimpleGrantedAuthority::new);
            Stream<GrantedAuthority> rStream = roles.stream().map(SimpleGrantedAuthority::new);

            // Combina y añade el resultado delegado
            Set<GrantedAuthority> result = Stream.concat(Stream.concat(granted.stream(), aStream), rStream)
                    .collect(Collectors.toCollection(LinkedHashSet::new));

            return result;
        };

        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return jwtAuthenticationConverter;
    }

    @SuppressWarnings("unchecked")
    private static Collection<String> toStringCollection(Object claim) {
        if (claim == null) return Collections.emptyList();
        if (claim instanceof Collection<?> c) {
            return c.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }
        return Collections.singletonList(claim.toString());
    }
}
