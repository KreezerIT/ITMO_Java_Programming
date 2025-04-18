package dao.persistence;

import dao.Dao;
import entity.Pet;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;

public class PetDaoImpl implements Dao<Pet> {

    @Override
    public Pet save(Pet entity) {
        try (Session session = HibernateConfig.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(entity);
            transaction.commit();
            return entity;
        }
    }

    @Override
    public void deleteById(long id) {
        try (Session session = HibernateConfig.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            Pet pet = session.get(Pet.class, id);
            if (pet != null) {
                session.remove(pet);
            }
            transaction.commit();
        }
    }

    @Override
    public void deleteByEntity(Pet entity) {
        try (Session session = HibernateConfig.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            session.remove(entity);
            transaction.commit();
        }
    }

    @Override
    public void deleteAll() {
        try (Session session = HibernateConfig.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            session.createNativeMutationQuery("TRUNCATE TABLE pet CASCADE").executeUpdate();
            transaction.commit();
        }
    }

    @Override
    public Pet update(Pet entity) {
        try (Session session = HibernateConfig.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            session.merge(entity);
            transaction.commit();
            return entity;
        }
    }

    @Override
    public Pet getById(long id) {
        try (Session session = HibernateConfig.getSessionFactory().openSession()) {
            return session.get(Pet.class, id);
        }
    }

    @Override
    public List<Pet> getAll() {
        try (Session session = HibernateConfig.getSessionFactory().openSession()) {
            return session.createQuery("SELECT p FROM Pet p JOIN FETCH p.owner", Pet.class).list();
        }
    }

    @Override
    public List<Pet> getByName(String name) {
        try (Session session = HibernateConfig.getSessionFactory().openSession()) {
            return session.createQuery("FROM Pet WHERE name = :name", Pet.class)
                    .setParameter("name", name)
                    .list();
        }
    }
}
