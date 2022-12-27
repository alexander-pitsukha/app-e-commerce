package com.flatlogic.app.ecomerce.oauth2;

import com.flatlogic.app.ecomerce.jwt.JwtTokenProvider;
import com.flatlogic.app.ecomerce.repository.UserRepository;
import com.flatlogic.app.ecomerce.util.Constants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@Component
public class GoogleOAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final String frontendHost;

    public GoogleOAuth2AuthenticationSuccessHandler(UserRepository userRepository, JwtTokenProvider jwtTokenProvider,
                                                    @Value("${frontend.host}") String frontendHost) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.frontendHost = frontendHost;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        DefaultOidcUser oidcUser = (DefaultOidcUser) authentication.getPrincipal();
        Map<String, Object> attributes = oidcUser.getAttributes();
        String email = (String) attributes.get(Constants.EMAIL);
        var user = userRepository.findByEmail(email).orElseThrow();
        String token = jwtTokenProvider.generateToken(user.getEmail());
        var redirectionUrl = UriComponentsBuilder.fromUriString(frontendHost).pathSegment("#/login")
                .queryParam(Constants.TOKEN, token).build().toUriString();
        getRedirectStrategy().sendRedirect(request, response, redirectionUrl);
    }

}
