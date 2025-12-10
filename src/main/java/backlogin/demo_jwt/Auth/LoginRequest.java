package backlogin.demo_jwt.Auth;

// va a pedir credenciales

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
// hola
@Data  // permite crear getter y setter super limpio
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {
    String username;
    String password;

}
