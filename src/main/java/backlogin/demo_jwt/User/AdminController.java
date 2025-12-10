package backlogin.demo_jwt.User;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.security.core.context.SecurityContextHolder;

import backlogin.demo_jwt.User.User;
import backlogin.demo_jwt.Auth.*;

@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class AdminController {

    private final AuthService authService; // Inyecta el AuthService
    private final UserRepository userRepository;// Cambiamos la inyección para usar directamente el repositorio



    /**
     * ENDPOINT NUEVO: Devuelve una lista de todos los usuarios.
     * Método: GET
     * URL: http://localhost:8080/api/v1/admin/all
     * NOTA: Este endpoint está protegido por el JWT (necesita autenticación).
     */



    @GetMapping("admin/all") 
    public ResponseEntity<List<User>> getAllUsers() {
        // Usa el método findAll() heredado de JpaRepository
        List<User> users = userRepository.findAll();
        
        if (users.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(users);
    }




    @PostMapping(value = "admin/register")
    public ResponseEntity<AuthResponse> create(@RequestBody AdminRegisterRequest request)
    {
        return ResponseEntity.ok(authService.adminRegister(request));
    }

    


    @PutMapping(value = "admin/update/{id}")
    public ResponseEntity<User> updateProfileByid(@PathVariable Integer id, @RequestBody AdminUpdateRequest request) {
        // Llama al método del servicio que creaste
        return ResponseEntity.ok(authService.adminUpdateUserById(id,request));
    }

    // Endpoint: DELETE /api/v1/user/delete
    // Este endpoint eliminará al usuario asociado al token JWT.
    // @DeleteMapping(value = "delete")
    // public ResponseEntity<String> deleteUser() {
    //     authService.deleteUser();
    //     return ResponseEntity.ok("Usuario eliminado exitosamente");
    // }
    @DeleteMapping(value = "admin/delete/{id}")
    public ResponseEntity<String> deleteUserById(@PathVariable Integer id) {
        authService.adminDeleteUserById(id);
        return ResponseEntity.ok("Usuario eliminado exitosamente");
    }    

    
}