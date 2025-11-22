package doar.app.shared.security;

import doar.app.user.domain.User;
import doar.app.user.domain.UserRole;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.*;

@Getter
public class UserDetailsImp implements UserDetails {

    private final UUID id;
    private final String email;
    private final String password;
    private final UserRole role;
    private final boolean confirmedAccount;
    private final UUID deviceId;
    private final Collection<? extends GrantedAuthority> authorities;

    private final User user;

    public UserDetailsImp(User user) {
        this.user = user;
        this.id = user.getId();
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.role = user.getRole();
        this.confirmedAccount = user.isConfirmedAccount();
        this.authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name().toUpperCase())
        );
        this.deviceId = null;
    }

    public UserDetailsImp(UUID id, String email, UserRole role, UUID deviceId, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.deviceId = deviceId;
        this.authorities = authorities;
        this.password = null;
        this.confirmedAccount = true;
        this.user = null;
    }

    public UserRole getRole(){
        return user.getRole();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.email;
    }
}