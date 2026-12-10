package com.dixie.expense_tracker.security.jwt;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.dixie.expense_tracker.security.service.CustomUserDetailsService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

//this class is responsible for intercepting incoming HTTP requests and checking for the presence of a JWT token in the Authorization header. 
// If a valid token is found, it extracts the user details and sets the authentication in the security context, allowing the user to access protected resources. 
//in simple language this class is responsible for checking if the user is logged in or not. If the user is logged in then it will allow the user to access the protected resources otherwise it will not allow the user to access the protected resources.
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            //filterChain.doFilter(...) tells -> pass the request to the next filter in the chain without doing anything
            filterChain.doFilter(request, response);
            return;
        }

        String jwtToken =
                authorizationHeader.substring(7);

        try {

            String userEmail = 
                    jwtService.extractUsername(jwtToken);

            // boolean userNotAuthenticated =
            //         SecurityContextHolder
            //                 .getContext()
            //                 .getAuthentication() == null;


            //context is a container that holds the security information of the current thread of execution. ((((((((((It is used to store and retrieve the authentication and authorization details of the currently authenticated user))))))))). 
            // 
        //     The SecurityContext is associated with the current thread and can be accessed using the SecurityContextHolder class.
            SecurityContext context = SecurityContextHolder.getContext();

            //authentication is an interface that represents the token for an authentication request or for an authenticated principal once the request has been processed by the AuthenticationManager.authenticate(Authentication) method. It contains the principal, credentials, authorities, and other details related to the authentication process.
            Authentication authentication = context.getAuthentication();


            //userNotAuthenticated is a boolean variable that checks if the user is not authenticated. It is true if the authentication object is null, meaning that there is no authenticated user in the current security context.
            boolean userNotAuthenticated = authentication == null;

            if (userEmail != null && userNotAuthenticated) {


                // user ko fetch krta.... ye kaam customUserDetailsService krta h ...likka h code uska . 
                UserDetails userDetails =
                        userDetailsService
                                .loadUserByUsername(userEmail);

                if (jwtService.isTokenValid(jwtToken,userDetails)) 
                    
                    {

                    // iski help se user ko authenticate krta h ... ye kaam spring security krta h ...
                    //"UsernamePasswordAuthenticationToken" is a class that implements the "Authentication" interface in Spring Security. It is used to represent an authentication request or an authenticated principal based on a username and password. It contains the principal (user details), credentials (password), and authorities (roles/permissions) associated with the user.
                    //authentication ek interface h jo authentication request ya authenticated principal ko represent krta h based on username and password. Ye principal (user details), credentials (password), aur authorities (roles/permissions) ko contain krta h jo user se associated h.

                    //new authentocated obj. coz dhyaan se dekho in condition we haev already cheked ki authentocation obj. pehle se bana h ya nhi ... agr nhi h to abhi bana rhe h ... aur ye authentication obj. ko context me set kr rhe h ... taki aage jaake ye authentication obj. use ho sake ...
                    UsernamePasswordAuthenticationToken
                            authenticationToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null, // credentials are not needed here since we are not authenticating the user with a password at this point or else we would have to provide the password, which we don't have. We are just validating the JWT token and setting the authentication in the context.
                                    userDetails.getAuthorities()
                            );

                    // webAuthenticationDetailsSource ek class h joki request ke details ko extract krke authentication obj. me set krta h ... ye details me kya kya hota h ... jaise ki ip address, session id, etc. ... ye details authentication obj. me set krne se aage jaake ye details use ho sake ...
                    authenticationToken.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authenticationToken);
                }
            }

        } catch (JwtException | IllegalArgumentException exception) {

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}