package DevPilot.backend.security;

import DevPilot.backend.exceptions.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
    public appUserPrincipal require(){
        Authentication auth  =  SecurityContextHolder.getContext().getAuthentication();
        if(auth==null || !(auth.getPrincipal() instanceof appUserPrincipal)){
            throw new UnauthorizedException("Not Authenticated");
        }
        return (appUserPrincipal)auth.getPrincipal();

    }
}
