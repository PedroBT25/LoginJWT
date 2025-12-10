package backlogin.demo_jwt.Auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import backlogin.demo_jwt.Auth.AdminRegisterRequest;

import backlogin.demo_jwt.Jwt.JwtService;
import backlogin.demo_jwt.User.Role;
import backlogin.demo_jwt.User.User;
import backlogin.demo_jwt.User.UserRepository;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(),
                request.getPassword()));
        UserDetails user=userRepository.findByUsername(request.getUsername()).orElseThrow();
        String token=jwtService.getToken(user);
        return AuthResponse.builder()
                .token(token)
                .build();

    }
    
    // *********** REGISTRO NORMAL DE FORMULARIO **************

    public AuthResponse register(RegisterRequest request) {
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode( request.getPassword()))
                .firstname(request.getFirstname())
                .lastname(request.lastname)
                .country(request.getCountry())
                .role(Role.USER)
                .build();

        userRepository.save(user);

        return AuthResponse.builder()
                .token(jwtService.getToken(user))
                .build();

    }

    // ************* REGISTRO PARA ADMIN *************

    public AuthResponse adminRegister(AdminRegisterRequest request) {
    User user = User.builder()
        .username(request.getUsername())
        .password(passwordEncoder.encode(request.getPassword())) // Encriptar la contraseña
        .firstname(request.getFirstname())
        .lastname(request.getLastname())
        .country(request.getCountry())
        // CLAVE: Usa el rol proporcionado en el request (ADMIN o USER)
        .role(request.getRole()) 
        .build();

    userRepository.save(user);

    return AuthResponse.builder()
        .token(jwtService.getToken(user))
        .build();
}

    // ************* UPDATE PARA USER ****************

    public User updateUser(UpdateRequest request) { 

        // Obtenemos el username del usuario que está autenticado (desde su token)
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        // Buscamos al usuario en la base de datos
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        // Actualizamos los campos
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getFirstname() != null) {
            user.setFirstname(request.getFirstname());
        }
        if (request.getLastname() != null) {
            user.setLastname(request.getLastname());
        }
        if (request.getCountry() != null) {
            user.setCountry(request.getCountry());
        }
        
        userRepository.save(user);

        return user;
        }
        
        // ******* UPDATE SOLO PARA ADMIN *******

        public User adminUpdateUserById(Integer id, AdminUpdateRequest request) { 

        // Obtenemos el username del usuario que está autenticado (desde su token)
        // String username = SecurityContextHolder.getContext().getAuthentication().getName();

        // Buscamos al usuario en la base de datos
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        // Actualizamos los campos
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getRole() != null) {
        user.setRole(request.getRole());
        }
        if (request.getFirstname() != null) {
            user.setFirstname(request.getFirstname());
        }
        if (request.getLastname() != null) {
            user.setLastname(request.getLastname());
        }
        if (request.getCountry() != null) {
            user.setCountry(request.getCountry());
        }
        
        userRepository.save(user);

        return user;
        }

        // public void deleteUser() { 
        // // 1. Obtenemos el username del usuario que está autenticado (desde su token)
        // String username = SecurityContextHolder.getContext().getAuthentication().getName();

        // // 2. Buscamos al usuario en la base de datos (se usa orElseThrow como medida de seguridad)
        // User user = userRepository.findByUsername(username)
        //         .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        // // 3. Eliminamos al usuario de la base de datos
        // userRepository.delete(user);

    // ******** DELETE SOLO PARA ADMIN *******

        public void adminDeleteUserById(Integer id) { 
        // 1. Obtenemos el username del usuario que está autenticado (desde su token)
        // String username = SecurityContextHolder.getContext().getAuthentication().getName();
      
        // 2. Buscamos al usuario en la base de datos (se usa orElseThrow como medida de seguridad)
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario con ID " + id + " no encontrado"));

        // 3. Eliminamos al usuario de la base de datos
        userRepository.delete(user);

    }    

}
