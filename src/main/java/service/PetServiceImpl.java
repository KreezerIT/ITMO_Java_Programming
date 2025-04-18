package service;

import dao.Dao;
import entity.Pet;
import java.util.List;

public class PetServiceImpl implements EntityService<Pet> {

    private final Dao<Pet> petDao;

    public PetServiceImpl(Dao<Pet> petDao) {
        this.petDao = petDao;
    }

    public Pet save(Pet pet) {
        return petDao.save(pet);
    }

    public void deleteById(long id) {
        petDao.deleteById(id);
    }

    public void deleteByEntity(Pet pet) {
        petDao.deleteByEntity(pet);
    }

    public void deleteAll() {
        petDao.deleteAll();
    }

    public Pet update(Pet pet) {
        return petDao.update(pet);
    }

    public Pet getById(long id) {
        return petDao.getById(id);
    }

    public List<Pet> getAll() {
        return petDao.getAll();
    }

    public List<Pet> getByName(String name) {
        return petDao.getByName(name);
    }
}
