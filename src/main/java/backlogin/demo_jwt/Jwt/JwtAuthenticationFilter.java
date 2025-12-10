package backlogin.demo_jwt.Jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    // ONCE CLASE ABSTACTA - filtro personalizado para que se ejecute solo
    // una vez por cada solicitud http
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException { // realiza todos los filtros relacionados al token dofilterinternal

        //OBTENER TOKEN CON PARAMETRO EN REQUEST
        final String token = getTokenFromRequest(request);
        final String username;

        // OBTENEMOS EL TOKEN CON EL REGISTRO Y LA AUTENTICACION
        if (token == null)
        {
            filterChain.doFilter(request, response);
            return;
        }
        username=jwtService.getUsernameFromToken(token);

        if (username!=null && SecurityContextHolder.getContext().getAuthentication()==null)
        {
            UserDetails userDetails=userDetailsService.loadUserByUsername(username);

            if (jwtService.isTokenValid(token, userDetails))
            {
                UsernamePasswordAuthenticationToken authToken= new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities());

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

        }

        filterChain.doFilter(request, response);
    }
    // EN EL ENCABEZADO DEL REQUEST OBTENDREMOS EL TOKEN

    private String getTokenFromRequest(HttpServletRequest request){
        final String authHeader=request.getHeader(HttpHeaders.AUTHORIZATION); //DEL ENCAB HALLAREMOS EL ITEM DE AUTENTI
        // ESTE ENCABEZADO EMPIEZA CON BEARER ASI QUE TENEMOS QUE RECORRER ESTE STRING Y EXTRAER DESPUES DE BEARER
        // ASI QUE REALIZAMOS UN CONTROL DE RECORRIDO
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer "))
        {
            return authHeader.substring(7);
        }
        return null;
    }
}
