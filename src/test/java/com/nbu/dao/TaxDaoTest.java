package com.nbu.dao;

import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.dto.request.TaxDto;
import com.nbu.entity.Apartment;
import com.nbu.entity.Building;
import com.nbu.entity.Resident;
import com.nbu.entity.Tax;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class TaxDaoTest {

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
    public void whenInvalidAmountIsZero_thenValidationFails() {
        TaxDto taxDto = TaxDto.builder()
                .amount(BigDecimal.ZERO)
                .taxTypeId(1)
                .apartmentId(1)
                .build();

        List<String> messages = validate(taxDto);

        assertTrue(messages.contains("The amount must be greater than zero!"));
    }

    @Test
    public void whenInvalidAmountIsNegative_thenValidationFails() {
        TaxDto taxDto = TaxDto.builder()
                .amount(BigDecimal.valueOf(-10.00))
                .taxTypeId(1)
                .apartmentId(1)
                .build();

        List<String> messages = validate(taxDto);

        assertTrue(messages.contains("The amount must be greater than zero!"));
    }

    @Test
    public void whenValidTax_thenNoValidationErrors() {
        TaxDto taxDto = TaxDto.builder()
                .amount(BigDecimal.valueOf(50.00))
                .taxTypeId(1)
                .apartmentId(1)
                .build();

        List<String> messages = validate(taxDto);

        assertEquals(0, messages.size());
    }


    // CRUD Tests

    // Create
    @Test
    public void whenValidTaxDto_thenPersistsAndSetsId() {
        long apartmentId = createAndSaveApartmentStructure();
        long taxTypeId = createAndSaveTaxType();

        TaxDto taxDto = TaxDto.builder()
                .amount(BigDecimal.valueOf(100.00))
                .apartmentId(apartmentId)
                .taxTypeId(taxTypeId)
                .build();

        TaxDao.createTax(taxDto);
        assertTrue(taxDto.getId() > 0, "DAO should set the generated ID on the DTO");

        try (Session session = sessionFactory.openSession()) {
            var savedEntity = session.find(Tax.class, taxDto.getId());

            assertNotNull(savedEntity);
            assertEquals(0, BigDecimal.valueOf(100.00).compareTo(savedEntity.getAmount()));
            assertEquals(apartmentId, savedEntity.getApartment().getId());
            assertEquals(taxTypeId, savedEntity.getType().getId());
        }
    }

    // Read
    @Test
    public void whenGetTaxById_thenReturnsCorrectTaxDto() {
        long apartmentId = createAndSaveApartmentStructure();
        long taxTypeId = createAndSaveTaxType();

        TaxDto taxDto = TaxDto.builder()
                .amount(BigDecimal.valueOf(75.50))
                .apartmentId(apartmentId)
                .taxTypeId(taxTypeId)
                .build();

        TaxDao.createTax(taxDto);
        long taxId = taxDto.getId();

        TaxDto retrievedDto = TaxDao.getTax(taxId);

        assertNotNull(retrievedDto);
        assertEquals(taxId, retrievedDto.getId());
        assertEquals(0, BigDecimal.valueOf(75.50).compareTo(retrievedDto.getAmount()));
        assertEquals(apartmentId, retrievedDto.getApartmentId());
        assertEquals(taxTypeId, retrievedDto.getTaxTypeId());
    }

    @Test
    public void whenGetTaxes_thenReturnsListOfTaxes() {
        long apartmentId = createAndSaveApartmentStructure();
        long taxTypeId = createAndSaveTaxType();

        TaxDto t1 = TaxDto.builder()
                .amount(BigDecimal.valueOf(100.00))
                .apartmentId(apartmentId)
                .taxTypeId(taxTypeId)
                .build();
        TaxDao.createTax(t1);

        TaxDto t2 = TaxDto.builder()
                .amount(BigDecimal.valueOf(200.00))
                .apartmentId(apartmentId)
                .taxTypeId(taxTypeId)
                .build();
        TaxDao.createTax(t2);

        List<TaxDto> result = TaxDao.getTaxes();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // Update
    @Test
    public void whenUpdateTax_thenChangesArePersisted() {
        long apartmentId = createAndSaveApartmentStructure();
        long taxTypeId = createAndSaveTaxType();

        TaxDto taxDto = TaxDto.builder()
                .amount(BigDecimal.valueOf(50.00))
                .apartmentId(apartmentId)
                .taxTypeId(taxTypeId)
                .build();

        TaxDao.createTax(taxDto);
        long taxId = taxDto.getId();

        TaxDto updatedDto = TaxDto.builder()
                .id(taxId)
                .amount(BigDecimal.valueOf(150.00))
                .apartmentId(apartmentId)
                .taxTypeId(taxTypeId)
                .build();

        TaxDao.updateTax(updatedDto);

        TaxDto retrievedDto = TaxDao.getTax(taxId);

        assertNotNull(retrievedDto);
        assertEquals(taxId, retrievedDto.getId());
        assertEquals(0, BigDecimal.valueOf(150.00).compareTo(retrievedDto.getAmount()));
    }

    // Delete
    @Test
    public void whenDeleteTax_thenItIsRemoved() {
        long apartmentId = createAndSaveApartmentStructure();
        long taxTypeId = createAndSaveTaxType();

        TaxDto taxDto = TaxDto.builder()
                .amount(BigDecimal.valueOf(20.00))
                .apartmentId(apartmentId)
                .taxTypeId(taxTypeId)
                .build();

        TaxDao.createTax(taxDto);
        long taxId = taxDto.getId();

        TaxDao.deleteTax(taxDto);

        try (Session session = sessionFactory.openSession()) {
            Tax deletedEntity = session.find(Tax.class, taxId);
            assertNull(deletedEntity, "Tax should be null after deletion");
        }
    }

    private List<String> validate(TaxDto taxDto) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(taxDto)
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.toList());
        }
    }

    // Helper methods to create dependencies
    private long createAndSaveApartmentStructure() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            // 1. Create Building
            Building b = new Building();
            b.setAddress("Tax Dao Test St. 1");
            b.setNumberOfFloors(5);
            b.setNumberOfApartments(10);
            b.setBuiltUpArea(500.0);
            b.setCommonAreas(50.0);
            session.persist(b);

            // 2. Create Owner (Resident)
            Resident r = new Resident();
            r.setFirstName("Tax");
            r.setMiddleName("Owner");
            r.setLastName("Testov");
            r.setUcn("6105148607");
            r.setBirthDate(LocalDate.of(1961, 5, 14));
            session.persist(r);

            // 3. Create Apartment
            Apartment a = new Apartment();
            a.setNumber(1);
            a.setFloor(1);
            a.setArea(60.0);
            a.setBuilding(b);
            a.setOwner(r);
            session.persist(a);

            session.getTransaction().commit();
            return a.getId();
        }
    }

    private long createAndSaveTaxType() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            TaxType tt = new TaxType();
            tt.setName("General Maintenance");
            session.persist(tt);
            session.getTransaction().commit();
            return tt.getId();
        }
    }
}