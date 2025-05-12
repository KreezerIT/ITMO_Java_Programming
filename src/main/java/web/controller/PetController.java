package web.controller;

import model.dto.PetDto;
import model.entity.Pet;
import model.entity.Owner;
import model.util.Mappers.PetMapper;
import model.util.PetColor;
import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import service.OwnerServiceImpl;
import service.PetServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/pets")
@Validated
public class PetController {

    private final PetServiceImpl petService;
    private final OwnerServiceImpl ownerService;

    @Autowired
    public PetController(PetServiceImpl petService, OwnerServiceImpl ownerService) {
        this.petService = petService;
        this.ownerService = ownerService;
    }

    @PostMapping
    public ResponseEntity<PetDto> createPet(@RequestBody PetDto petDto) {
        Pet newPet = new Pet();
        newPet.setName(petDto.getName());
        newPet.setBirthDate(petDto.getBirthDate());
        ResponseEntity<PetDto> savedPet = getPetDtoResponseEntity(petDto, newPet);
        if (savedPet != null) return savedPet;
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetDto> updatePet(@PathVariable Long id, @RequestBody PetDto petDto) {
        Pet petToUpdate = petService.findById(id);
        if (petToUpdate != null) {
            petToUpdate.setName(petDto.getName());

            String birthDateStr = String.valueOf(petDto.getBirthDate());
            if (birthDateStr != null && !birthDateStr.trim().isEmpty()) {
                petToUpdate.setBirthDate(LocalDate.parse(birthDateStr));
            }

            ResponseEntity<PetDto> updatedPet = getPetDtoResponseEntity(petDto, petToUpdate);
            if (updatedPet != null) return updatedPet;
        }
        return ResponseEntity.notFound().build();
    }

    private ResponseEntity<PetDto> getPetDtoResponseEntity(@RequestBody PetDto petDto, Pet petToUpdate) {
        petToUpdate.setBreed(petDto.getBreed());
        petToUpdate.setColor(petDto.getColor());

        Optional<Owner> owner = ownerService.findById(petDto.getOwner().getId());
        if (owner.isPresent()) {
            petToUpdate.setOwner(owner.get());
            Pet updatedPet = petService.save(petToUpdate);
            return ResponseEntity.ok(PetMapper.toDto(updatedPet));
        }
        return null;
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable Long id) {
        petService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetDto> getPetById(@PathVariable Long id) {
        Pet pet = petService.findById(id);
        if (pet != null) {
            return ResponseEntity.ok(PetMapper.toDto(pet));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping
    public List<PetDto> getAllPets() {
        List<Pet> pets = petService.findAll();
        return PetMapper.toDtoList(pets);
    }

    @GetMapping("/search/{name}")
    public List<PetDto> getPetsByName(@PathVariable String name) {
        List<Pet> pets = petService.getByName(name);
        return PetMapper.toDtoList(pets);
    }

    @GetMapping("/search")
    public Page<PetDto> searchPets(
            @RequestParam(required = false) PetColor color,
            @RequestParam(required = false) String breed,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        if (breed != null && breed.isEmpty()) {
            breed = null;
        }

        return petService.searchPets(color, breed, page, size);
    }


    @GetMapping("/{id}/friends")
    public List<PetDto> getFriendsOf(@PathVariable Long id) {
        Pet pet = petService.findById(id);
        if (pet != null) {
            Set<Pet> friends = petService.getFriendsOf(pet);
            return PetMapper.toDtoList(friends);
        }
        return List.of();
    }

    @PostMapping("/{id}/friends/{friendId}")
    public ResponseEntity<Void> createPetFriendship(@PathVariable Long id, @PathVariable Long friendId) {
        Pet pet1 = petService.findById(id);
        Pet pet2 = petService.findById(friendId);
        if (pet1 != null && pet2 != null) {
            petService.createPetFriendship(pet1, pet2);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/friends")
    public Map<Long, List<PetDto>> getAllPetsFriends() {
        Map<Long, Set<Pet>> petsFriends = petService.getAllPetsFriends();
        return PetMapper.toDtoMap(petsFriends);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAllPets() {
        petService.deleteAll();
        return ResponseEntity.noContent().build();
    }
}
