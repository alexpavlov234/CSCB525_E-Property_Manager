package com.nbu;

import com.nbu.configuration.DataSeeder;
import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.menu.MainMenuHandler;
import org.hibernate.Session;

public class Main {

    public static void main(String[] args) {
        // Initialize Hibernate session factory
        Session session = SessionFactoryUtil.getSessionFactory().openSession();
        session.close();

        CompanyDto companyEntity = new CompanyDto();
        companyEntity.setName("Company 1");
        companyEntity.setUic("123456789");
        companyEntity.setVatNumber("BG123456789");
        companyEntity.setMailingAddress("123 Main St, City, Country");
        companyEntity.setRegisteredAddress("123 Main St, City, Country");

        CompanyService companyService = new CompanyService();
        companyService.createCompany(companyEntity);

        EmployeeDto employeeEntity = new EmployeeDto();
        employeeEntity.setFirstName("Ivan");
        employeeEntity.setMiddleName("Ivanov");
        employeeEntity.setLastName("Alexandrov");
        employeeEntity.setUcn("0444125566");
        employeeEntity.setBirthDate(LocalDate.of(2004, 4, 12));
        employeeEntity.setCompanyId(companyEntity.getId());
        EmployeeService employeeService = new EmployeeService();
        employeeService.createEmployee(employeeEntity);

        BuildingDto buildingEntity = new BuildingDto();
        buildingEntity.setAddress("456 Elm St, City, Country");
        buildingEntity.setNumberOfFloors(10);
        buildingEntity.setNumberOfApartments(20);
        buildingEntity.setCommonAreas(334.5);
        buildingEntity.setBuiltUpArea(1200.0);
        buildingEntity.setCompanyId(companyEntity.getId());
        BuildingService buildingService = new BuildingService();
        buildingService.createBuilding(buildingEntity);

        // Start the main menu
        new MainMenuHandler().handle();
    }

}