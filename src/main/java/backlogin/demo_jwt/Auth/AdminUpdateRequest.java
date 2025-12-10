package backlogin.demo_jwt.Auth;

import lombok.Data;
import lombok.EqualsAndHashCode;
import backlogin.demo_jwt.User.Role;


@Data
@EqualsAndHashCode(callSuper = true)
public class AdminUpdateRequest extends UpdateRequest {
    
    Role role;
}