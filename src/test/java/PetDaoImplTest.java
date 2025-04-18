import dao.persistence.OwnerDaoImpl;
import dao.persistence.PetDaoImpl;
import entity.Owner;
import entity.Pet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import util.HibernateConfig;

import java.time.LocalDate;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PetDaoImplTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    private PetDaoImpl petDao;
    private OwnerDaoImpl ownerDao;

    @BeforeAll
    void setup() {
        postgres.start();
        Properties props = new Properties();
        props.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        props.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        props.setProperty("hibernate.connection.username", postgres.getUsername());
        props.setProperty("hibernate.connection.password", postgres.getPassword());
        props.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        props.setProperty("hibernate.hbm2ddl.auto", "update");
        props.setProperty("hibernate.show_sql", "false");

        HibernateConfig.rebuildSessionFactoryWith(props);
        ownerDao = new OwnerDaoImpl();
        petDao = new PetDaoImpl();
    }

    @BeforeEach
    void cleanUp() {
        petDao.deleteAll();
        ownerDao.deleteAll();
    }

    private Owner createOwner() {
        return ownerDao.save(Owner.builder()
                .name("Owner One")
                .birthDate(LocalDate.of(2000, 1, 1))
                .pets(List.of())
                .build());
    }

    @Test
    void testSaveAndGetById() {
        Owner owner = createOwner();

        Pet saved = petDao.save(Pet.builder().name("Klop")
                .breed("kosoy")
                .birthDate(LocalDate.now())
                .owner(owner)
                .build());

        Pet fetched = petDao.getById(saved.getId());
        assertNotNull(fetched);
        assertEquals("Klop", fetched.getName());
    }

    @Test
    void testUpdate() {
        Owner owner = createOwner();
        Pet pet = petDao.save(Pet.builder()
                .name("Tarelka")
                .breed("Imba")
                .birthDate(LocalDate.now())
                .owner(owner)
                .build());

        pet.setName("Tarelka new");
        Pet updated = petDao.update(pet);

        assertEquals("Tarelka new", updated.getName());
    }

    @Test
    void testDeleteById() {
        Owner owner = createOwner();
        Pet pet = petDao.save(Pet.builder()
                .name("NamedToDelete")
                .breed("ktoto")
                .birthDate(LocalDate.now())
                .owner(owner)
                .build());

        petDao.deleteById(pet.getId());
        assertNull(petDao.getById(pet.getId()));
    }

    @Test
    void testGetAll() {
        Owner owner = createOwner();

        petDao.save(Pet.builder()
                .name("Pet1")
                .breed("norm").birthDate(LocalDate.now())
                .owner(owner)
                .build());
        petDao.save(Pet.builder().name("Pet2")
                .breed("normis")
                .birthDate(LocalDate.now())
                .owner(owner)
                .build());

        List<Pet> all = petDao.getAll();
        assertEquals(2, all.size());
    }

    @Test
    void testGetByName() {
        Owner owner = createOwner();

        petDao.save(Pet.builder()
                .name("Kyper")
                .breed("Dog")
                .birthDate(LocalDate.now())
                .owner(owner)
                .build());
        petDao.save(Pet.builder()
                .name("Pit")
                .breed("Cat")
                .birthDate(LocalDate.now())
                .owner(owner)
                .build());

        List<Pet> result = petDao.getByName("Kyper");
        assertEquals(1, result.size());
        assertEquals("Kyper", result.getFirst().getName());
    }
}
