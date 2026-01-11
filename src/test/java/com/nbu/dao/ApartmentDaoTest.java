package com.nbu.dao;


import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.dto.request.ApartmentDto;
import com.nbu.entity.Apartment;
import com.nbu.entity.Building;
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

import java.sql.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApartmentDaoTest {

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
    public void whenInvalidNumberIsZero_thenValidationFails() {
        ApartmentDto apartmentDto = ApartmentDto.builder().number(0).floor(1).area(10).build();

        List<String> messages = validate(apartmentDto);

        assertEquals(1, messages.size());
        assertEquals("Apartment number must be positive!", messages.getFirst());
    }

    @Test
    public void whenInvalidFloorIsZero_thenValidationFails() {
        ApartmentDto apartmentDto = ApartmentDto.builder().number(1).floor(-1).area(10).build();

        List<String> messages = validate(apartmentDto);

        assertEquals(1, messages.size());
        assertEquals("Floor must be zero or positive!", messages.getFirst());
    }

    @Test
    public void whenInvalidAreaIsNegative_thenValidationFails() {
        ApartmentDto apartmentDto = ApartmentDto.builder().number(1).floor(1).area(-10).build();

        List<String> messages = validate(apartmentDto);

        assertEquals(1, messages.size());
        assertEquals("Area must be positive!", messages.getFirst());
    }

    @Test
    public void whenValidApartment_thenNoValidationErrors() {
        ApartmentDto apartmentDto = ApartmentDto.builder()
                .number(10)
                .floor(2)
                .area(75.5)
                .build();

        List<String> messages = validate(apartmentDto);

        assertEquals(0, messages.size());
    }


    // CRUD Tests

    // Create
    @Test
    public void whenValidApartmentDto_thenPersistsAndSetsId() {
        long validBuildingId = createAndSaveBuilding();
        long validOwnerId = createAndSaveResident();

        ApartmentDto apartmentDto = ApartmentDto.builder()
                .number(22)
                .floor(5)
                .area(95.5)
                .buildingId(validBuildingId)
                .ownerId(validOwnerId)
                .build();

        ApartmentDao.createApartment(apartmentDto);
        assertTrue(apartmentDto.getId() > 0, "DAO should set the generated ID on the DTO");
        try (Session session = sessionFactory.openSession()) {
            var savedEntity = session.find(Apartment.class, apartmentDto.getId());

            assertNotNull(savedEntity);
            assertEquals(22, savedEntity.getNumber());
            assertEquals(95.5, savedEntity.getArea());
            assertNotNull(savedEntity.getBuilding());
            assertEquals(validBuildingId, savedEntity.getBuilding().getId());

            assertNotNull(savedEntity.getOwner());
            assertEquals(validOwnerId, savedEntity.getOwner().getId());
        }
    }

    @Test
    public void whenBuildingDoesNotExist_thenSaveFails() {
        long validOwnerId = createAndSaveResident();
        long nonExistentBuildingId = 9999L;

        ApartmentDto apartmentDto = ApartmentDto.builder()
                .number(22)
                .floor(5)
                .area(95.5)
                .buildingId(nonExistentBuildingId)
                .ownerId(validOwnerId)
                .build();
        assertThrows(Exception.class, () -> {
            ApartmentDao.createApartment(apartmentDto);
        });
    }

    @Test
    public void whenOwnerDoesNotExist_thenSaveFails() {
        long validBuildingId = createAndSaveBuilding();
        long nonExistentOwnerId = 9999L;

        ApartmentDto apartmentDto = ApartmentDto.builder()
                .number(22)
                .floor(5)
                .area(95.5)
                .buildingId(validBuildingId)
                .ownerId(nonExistentOwnerId)
                .build();
        assertThrows(Exception.class, () -> {
            ApartmentDao.createApartment(apartmentDto);
        });
    }

    // Read
    @Test
    public void whenGetApartmentById_thenReturnsCorrectApartmentDto() {
        long buildingId = createAndSaveBuilding();
        long ownerId = createAndSaveResident();

        ApartmentDto apartmentDto = ApartmentDto.builder()
                .number(33)
                .floor(3)
                .area(85.0)
                .buildingId(buildingId)
                .ownerId(ownerId)
                .build();

        ApartmentDao.createApartment(apartmentDto);
        long apartmentId = apartmentDto.getId();

        ApartmentDto retrievedDto = ApartmentDao.getApartment(apartmentId);

        assertNotNull(retrievedDto);
        assertEquals(apartmentId, retrievedDto.getId());
        assertEquals(33, retrievedDto.getNumber());
        assertEquals(3, retrievedDto.getFloor());
        assertEquals(85.0, retrievedDto.getArea());
        assertEquals(buildingId, retrievedDto.getBuildingId());
        assertEquals(ownerId, retrievedDto.getOwnerId());
    }

    @Test
    public void whenGetApartments_thenReturnsListOfApartments() {
        long buildingId = createAndSaveBuilding();
        long ownerId = createAndSaveResident();

        ApartmentDto apt1 = ApartmentDto.builder()
                .number(101).floor(1).area(50.0)
                .buildingId(buildingId).ownerId(ownerId).build();
        ApartmentDao.createApartment(apt1);

        ApartmentDto apt2 = ApartmentDto.builder()
                .number(102).floor(1).area(55.0)
                .buildingId(buildingId).ownerId(ownerId).build();
        ApartmentDao.createApartment(apt2);

        List<ApartmentDto> result = ApartmentDao.getApartments();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // Update
    @Test
    public void whenUpdateApartment_thenChangesArePersisted() {
        long buildingId = createAndSaveBuilding();
        long ownerId = createAndSaveResident();

        ApartmentDto apartmentDto = ApartmentDto.builder()
                .number(15)
                .floor(2)
                .area(70.0)
                .buildingId(buildingId)
                .ownerId(ownerId)
                .build();

        ApartmentDao.createApartment(apartmentDto);
        long apartmentId = apartmentDto.getId();

        ApartmentDto updatedDto = ApartmentDto.builder()
                .id(apartmentId)
                .number(20)
                .floor(4)
                .area(90.0)
                .buildingId(buildingId)
                .ownerId(ownerId)
                .build();

        ApartmentDao.updateApartment(apartmentId, updatedDto);

        ApartmentDto retrievedDto = ApartmentDao.getApartment(apartmentId);

        assertNotNull(retrievedDto);
        assertEquals(apartmentId, retrievedDto.getId());
        assertEquals(20, retrievedDto.getNumber());
        assertEquals(4, retrievedDto.getFloor());
        assertEquals(90.0, retrievedDto.getArea());
    }

    // Delete
    @Test
    public void whenDeleteApartment_thenItIsRemoved() {
        long buildingId = createAndSaveBuilding();
        long ownerId = createAndSaveResident();

        ApartmentDto apartmentDto = ApartmentDto.builder()
                .number(12)
                .floor(1)
                .area(60.0)
                .buildingId(buildingId)
                .ownerId(ownerId)
                .build();

        ApartmentDao.createApartment(apartmentDto);
        long apartmentId = apartmentDto.getId();

        ApartmentDao.deleteApartment(apartmentId);

        ApartmentDto retrievedDto = ApartmentDao.getApartment(apartmentId);
        assertNull(retrievedDto, "Apartment should be null after deletion");
    }

    private long createAndSaveBuilding() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Building b = new Building();
            b.setAddress("Test Street 1");
            b.setNumberOfFloors(10);
            b.setNumberOfApartments(20);
            b.setBuiltUpArea(500.0);
            b.setCommonAreas(50.0);
            session.persist(b);
            session.getTransaction().commit();
            return b.getId();
        }
    }

    private long createAndSaveResident() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Resident r = new Resident();
            r.setFirstName("John");
            r.setMiddleName("D");
            r.setLastName("Doe");
            r.setUcn("8001019999");
            r.setBirthDate(Date.valueOf("1980-01-01").toLocalDate());
            session.persist(r);
            session.getTransaction().commit();
            return r.getId();
        }
    }

    private List<String> validate(ApartmentDto apartmentDto) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(apartmentDto)
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.toList());
        }
    }

}