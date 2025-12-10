package backlogin.demo_jwt.Auth;

import lombok.Data;
import lombok.EqualsAndHashCode;
import backlogin.demo_jwt.User.Role;

@Data
@EqualsAndHashCode(callSuper = true) // Hereda los campos de RegisterRequest
public class AdminRegisterRequest extends RegisterRequest {
    
    // Campo que solo el ADMIN puede proporcionar
    Role role; 
}