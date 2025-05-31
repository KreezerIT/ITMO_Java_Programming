package kreezerit.service;


import kreezerit.clientsrpc.OwnerServiceRpcClient;
import kreezerit.clientsrpc.PetServiceRpcClient;
import kreezerit.entity.User;
import kreezerit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


@RequiredArgsConstructor
@Service("securityService")
public class SecurityService {

    private final UserRepository userRepository;
    private final PetServiceRpcClient petRpcClient;
    private final OwnerServiceRpcClient ownerRpcClient;

    public boolean isOwnerOfPet(Long petId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;

        String username = auth.getName();
        Long ownerId = ownerRpcClient.getOwnerIdByUsername(username);
        if (ownerId == null) return false;

        String petOwnerIdStr = petRpcClient.getOwnerIdByPetId(petId);
        if (petOwnerIdStr == null) return false;

        return ownerId.equals(Long.valueOf(petOwnerIdStr));
    }

    public boolean isOwner(Long ownerId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;

        String username = auth.getName();
        Long actualOwnerId = ownerRpcClient.getOwnerIdByUsername(username);

        return actualOwnerId != null && actualOwnerId.equals(ownerId);
    }
}
