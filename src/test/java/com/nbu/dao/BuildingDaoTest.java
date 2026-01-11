package com.nbu.dao;

import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.dto.request.BuildingDto;
import com.nbu.entity.Building;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class BuildingDaoTest {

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
    public void whenInvalidAddressIsBlank_thenValidationFails() {
        BuildingDto buildingDto = BuildingDto.builder()
                .address("")
                .numberOfFloors(5)
                .numberOfApartments(10)
                .builtUpArea(500.0)
                .commonAreas(50.0)
                .build();

        List<String> messages = validate(buildingDto);

        assertEquals(1, messages.size());
        assertEquals("Address cannot be blank!", messages.getFirst());
    }

    @Test
    public void whenInvalidNumberOfFloorsIsZero_thenValidationFails() {
        BuildingDto buildingDto = BuildingDto.builder()
                .address("Test Street 1")
                .numberOfFloors(0)
                .numberOfApartments(10)
                .builtUpArea(500.0)
                .commonAreas(50.0)
                .build();

        List<String> messages = validate(buildingDto);

        assertEquals(1, messages.size());
        assertEquals("Number of floors must be at least 1!", messages.getFirst());
    }

    @Test
    public void whenInvalidNumberOfApartmentsIsZero_thenValidationFails() {
        BuildingDto buildingDto = BuildingDto.builder()
                .address("Test Street 1")
                .numberOfFloors(5)
                .numberOfApartments(0)
                .builtUpArea(500.0)
                .commonAreas(50.0)
                .build();

        List<String> messages = validate(buildingDto);

        assertEquals(1, messages.size());
        assertEquals("Number of apartments must be at least 1!", messages.getFirst());
    }

    @Test
    public void whenInvalidBuiltUpAreaIsNegative_thenValidationFails() {
        BuildingDto buildingDto = BuildingDto.builder()
                .address("Test Street 1")
                .numberOfFloors(5)
                .numberOfApartments(10)
                .builtUpArea(-100.0)
                .commonAreas(50.0)
                .build();

        List<String> messages = validate(buildingDto);

        assertEquals(1, messages.size());
        assertEquals("Built-up area must be greater than 0!", messages.getFirst());
    }

    @Test
    public void whenInvalidCommonAreasIsNegative_thenValidationFails() {
        BuildingDto buildingDto = BuildingDto.builder()
                .address("Test Street 1")
                .numberOfFloors(5)
                .numberOfApartments(10)
                .builtUpArea(500.0)
                .commonAreas(-5.0)
                .build();

        List<String> messages = validate(buildingDto);

        assertEquals(1, messages.size());
        assertEquals("Common areas must be at least 0!", messages.getFirst());
    }

    @Test
    public void whenValidBuilding_thenNoValidationErrors() {
        BuildingDto buildingDto = BuildingDto.builder()
                .address("Valid Street 123")
                .numberOfFloors(10)
                .numberOfApartments(20)
                .builtUpArea(1200.5)
                .commonAreas(120.0)
                .build();

        List<String> messages = validate(buildingDto);

        assertEquals(0, messages.size());
    }


    // CRUD Tests

    // Create
    @Test
    public void whenValidBuildingDto_thenPersistsAndSetsId() {
        BuildingDto buildingDto = BuildingDto.builder()
                .address("Sunset Boulevard 1")
                .numberOfFloors(8)
                .numberOfApartments(32)
                .builtUpArea(2500.0)
                .commonAreas(250.0)
                .build();

        BuildingDao.createBuilding(buildingDto);
        assertTrue(buildingDto.getId() > 0, "DAO should set the generated ID on the DTO");
        try (Session session = sessionFactory.openSession()) {
            var savedEntity = session.find(Building.class, buildingDto.getId());

            assertNotNull(savedEntity);
            assertEquals("Sunset Boulevard 1", savedEntity.getAddress());
            assertEquals(8, savedEntity.getNumberOfFloors());
            assertEquals(32, savedEntity.getNumberOfApartments());
            assertEquals(2500.0, savedEntity.getBuiltUpArea());
            assertEquals(250.0, savedEntity.getCommonAreas());
        }
    }



    // Read
    @Test
    public void whenGetBuildingById_thenReturnsCorrectBuildingDto() {
        BuildingDto buildingDto = BuildingDto.builder()
                .address("Downtown Ave 5")
                .numberOfFloors(5)
                .numberOfApartments(15)
                .builtUpArea(800.0)
                .commonAreas(80.0)
                .build();

        BuildingDao.createBuilding(buildingDto);
        long buildingId = buildingDto.getId();

        BuildingDto retrievedDto = BuildingDao.getBuilding(buildingId);

        assertNotNull(retrievedDto);
        assertEquals(buildingId, retrievedDto.getId());
        assertEquals("Downtown Ave 5", retrievedDto.getAddress());
        assertEquals(5, retrievedDto.getNumberOfFloors());
        assertEquals(15, retrievedDto.getNumberOfApartments());
        assertEquals(800.0, retrievedDto.getBuiltUpArea());
    }

    @Test
    public void whenGetBuildings_thenReturnsListOfBuildings() {
        BuildingDto b1 = BuildingDto.builder()
                .address("Building A")
                .numberOfFloors(3)
                .numberOfApartments(6)
                .builtUpArea(300.0)
                .commonAreas(30.0)
                .build();
        BuildingDao.createBuilding(b1);

        BuildingDto b2 = BuildingDto.builder()
                .address("Building B")
                .numberOfFloors(4)
                .numberOfApartments(8)
                .builtUpArea(400.0)
                .commonAreas(40.0)
                .build();
        BuildingDao.createBuilding(b2);

        List<BuildingDto> result = BuildingDao.getBuildings();

        assertNotNull(result);
        assertEquals(2, result.size());
    }



    // Update
    @Test
    public void whenUpdateBuilding_thenChangesArePersisted() {
        BuildingDto buildingDto = BuildingDto.builder()
                .address("Old Address")
                .numberOfFloors(2)
                .numberOfApartments(4)
                .builtUpArea(200.0)
                .commonAreas(20.0)
                .build();

        BuildingDao.createBuilding(buildingDto);
        long buildingId = buildingDto.getId();

        BuildingDto updatedDto = BuildingDto.builder()
                .id(buildingId)
                .address("New Address")
                .numberOfFloors(3)
                .numberOfApartments(6)
                .builtUpArea(300.0)
                .commonAreas(30.0)
                .build();

        BuildingDao.updateBuilding(buildingId, updatedDto);

        BuildingDto retrievedDto = BuildingDao.getBuilding(buildingId);

        assertNotNull(retrievedDto);
        assertEquals(buildingId, retrievedDto.getId());
        assertEquals("New Address", retrievedDto.getAddress());
        assertEquals(3, retrievedDto.getNumberOfFloors());
        assertEquals(6, retrievedDto.getNumberOfApartments());
        assertEquals(300.0, retrievedDto.getBuiltUpArea());
    }


    // Delete
    @Test
    public void whenDeleteBuilding_thenItIsRemoved() {
        BuildingDto buildingDto = BuildingDto.builder()
                .address("To Be Deleted")
                .numberOfFloors(1)
                .numberOfApartments(1)
                .builtUpArea(100.0)
                .commonAreas(10.0)
                .build();

        BuildingDao.createBuilding(buildingDto);
        long buildingId = buildingDto.getId();

        BuildingDao.deleteBuilding(buildingId);

        try (Session session = sessionFactory.openSession()) {
            Building deletedEntity = session.find(Building.class, buildingId);
            assertNull(deletedEntity, "Building should be null after deletion");
        }
    }

    private List<String> validate(BuildingDto buildingDto) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(buildingDto)
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.toList());
        }
    }
}