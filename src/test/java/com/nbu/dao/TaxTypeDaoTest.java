package com.nbu.dao;

import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.dto.request.TaxTypeDto;
import com.nbu.entity.TaxType;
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

class TaxTypeDaoTest {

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
        TaxTypeDto taxTypeDto = TaxTypeDto.builder()
                .name("")
                .build();

        List<String> messages = validate(taxTypeDto);

        assertTrue(messages.contains("The type must not be blank!"));
    }

    @Test
    public void whenValidTaxType_thenNoValidationErrors() {
        TaxTypeDto taxTypeDto = TaxTypeDto.builder()
                .name("Maintenance")
                .build();

        List<String> messages = validate(taxTypeDto);

        assertEquals(0, messages.size());
    }


    // CRUD Tests

    // Create
    @Test
    public void whenValidTaxTypeDto_thenPersistsAndSetsId() {
        TaxTypeDto taxTypeDto = TaxTypeDto.builder()
                .name("Elevator")
                .build();

        TaxTypeDao.createTaxType(taxTypeDto);
        assertTrue(taxTypeDto.getId() > 0, "DAO should set the generated ID on the DTO");

        try (Session session = sessionFactory.openSession()) {
            var savedEntity = session.find(TaxType.class, taxTypeDto.getId());

            assertNotNull(savedEntity);
            assertEquals("Elevator", savedEntity.getName());
        }
    }

    // Read
    @Test
    public void whenGetTaxTypeById_thenReturnsCorrectTaxTypeDto() {
        TaxTypeDto taxTypeDto = TaxTypeDto.builder()
                .name("Cleaning")
                .build();

        TaxTypeDao.createTaxType(taxTypeDto);
        long taxTypeId = taxTypeDto.getId();

        TaxTypeDto retrievedDto = TaxTypeDao.getTaxType(taxTypeId);

        assertNotNull(retrievedDto);
        assertEquals(taxTypeId, retrievedDto.getId());
        assertEquals("Cleaning", retrievedDto.getName());
    }

    @Test
    public void whenGetTaxTypes_thenReturnsListOfTaxTypes() {
        TaxTypeDto t1 = TaxTypeDto.builder()
                .name("Type One")
                .build();
        TaxTypeDao.createTaxType(t1);

        TaxTypeDto t2 = TaxTypeDto.builder()
                .name("Type Two")
                .build();
        TaxTypeDao.createTaxType(t2);

        List<TaxTypeDto> result = TaxTypeDao.getTaxTypes();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // Update
    @Test
    public void whenUpdateTaxType_thenChangesArePersisted() {
        TaxTypeDto taxTypeDto = TaxTypeDto.builder()
                .name("Old Type")
                .build();

        TaxTypeDao.createTaxType(taxTypeDto);
        long taxTypeId = taxTypeDto.getId();

        TaxTypeDto updatedDto = TaxTypeDto.builder()
                .id(taxTypeId)
                .name("New Type")
                .build();

        // Note: TaxTypeDao.updateTaxType takes the DTO directly, unlike EmployeeDao
        TaxTypeDao.updateTaxType(updatedDto);

        TaxTypeDto retrievedDto = TaxTypeDao.getTaxType(taxTypeId);

        assertNotNull(retrievedDto);
        assertEquals(taxTypeId, retrievedDto.getId());
        assertEquals("New Type", retrievedDto.getName());
    }

    // Delete
    @Test
    public void whenDeleteTaxType_thenItIsRemoved() {
        TaxTypeDto taxTypeDto = TaxTypeDto.builder()
                .name("To Be Deleted")
                .build();

        TaxTypeDao.createTaxType(taxTypeDto);
        long taxTypeId = taxTypeDto.getId();

        TaxTypeDao.deleteTaxType(taxTypeId);

        try (Session session = sessionFactory.openSession()) {
            TaxType deletedEntity = session.find(TaxType.class, taxTypeId);
            assertNull(deletedEntity, "TaxType should be null after deletion");
        }
    }

    private List<String> validate(TaxTypeDto taxTypeDto) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(taxTypeDto)
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.toList());
        }
    }
}