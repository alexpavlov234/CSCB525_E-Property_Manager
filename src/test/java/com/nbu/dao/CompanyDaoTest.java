package com.nbu.dao;

import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.dto.request.CompanyDto;
import com.nbu.entity.Company;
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

class CompanyDaoTest {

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
        CompanyDto companyDto = CompanyDto.builder()
                .name("")
                .uic("123456789")
                .vatNumber("BG123456789")
                .registeredAddress("Some Address")
                .mailingAddress("Some Address")
                .build();

        List<String> messages = validate(companyDto);

        assertTrue(messages.contains("Company name cannot be blank!"));
    }

    @Test
    public void whenInvalidNameDoesNotStartWithCapital_thenValidationFails() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("lowerCaseName")
                .uic("123456789")
                .vatNumber("BG123456789")
                .registeredAddress("Some Address")
                .mailingAddress("Some Address")
                .build();

        List<String> messages = validate(companyDto);

        assertTrue(messages.contains("Company name has to start with capital letter!"));
    }

    @Test
    public void whenInvalidUicLength_thenValidationFails() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Valid Name")
                .uic("123")
                .vatNumber("BG123456789")
                .registeredAddress("Some Address")
                .mailingAddress("Some Address")
                .build();

        List<String> messages = validate(companyDto);

        assertTrue(messages.contains("UIC must be exactly 9 characters long!"));
    }

    @Test
    public void whenInvalidUicIsBlank_thenValidationFails() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Valid Name")
                .uic("")
                .vatNumber("BG123456789")
                .registeredAddress("Some Address")
                .mailingAddress("Some Address")
                .build();

        List<String> messages = validate(companyDto);

        assertTrue(messages.contains("UIC cannot be blank!"));
    }

    @Test
    public void whenInvalidVatNumberIsBlank_thenValidationFails() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Valid Name")
                .uic("123456789")
                .vatNumber("")
                .registeredAddress("Some Address")
                .mailingAddress("Some Address")
                .build();

        List<String> messages = validate(companyDto);

        assertTrue(messages.contains("VAT number cannot be blank!"));
    }
    @Test
    public void whenInvalidVatNumberFormat_thenValidationFails() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Valid Name")
                .uic("123456789")
                .vatNumber("INVALID_VAT")
                .registeredAddress("Some Address")
                .mailingAddress("Some Address")
                .build();

        List<String> messages = validate(companyDto);

        assertTrue(messages.contains("VAT number must be 'BG' + 9 digits or 10 digits"));
    }

    @Test
    public void whenInvalidRegisteredAddressIsBlank_thenValidationFails() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Valid Name")
                .uic("123456789")
                .vatNumber("BG123456789")
                .registeredAddress("")
                .mailingAddress("Some Address")
                .build();

        List<String> messages = validate(companyDto);

        assertTrue(messages.contains("Registered address cannot be blank!"));
    }

    @Test
    public void whenInvalidMailingAddressIsBlank_thenValidationFails() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Valid Name")
                .uic("123456789")
                .vatNumber("BG123456789")
                .registeredAddress("Some Address")
                .mailingAddress("")
                .build();

        List<String> messages = validate(companyDto);

        assertTrue(messages.contains("Mailing address cannot be blank!"));
    }

    @Test
    public void whenValidCompany_thenNoValidationErrors() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Valid Company Ltd")
                .uic("123456789")
                .vatNumber("BG123456789")
                .registeredAddress("Sofia, Str. 1")
                .mailingAddress("Sofia, Str. 1")
                .build();

        List<String> messages = validate(companyDto);

        assertEquals(0, messages.size());
    }


    // CRUD Tests

    // Create
    @Test
    public void whenValidCompanyDto_thenPersistsAndSetsId() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Alpha Corp")
                .uic("999999999")
                .vatNumber("BG999999999")
                .registeredAddress("Business Park 1")
                .mailingAddress("PO Box 100")
                .build();

        CompanyDao.createCompany(companyDto);
        assertTrue(companyDto.getId() > 0, "DAO should set the generated ID on the DTO");

        try (Session session = sessionFactory.openSession()) {
            var savedEntity = session.find(Company.class, companyDto.getId());

            assertNotNull(savedEntity);
            assertEquals("Alpha Corp", savedEntity.getName());
            assertEquals("999999999", savedEntity.getUic());
            assertEquals("BG999999999", savedEntity.getVatNumber());
            assertEquals("Business Park 1", savedEntity.getRegisteredAddress());
            assertEquals("PO Box 100", savedEntity.getMailingAddress());
        }
    }

    // Read
    @Test
    public void whenGetCompanyById_thenReturnsCorrectCompanyDto() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Beta Ltd")
                .uic("888888888")
                .vatNumber("BG888888888")
                .registeredAddress("Main St 5")
                .mailingAddress("Main St 5")
                .build();

        CompanyDao.createCompany(companyDto);
        long companyId = companyDto.getId();

        CompanyDto retrievedDto = CompanyDao.getCompany(companyId);

        assertNotNull(retrievedDto);
        assertEquals(companyId, retrievedDto.getId());
        assertEquals("Beta Ltd", retrievedDto.getName());
        assertEquals("888888888", retrievedDto.getUic());
        assertEquals("BG888888888", retrievedDto.getVatNumber());
        assertEquals("Main St 5", retrievedDto.getRegisteredAddress());
        assertEquals("Main St 5", retrievedDto.getMailingAddress());
    }

    @Test
    public void whenGetCompanies_thenReturnsListOfCompanies() {
        CompanyDto c1 = CompanyDto.builder()
                .name("Company A")
                .uic("111111111")
                .vatNumber("BG111111111")
                .registeredAddress("Addr A")
                .mailingAddress("Addr A")
                .build();
        CompanyDao.createCompany(c1);

        CompanyDto c2 = CompanyDto.builder()
                .name("Company B")
                .uic("222222222")
                .vatNumber("BG222222222")
                .registeredAddress("Addr B")
                .mailingAddress("Addr B")
                .build();
        CompanyDao.createCompany(c2);

        List<CompanyDto> result = CompanyDao.getCompanies();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // Update
    @Test
    public void whenUpdateCompany_thenChangesArePersisted() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Original Name")
                .uic("123456789")
                .vatNumber("BG123456789")
                .registeredAddress("Old Addr")
                .mailingAddress("Old Addr")
                .build();

        CompanyDao.createCompany(companyDto);
        long companyId = companyDto.getId();

        CompanyDto updatedDto = CompanyDto.builder()
                .id(companyId)
                .name("Updated Name")
                .uic("987654321")
                .vatNumber("BG987654321")
                .registeredAddress("New Addr")
                .mailingAddress("New Addr")
                .build();

        CompanyDao.updateCompany(companyId, updatedDto);

        CompanyDto retrievedDto = CompanyDao.getCompany(companyId);

        assertNotNull(retrievedDto);
        assertEquals(companyId, retrievedDto.getId());
        assertEquals("Updated Name", retrievedDto.getName());
        assertEquals("987654321", retrievedDto.getUic());
        assertEquals("BG987654321", retrievedDto.getVatNumber());
        assertEquals("New Addr", retrievedDto.getRegisteredAddress());
        assertEquals("New Addr", retrievedDto.getMailingAddress());
    }

    // Delete
    @Test
    public void whenDeleteCompany_thenItIsRemoved() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("To Be Deleted")
                .uic("555555555")
                .vatNumber("BG555555555")
                .registeredAddress("Temp Addr")
                .mailingAddress("Temp Addr")
                .build();

        CompanyDao.createCompany(companyDto);
        long companyId = companyDto.getId();

        CompanyDao.deleteCompany(companyId);

        try (Session session = sessionFactory.openSession()) {
            Company deletedEntity = session.find(Company.class, companyId);
            assertNull(deletedEntity, "Company should be null after deletion");
        }
    }

    private List<String> validate(CompanyDto companyDto) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(companyDto)
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.toList());
        }
    }
}