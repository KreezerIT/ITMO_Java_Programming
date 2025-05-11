package model.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.entity.Pet;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Repository
public class PetRepositoryImpl implements PetRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Pet findByIdWithFriendsAndOwners(Long id) {
        List<Pet> directFriends = em.createQuery("""
                SELECT DISTINCT f FROM Pet p
                JOIN p.friends f
                LEFT JOIN FETCH f.owner
                LEFT JOIN FETCH f.friends
                WHERE p.id = :petId
                """, Pet.class)
                .setParameter("petId", id)
                .getResultList();

        List<Pet> reverseFriends = em.createQuery("""
                SELECT DISTINCT p FROM Pet p
                JOIN p.friends f
                LEFT JOIN FETCH p.owner
                LEFT JOIN FETCH p.friends
                WHERE f.id = :petId
                """, Pet.class)
                .setParameter("petId", id)
                .getResultList();

        Set<Pet> allFriends = new HashSet<>(directFriends);
        allFriends.addAll(reverseFriends);

        Pet pet = em.createQuery("""
                SELECT p FROM Pet p
                LEFT JOIN FETCH p.owner
                WHERE p.id = :petId
                """, Pet.class)
                .setParameter("petId", id)
                .getSingleResult();

        pet.setFriends(allFriends);

        return pet;
    }
}
