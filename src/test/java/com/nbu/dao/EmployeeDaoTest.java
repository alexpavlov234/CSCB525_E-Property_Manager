package com.nbu.dao;

import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.dto.request.CompanyDto;
import com.nbu.dto.request.EmployeeDto;
import com.nbu.entity.Employee;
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

class EmployeeDaoTest {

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
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertTrue(messages.contains("First name cannot be blank!"));
    }

    @Test
    public void whenInvalidFirstNameDoesNotStartWithCapital_thenValidationFails() {
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertTrue(messages.contains("First name has to start with capital letter!"));
    }

    @Test
    public void whenInvalidMiddleNameIsBlank_thenValidationFails() {
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Ivan")
                .middleName("")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertTrue(messages.contains("Middle name cannot be blank!"));
    }

    @Test
    public void whenInvalidMiddleNameDoesNotStartWithCapital_thenValidationFails() {
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Ivan")
                .middleName("ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertTrue(messages.contains("Middle name has to start with capital letter!"));
    }

    @Test
    public void whenInvalidLastNameIsBlank_thenValidationFails() {
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertTrue(messages.contains("Last name cannot be blank!"));
    }

    @Test
    public void whenInvalidLastNameDoesNotStartWithCapital_thenValidationFails() {
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertTrue(messages.contains("Last name has to start with capital letter!"));
    }

    @Test
    public void whenInvalidUcnIsBlank_thenValidationFails() {
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertTrue(messages.contains("UCN cannot be blank!"));
    }

    @Test
    public void whenInvalidUcnFormat_thenValidationFails() {
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148603")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertTrue(messages.contains("UCN is not valid!"));
    }

    @Test
    public void whenInvalidBirthDateIsNull_thenValidationFails() {
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(null)
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertTrue(messages.contains("Birth date cannot be null!"));
    }

    @Test
    public void whenInvalidBirthDateIsInFuture_thenValidationFails() {
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.now().plusDays(1))
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertTrue(messages.contains("Birth date cannot be in the future!"));
    }

    @Test
    public void whenValidEmployee_thenNoValidationErrors() {
        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Petrov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(1)
                .build();

        List<String> messages = validate(employeeDto);

        assertEquals(0, messages.size());
    }


    // CRUD Tests

    // Create
    @Test
    public void whenValidEmployeeDto_thenPersistsAndSetsId() {
        // Prepare prerequisite Company
        CompanyDto companyDto = CompanyDto.builder()
                .name("Tech Corp")
                .uic("111111111")
                .vatNumber("BG111111111")
                .registeredAddress("Tech Park")
                .mailingAddress("Tech Park")
                .build();
        CompanyDao.createCompany(companyDto);

        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Ivan")
                .middleName("Ivanov")
                .lastName("Ivanov")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(companyDto.getId())
                .build();

        EmployeeDao.createEmployee(employeeDto);
        assertTrue(employeeDto.getId() > 0, "DAO should set the generated ID on the DTO");

        try (Session session = sessionFactory.openSession()) {
            var savedEntity = session.find(Employee.class, employeeDto.getId());

            assertNotNull(savedEntity);
            assertEquals("Ivan", savedEntity.getFirstName());
            assertEquals("Ivanov", savedEntity.getMiddleName());
            assertEquals("Ivanov", savedEntity.getLastName());
            assertEquals("6105148607", savedEntity.getUcn());
            assertEquals(LocalDate.of(1961, 5, 14), savedEntity.getBirthDate());
            assertEquals(companyDto.getId(), savedEntity.getCompany().getId());
        }
    }

    // Read
    @Test
    public void whenGetEmployeeById_thenReturnsCorrectEmployeeDto() {
        // Prepare Company
        CompanyDto companyDto = CompanyDto.builder()
                .name("Service Ltd")
                .uic("222222222")
                .vatNumber("BG222222222")
                .registeredAddress("City Center")
                .mailingAddress("City Center")
                .build();
        CompanyDao.createCompany(companyDto);

        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("Alice")
                .middleName("Marie")
                .lastName("Ivanova")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(companyDto.getId())
                .build();

        EmployeeDao.createEmployee(employeeDto);
        long employeeId = employeeDto.getId();

        EmployeeDto retrievedDto = EmployeeDao.getEmployee(employeeId);

        assertNotNull(retrievedDto);
        assertEquals(employeeId, retrievedDto.getId());
        assertEquals("Alice", retrievedDto.getFirstName());
        assertEquals("Marie", retrievedDto.getMiddleName());
        assertEquals("Ivanova", retrievedDto.getLastName());
        assertEquals("6105148607", retrievedDto.getUcn());
        assertEquals(LocalDate.of(1961, 5, 14), retrievedDto.getBirthDate());
        assertEquals(companyDto.getId(), retrievedDto.getCompanyId());
    }

    @Test
    public void whenGetEmployees_thenReturnsListOfEmployees() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Global Inc")
                .uic("333333333")
                .vatNumber("BG333333333")
                .registeredAddress("Global HQ")
                .mailingAddress("Global HQ")
                .build();
        CompanyDao.createCompany(companyDto);

        EmployeeDto e1 = EmployeeDto.builder()
                .firstName("EmpOne")
                .middleName("M")
                .lastName("LastOne")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(companyDto.getId())
                .build();
        EmployeeDao.createEmployee(e1);

        EmployeeDto e2 = EmployeeDto.builder()
                .firstName("EmpTwo")
                .middleName("M")
                .lastName("LastTwo")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(companyDto.getId())
                .build();
        EmployeeDao.createEmployee(e2);

        List<EmployeeDto> result = EmployeeDao.getEmployees();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // Update
    @Test
    public void whenUpdateEmployee_thenChangesArePersisted() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Fix It Ltd")
                .uic("444444444")
                .vatNumber("BG444444444")
                .registeredAddress("Fix St")
                .mailingAddress("Fix St")
                .build();
        CompanyDao.createCompany(companyDto);

        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("OldName")
                .middleName("OldMiddle")
                .lastName("OldLast")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(companyDto.getId())
                .build();

        EmployeeDao.createEmployee(employeeDto);

        assertEquals("OldName", employeeDto.getFirstName());
        assertEquals("OldMiddle", employeeDto.getMiddleName());
        assertEquals("OldLast", employeeDto.getLastName());
        assertEquals("6105148607", employeeDto.getUcn());
        assertEquals(LocalDate.of(1961, 5, 14), employeeDto.getBirthDate());

        long employeeId = employeeDto.getId();

        EmployeeDto updatedDto = EmployeeDto.builder()
                .id(employeeId)
                .firstName("NewName")
                .middleName("NewMiddle")
                .lastName("NewLast")
                .ucn("0001117542")
                .birthDate(LocalDate.of(1900, 1, 11))
                .companyId(companyDto.getId())
                .build();

        EmployeeDao.updateEmployee(employeeId, updatedDto);

        EmployeeDto retrievedDto = EmployeeDao.getEmployee(employeeId);

        assertNotNull(retrievedDto);
        assertEquals(employeeId, retrievedDto.getId());
        assertEquals("NewName", retrievedDto.getFirstName());
        assertEquals("NewMiddle", retrievedDto.getMiddleName());
        assertEquals("NewLast", retrievedDto.getLastName());
        assertEquals("0001117542", retrievedDto.getUcn());
        assertEquals(LocalDate.of(1900, 1, 11), retrievedDto.getBirthDate());
        assertEquals(companyDto.getId(), retrievedDto.getCompanyId());
    }

    // Delete
    @Test
    public void whenDeleteEmployee_thenItIsRemoved() {
        CompanyDto companyDto = CompanyDto.builder()
                .name("Temp Corp")
                .uic("555555555")
                .vatNumber("BG555555555")
                .registeredAddress("Temp St")
                .mailingAddress("Temp St")
                .build();
        CompanyDao.createCompany(companyDto);

        EmployeeDto employeeDto = EmployeeDto.builder()
                .firstName("ToBeDeleted")
                .middleName("M")
                .lastName("L")
                .ucn("6105148607")
                .birthDate(LocalDate.of(1961, 5, 14))
                .companyId(companyDto.getId())
                .build();

        EmployeeDao.createEmployee(employeeDto);
        long employeeId = employeeDto.getId();

        EmployeeDao.deleteEmployee(employeeId);

        try (Session session = sessionFactory.openSession()) {
            Employee deletedEntity = session.find(Employee.class, employeeId);
            assertNull(deletedEntity, "Employee should be null after deletion");
        }
    }

    private List<String> validate(EmployeeDto employeeDto) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(employeeDto)
                    .stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.toList());
        }
    }
}