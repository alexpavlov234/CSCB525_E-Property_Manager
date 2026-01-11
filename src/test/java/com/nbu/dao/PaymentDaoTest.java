package com.nbu.dao;

import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.dto.request.PaymentDto;
import com.nbu.entity.*;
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

class PaymentDaoTest {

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
    public void whenInvalidAmountIsNull_thenValidationFails() {
        PaymentDto paymentDto = PaymentDto.builder()
                .amount(null)
                .paymentDate(LocalDate.now())
                .taxId(1)
                .employeeId(1)
                .build();

        List<String> messages = validate(paymentDto);

        assertTrue(messages.contains("Amount cannot be null."));
    }

    @Test
    public void whenInvalidAmountIsNegative_thenValidationFails() {
        PaymentDto paymentDto = PaymentDto.builder()
                .amount(BigDecimal.valueOf(-100))
                .paymentDate(LocalDate.now())
                .taxId(1)
                .employeeId(1)
                .build();

        List<String> messages = validate(paymentDto);

        assertTrue(messages.contains("Amount must be positive."));
    }

    @Test
    public void whenInvalidPaymentDateIsNull_thenValidationFails() {
        PaymentDto paymentDto = PaymentDto.builder()
                .amount(BigDecimal.valueOf(100))
                .paymentDate(null)
                .taxId(1)
                .employeeId(1)
                .build();

        List<String> messages = validate(paymentDto);

        assertTrue(messages.contains("Payment date cannot be null."));
    }

    @Test
    public void whenInvalidPaymentDateIsFuture_thenValidationFails() {
        PaymentDto paymentDto = PaymentDto.builder()
                .amount(BigDecimal.valueOf(100))
                .paymentDate(LocalDate.now().plusDays(1))
                .taxId(1)
                .employeeId(1)
                .build();

        List<String> messages = validate(paymentDto);

        assertTrue(messages.contains("Payment date cannot be in the future."));
    }

    @Test
    public void whenValidPayment_thenNoValidationErrors() {
        PaymentDto paymentDto = PaymentDto.builder()
                .amount(BigDecimal.valueOf(50.00))
                .paymentDate(LocalDate.now())
                .taxId(1)
                .employeeId(1)
                .build();

        List<String> messages = validate(paymentDto);

        assertEquals(0, messages.size());
    }


    // CRUD Tests

    // Create
    @Test
    public void whenValidPaymentDto_thenPersistsAndSetsId() {
        long companyId = createAndSaveCompany();
        long employeeId = createAndSaveEmployee(companyId);
        long taxId = createAndSaveTaxStructure(companyId);

        PaymentDto paymentDto = PaymentDto.builder()
                .amount(BigDecimal.valueOf(50.00))
                .paymentDate(LocalDate.now())
                .taxId(taxId)
                .employeeId(employeeId)
                .build();

        PaymentDao.createPayment(paymentDto);
        assertTrue(paymentDto.getId() > 0, "DAO should set the generated ID on the DTO");

        try (Session session = sessionFactory.openSession()) {
            var savedEntity = session.find(Payment.class, paymentDto.getId());

            assertNotNull(savedEntity);
            assertEquals(0, BigDecimal.valueOf(50.00).compareTo(savedEntity.getAmount())); // Compare BigDecimals properly
            assertEquals(LocalDate.now(), savedEntity.getPaymentDate());
            assertEquals(taxId, savedEntity.getTax().getId());
            assertEquals(employeeId, savedEntity.getEmployee().getId());
        }
    }

    // Read
    @Test
    public void whenGetPaymentById_thenReturnsCorrectPaymentDto() {
        long companyId = createAndSaveCompany();
        long employeeId = createAndSaveEmployee(companyId);
        long taxId = createAndSaveTaxStructure(companyId);

        PaymentDto paymentDto = PaymentDto.builder()
                .amount(BigDecimal.valueOf(75.50))
                .paymentDate(LocalDate.of(2023, 10, 15))
                .taxId(taxId)
                .employeeId(employeeId)
                .build();

        PaymentDao.createPayment(paymentDto);
        long paymentId = paymentDto.getId();

        PaymentDto retrievedDto = PaymentDao.getPayment(paymentId);

        assertNotNull(retrievedDto);
        assertEquals(paymentId, retrievedDto.getId());
        assertEquals(0, BigDecimal.valueOf(75.50).compareTo(retrievedDto.getAmount()));
        assertEquals(LocalDate.of(2023, 10, 15), retrievedDto.getPaymentDate());
        assertEquals(taxId, retrievedDto.getTaxId());
        assertEquals(employeeId, retrievedDto.getEmployeeId());
    }

    @Test
    public void whenGetPayments_thenReturnsListOfPayments() {
        long companyId = createAndSaveCompany();
        long employeeId = createAndSaveEmployee(companyId);
        long taxId = createAndSaveTaxStructure(companyId);

        PaymentDto p1 = PaymentDto.builder()
                .amount(BigDecimal.valueOf(100.00))
                .paymentDate(LocalDate.now())
                .taxId(taxId)
                .employeeId(employeeId)
                .build();
        PaymentDao.createPayment(p1);

        PaymentDto p2 = PaymentDto.builder()
                .amount(BigDecimal.valueOf(200.00))
                .paymentDate(LocalDate.now().minusDays(1))
                .taxId(taxId)
                .employeeId(employeeId)
                .build();
        PaymentDao.createPayment(p2);

        List<PaymentDto> result = PaymentDao.getPayments();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // Update
    @Test
    public void whenUpdatePayment_thenChangesArePersisted() {
        long companyId = createAndSaveCompany();
        long employeeId = createAndSaveEmployee(companyId);
        long taxId = createAndSaveTaxStructure(companyId);

        PaymentDto paymentDto = PaymentDto.builder()
                .amount(BigDecimal.valueOf(50.00))
                .paymentDate(LocalDate.of(2023, 1, 1))
                .taxId(taxId)
                .employeeId(employeeId)
                .build();

        PaymentDao.createPayment(paymentDto);
        long paymentId = paymentDto.getId();

        PaymentDto updatedDto = PaymentDto.builder()
                .id(paymentId)
                .amount(BigDecimal.valueOf(150.00))
                .paymentDate(LocalDate.of(2023, 1, 5))
                .taxId(taxId)
                .employeeId(employeeId)
                .build();

        PaymentDao.updatePayment(paymentId, updatedDto);

        PaymentDto retrievedDto = PaymentDao.getPayment(paymentId);

        assertNotNull(retrievedDto);
        assertEquals(paymentId, retrievedDto.getId());
        assertEquals(0, BigDecimal.valueOf(150.00).compareTo(retrievedDto.getAmount()));
        assertEquals(LocalDate.of(2023, 1, 5), retrievedDto.getPaymentDate());
    }

    // Delete
    @Test
    public void whenDeletePayment_thenItIsRemoved() {
        long companyId = createAndSaveCompany();
        long employeeId = createAndSaveEmployee(companyId);
        long taxId = createAndSaveTaxStructure(companyId);

        PaymentDto paymentDto = PaymentDto.builder()
                .amount(BigDecimal.valueOf(20.00))
                .paymentDate(LocalDate.now())
                .taxId(taxId)
                .employeeId(employeeId)
                .build();

        PaymentDao.createPayment(paymentDto);
        long paymentId = paymentDto.getId();

        PaymentDao.deletePayment(paymentId);

        try (Session session = sessionFactory.openSession()) {
            Payment deletedEntity = session.find(Payment.class, paymentId);
            assertNull(deletedEntity, "Payment should be null after deletion");
        }
    }

    private List<String> validate(PaymentDto paymentDto) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(paymentDto)
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.toList());
        }
    }

    // Helper methods to create dependencies hierarchy
    private long createAndSaveCompany() {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Company c = new Company();
            c.setName("Test Company");
            c.setUic("123456789");
            c.setVatNumber("BG123456789");
            c.setRegisteredAddress("Test Addr");
            c.setMailingAddress("Test Addr");
            session.persist(c);
            session.getTransaction().commit();
            return c.getId();
        }
    }

    private long createAndSaveEmployee(long companyId) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Company company = session.find(Company.class, companyId);
            Employee e = new Employee();
            e.setFirstName("John");
            e.setMiddleName("D");
            e.setLastName("Doe");
            e.setUcn("6105148607");
            e.setBirthDate(LocalDate.of(1961, 5, 14));
            e.setCompany(company);
            session.persist(e);
            session.getTransaction().commit();
            return e.getId();
        }
    }

    private long createAndSaveTaxStructure(long companyId) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            // 1. Create Building
            Building b = new Building();
            b.setAddress("Test Street 1");
            b.setNumberOfFloors(5);
            b.setNumberOfApartments(10);
            b.setBuiltUpArea(500.0);
            b.setCommonAreas(50.0);
            session.persist(b);

            // 2. Create Owner (Resident)
            Resident r = new Resident();
            r.setFirstName("Alice");
            r.setMiddleName("M");
            r.setLastName("Smith");
            r.setUcn("9001010000");
            r.setBirthDate(LocalDate.of(1990, 1, 1));
            session.persist(r);

            // 3. Create Apartment
            Apartment a = new Apartment();
            a.setNumber(1);
            a.setFloor(1);
            a.setArea(60.0);
            a.setBuilding(b);
            a.setOwner(r);
            session.persist(a);

            // 4. Create TaxType
            TaxType tt = new TaxType();
            tt.setName("Maintenance");
            session.persist(tt);

            // 5. Create Tax
            Tax t = new Tax();
            t.setAmount(BigDecimal.valueOf(50.00));
            t.setType(tt);
            t.setApartment(a);
            session.persist(t);

            session.getTransaction().commit();
            return t.getId();
        }
    }
}