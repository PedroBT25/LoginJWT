package backlogin.demo_jwt.User;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import backlogin.demo_jwt.Auth.UpdateRequest;
import backlogin.demo_jwt.User.User;
import org.springframework.web.bind.annotation.PathVariable;


import backlogin.demo_jwt.Auth.*;

@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService; // Inyecta el AuthService
    private final UserRepository userRepository;// Cambiamos la inyección para usar directamente el repositorio

    /**
     * ENDPOINT NUEVO: Devuelve la información del usuario autenticado (por token).
     * Método: GET
     * URL: http://localhost:8080/api/v1/user/me
     * NOTA: Requiere JWT válido.
     */
    @GetMapping("user/me") // Nueva ruta para el perfil del usuario autenticado
    public ResponseEntity<User> getAuthenticatedUser() {
        
        // 1. Obtener el objeto principal del contexto de seguridad (el usuario autenticado).
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        // 2. Comprobar que el objeto sea de tipo User (tu entidad que implementa UserDetails).
        if (principal instanceof User) {
            
            // 3. Castear directamente el objeto principal a tu entidad User.
            User user = (User) principal;
            
            // 4. Devolvemos el usuario con un 200 OK.
            return ResponseEntity.ok(user);
        }

        // Si por alguna razón no se puede obtener el usuario.
        return ResponseEntity.notFound().build();
    }


    @PutMapping(value = "user/update/profile/me")
    public ResponseEntity<User> updateProfile(@RequestBody UpdateRequest request) {
        // Llama al método del servicio que creaste
        return ResponseEntity.ok(authService.updateUser(request));
    }
    
}