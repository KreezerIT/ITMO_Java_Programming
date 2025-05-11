package model.dao;

import model.entity.Pet;

public interface PetRepositoryCustom {
    Pet findByIdWithFriendsAndOwners(Long id);
}
