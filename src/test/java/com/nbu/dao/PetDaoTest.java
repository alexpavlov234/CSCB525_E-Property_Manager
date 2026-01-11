package com.nbu.dao;

import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.dto.request.PetDto;
import com.nbu.entity.Apartment;
import com.nbu.entity.Building;
import com.nbu.entity.Pet;
import com.nbu.entity.Resident;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class PetDaoTest {

    private static final SessionFactory sessionFactory = SessionFactoryUtil.getSessionFactory();

    @BeforeEach
    void setUp() {
        sessionFactory.getSchemaManager().truncateMappedObjects();
    }

    @AfterEach
    void tearDown() {
        sessionFactory.getSchemaManager().truncateMappedObjects();
    }

    // Validation Tests
    @Test
    public void whenInvalidNameIsBlank_thenValidationFails() {
        PetDto petDto = PetDto.builder()
                .name("")
                .apartmentId(1)
                .build();

        List<String> messages = validate(petDto);

        assertTrue(messages.contains("Pet name must not be blank!"));
    }

    @Test
    public void whenValidPet_thenNoValidationErrors() {
        PetDto petDto = PetDto.builder()
                .name("Charlie")
                .apartmentId(1)
                .build();

        List<String> messages = validate(petDto);

        assertEquals(0, messages.size());
    }


    // CRUD Tests

    // Create
    @Test
    public void whenValidPetDto_thenPersistsAndSetsId() {
        long apartmentId = createAndSaveApartmentStructure();

        PetDto petDto = PetDto.builder()
                .name("Max")
                .apartmentId(apartmentId)
                .build();

        PetDao.createPet(petDto);
        assertTrue(petDto.getId() > 0, "DAO should set the generated ID on the DTO");

        try (Session session = sessionFactory.openSession()) {
            var savedEntity = session.find(Pet.class, petDto.getId());

            assertNotNull(savedEntity);
            assertEquals("Max", savedEntity.getName());
            assertEquals(apartmentId, savedEntity.getApartment().getId());
        }
    }

    // Read
    @Test
    public void whenGetPetById_thenReturnsCorrectPetDto() {
        long apartmentId = createAndSaveApartmentStructure();

        PetDto petDto = PetDto.builder()
                .name("Bella")
                .apartmentId(apartmentId)
                .build();

        PetDao.createPet(petDto);
        long petId = petDto.getId();

        PetDto retrievedDto = PetDao.getPet(petId);

        assertNotNull(retrievedDto);
        assertEquals(petId, retrievedDto.getId());
        assertEquals("Bella", retrievedDto.getName());
        assertEquals(apartmentId, retrievedDto.getApartmentId());
    }

    @Test
    public void whenGetPets_thenReturnsListOfPets() {
        long apartmentId = createAndSaveApartmentStructure();

        PetDto p1 = PetDto.builder()
                .name("Luna")
                .apartmentId(apartmentId)
                .build();
        PetDao.createPet(p1);

        PetDto p2 = PetDto.builder()
                .name("Rocky")
                .apartmentId(apartmentId)
                .build();
        PetDao.createPet(p2);

        List<PetDto> result = PetDao.getPets();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // Update
    @Test
    public void whenUpdatePet_thenChangesArePersisted() {
        long apartmentId = createAndSaveApartmentStructure();

        PetDto petDto = PetDto.builder()
                .name("Old Name")
                .apartmentId(apartmentId)
                .build();

        PetDao.createPet(petDto);
        long petId = petDto.getId();

        PetDto updatedDto = PetDto.builder()
                .id(petId)
                .name("New Name")
                .apartmentId(apartmentId)
                .build();

        PetDao.updatePet(petId, updatedDto);

        PetDto retrievedDto = PetDao.getPet(petId);

        assertNotNull(retrievedDto);
        assertEquals(petId, retrievedDto.getId());
        assertEquals("New Name", retrievedDto.getName());
        assertEquals(apartmentId, retrievedDto.getApartmentId());
    }

    // Delete
    @Test
    public void whenDeletePet_thenItIsRemoved() {
        long apartmentId = createAndSaveApartmentStructure();

        PetDto petDto = PetDto.builder()
                .name("To Be Deleted")
                .apartmentId(apartmentId)
                .build();

        PetDao.createPet(petDto);
        long petId = petDto.getId();

        PetDao.deletePet(petId);

        try (Session session = sessionFactory.openSession()) {
            Pet deletedEntity = session.find(Pet.class, petId);
            assertNull(deletedEntity, "Pet should be null after deletion");
        }
    }

    private List<String> validate(PetDto petDto) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(petDto)
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.toList());
        }
    }

    private long createAndSaveApartmentStructure() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            // 1. Create Building
            Building b = new Building();
            b.setAddress("Pet Friendly St. 1");
            b.setNumberOfFloors(5);
            b.setNumberOfApartments(10);
            b.setBuiltUpArea(500.0);
            b.setCommonAreas(50.0);
            session.persist(b);

            // 2. Create Owner (Resident)
            Resident r = new Resident();
            r.setFirstName("Pet");
            r.setMiddleName("Owner");
            r.setLastName("Test");
            r.setUcn("6105148607");
            r.setBirthDate(LocalDate.of(1961, 5, 14));
            session.persist(r);

            // 3. Create Apartment
            Apartment a = new Apartment();
            a.setNumber(10);
            a.setFloor(2);
            a.setArea(75.0);
            a.setBuilding(b);
            a.setOwner(r);
            session.persist(a);

            session.getTransaction().commit();
            return a.getId();
        }
    }
}