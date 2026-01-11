package com.nbu.dao;

import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.dto.request.ResidentDto;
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

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ResidentDaoTest {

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
    public void whenInvalidFirstNameIsBlank_thenValidationFails() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertTrue(messages.contains("First name cannot be blank!"));
    }

    @Test
    public void whenInvalidFirstNameDoesNotStartWithCapital_thenValidationFails() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertTrue(messages.contains("First name has to start with capital letter!"));
    }

    @Test
    public void whenInvalidMiddleNameIsBlank_thenValidationFails() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Ivan")
                .middleName("")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertTrue(messages.contains("Middle name cannot be blank!"));
    }

    @Test
    public void whenInvalidMiddleNameDoesNotStartWithCapital_thenValidationFails() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Ivan")
                .middleName("ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertTrue(messages.contains("Middle name has to start with capital letter!"));
    }

    @Test
    public void whenInvalidLastNameIsBlank_thenValidationFails() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertTrue(messages.contains("Last name cannot be blank!"));
    }

    @Test
    public void whenInvalidLastNameDoesNotStartWithCapital_thenValidationFails() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertTrue(messages.contains("Last name has to start with capital letter!"));
    }

    @Test
    public void whenInvalidUcnIsBlank_thenValidationFails() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("")
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertTrue(messages.contains("UCN cannot be blank!"));
    }

    @Test
    public void whenInvalidUcnFormat_thenValidationFails() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148603") // Invalid checksum
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertTrue(messages.contains("UCN is not valid!"));
    }

    @Test
    public void whenInvalidBirthDateIsNull_thenValidationFails() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(null)
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertTrue(messages.contains("Birth date cannot be null!"));
    }

    @Test
    public void whenInvalidBirthDateIsInFuture_thenValidationFails() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.now().plusDays(1))
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertTrue(messages.contains("Birth date cannot be in the future!"));
    }

    @Test
    public void whenValidResident_thenNoValidationErrors() {
        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(1L)
                .build();

        List<String> messages = validate(residentDto);

        assertEquals(0, messages.size());
    }


    // CRUD Tests

    // Create
    @Test
    public void whenValidResidentDto_thenPersistsAndSetsId() {
        // Prepare prerequisite Apartment structure
        long apartmentId = createAndSaveApartmentStructure();

        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Georgi")
                .middleName("Georgiev")
                .lastName("Georgiev")
                .ucn("8001019999")
                .birthDate(LocalDate.of(1980, 1, 1))
                .useElevator(true)
                .apartmentId(apartmentId)
                .build();

        ResidentDao.createResident(residentDto);
        assertTrue(residentDto.getId() > 0, "DAO should set the generated ID on the DTO");

        try (Session session = sessionFactory.openSession()) {
            var savedEntity = session.find(Resident.class, residentDto.getId());

            assertNotNull(savedEntity);
            assertEquals("Georgi", savedEntity.getFirstName());
            assertEquals("Georgiev", savedEntity.getMiddleName());
            assertEquals("Georgiev", savedEntity.getLastName());
            assertEquals("8001019999", savedEntity.getUcn());
            assertEquals(LocalDate.of(1980, 1, 1), savedEntity.getBirthDate());
            assertTrue(savedEntity.isUseElevator());
            assertEquals(apartmentId, savedEntity.getApartment().getId());
        }
    }

    // Read
    @Test
    public void whenGetResidentById_thenReturnsCorrectResidentDto() {
        long apartmentId = createAndSaveApartmentStructure();

        ResidentDto residentDto = ResidentDto.builder()
                .firstName("Maria")
                .middleName("Ivanova")
                .lastName("Dimitrova")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .useElevator(false)
                .apartmentId(apartmentId)
                .build();

        ResidentDao.createResident(residentDto);
        long residentId = residentDto.getId();

        ResidentDto retrievedDto = ResidentDao.getResident(residentId);

        assertNotNull(retrievedDto);
        assertEquals(residentId, retrievedDto.getId());
        assertEquals("Maria", retrievedDto.getFirstName());
        assertEquals("Ivanova", retrievedDto.getMiddleName());
        assertEquals("Dimitrova", retrievedDto.getLastName());
        assertEquals("6105148607", retrievedDto.getUcn());
        assertEquals(LocalDate.of(1961, 5, 14), retrievedDto.getBirthDate());
        assertFalse(retrievedDto.isUseElevator());
        assertEquals(apartmentId, retrievedDto.getApartmentId());
    }

    @Test
    public void whenGetResidents_thenReturnsListOfResidents() {
        long apartmentId = createAndSaveApartmentStructure();

        ResidentDto r1 = ResidentDto.builder()
                .firstName("Resident")
                .middleName("One")
                .lastName("Test")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(apartmentId)
                .build();
        ResidentDao.createResident(r1);

        ResidentDto r2 = ResidentDto.builder()
                .firstName("Resident")
                .middleName("Two")
                .lastName("Test")
                .ucn("8001019999")
                .birthDate(LocalDate.of(1980, 1, 1))
                .apartmentId(apartmentId)
                .build();
        ResidentDao.createResident(r2);

        List<ResidentDto> result = ResidentDao.getResidents();

        assertNotNull(result);
        assertEquals(3, result.size());
    }

    // Update
    @Test
    public void whenUpdateResident_thenChangesArePersisted() {
        long apartmentId = createAndSaveApartmentStructure();

        ResidentDto residentDto = ResidentDto.builder()
                .firstName("OldName")
                .middleName("OldMiddle")
                .lastName("OldLast")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .useElevator(true)
                .apartmentId(apartmentId)
                .build();

        ResidentDao.createResident(residentDto);
        long residentId = residentDto.getId();

        ResidentDto updatedDto = ResidentDto.builder()
                .id(residentId)
                .firstName("NewName")
                .middleName("NewMiddle")
                .lastName("NewLast")
                .ucn("8001019999")
                .birthDate(LocalDate.of(1980, 1, 1))
                .useElevator(false)
                .apartmentId(apartmentId)
                .build();

        ResidentDao.updateResident(residentId, updatedDto);

        ResidentDto retrievedDto = ResidentDao.getResident(residentId);

        assertNotNull(retrievedDto);
        assertEquals(residentId, retrievedDto.getId());
        assertEquals("NewName", retrievedDto.getFirstName());
        assertEquals("NewMiddle", retrievedDto.getMiddleName());
        assertEquals("NewLast", retrievedDto.getLastName());
        assertEquals("8001019999", retrievedDto.getUcn());
        assertEquals(LocalDate.of(1980, 1, 1), retrievedDto.getBirthDate());
        assertFalse(retrievedDto.isUseElevator());
        assertEquals(apartmentId, retrievedDto.getApartmentId());
    }

    // Delete
    @Test
    public void whenDeleteResident_thenItIsRemoved() {
        long apartmentId = createAndSaveApartmentStructure();

        ResidentDto residentDto = ResidentDto.builder()
                .firstName("ToBeDeleted")
                .middleName("M")
                .lastName("L")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .apartmentId(apartmentId)
                .build();

        ResidentDao.createResident(residentDto);
        long residentId = residentDto.getId();

        ResidentDao.deleteResident(residentId);

        try (Session session = sessionFactory.openSession()) {
            Resident deletedEntity = session.find(Resident.class, residentId);
            assertNull(deletedEntity, "Resident should be null after deletion");
        }
    }

    private List<String> validate(ResidentDto residentDto) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(residentDto)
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
            b.setAddress("Resident Test St. 1");
            b.setNumberOfFloors(5);
            b.setNumberOfApartments(10);
            b.setBuiltUpArea(500.0);
            b.setCommonAreas(50.0);
            session.persist(b);

            // 2. Create Owner (Resident) - Needed for Apartment
            Resident owner = new Resident();
            owner.setFirstName("Owner");
            owner.setMiddleName("Of");
            owner.setLastName("Apartment");
            owner.setUcn("6105148607");
            owner.setBirthDate(LocalDate.of(1961, 5, 14));
            session.persist(owner);

            // 3. Create Apartment
            Apartment a = new Apartment();
            a.setNumber(10);
            a.setFloor(2);
            a.setArea(75.0);
            a.setBuilding(b);
            a.setOwner(owner);
            session.persist(a);

            owner.setApartment(a);
            session.persist(owner);

            session.getTransaction().commit();
            return a.getId();
        }
    }
}