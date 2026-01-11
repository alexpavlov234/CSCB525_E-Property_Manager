package com.nbu.menu;

import com.nbu.dto.request.*;
import com.nbu.service.*;

import java.util.Scanner;

public class CrudMenuHandlers {

    public static void handleCompanyCRUDMenu() {
        CompanyService companyService = new CompanyService();
        Scanner scanner = new Scanner(System.in);

        new CrudMenuHandler.Builder<>("Company", CompanyDto.class, scanner)
                .onCreate(companyService::createCompany)
                .onRead(companyService::getCompany)
                .onReadAll(companyService::getAllCompanies)
                .onUpdate(companyService::updateCompany)
                .onDelete(companyService::deleteCompany)
                .build()
                .handle();
    }

    public static void handleEmployeeCRUDMenu() {
        EmployeeService employeeService = new EmployeeService();
        Scanner scanner = new Scanner(System.in);

        new CrudMenuHandler.Builder<>("Employee", EmployeeDto.class, scanner)
                .onCreate(employeeService::createEmployee)
                .onRead(employeeService::getEmployee)
                .onReadAll(employeeService::getAllEmployees)
                .onUpdate(employeeService::updateEmployee)
                .onDelete(employeeService::deleteEmployee)
                .build()
                .handle();
    }

    public static void handleBuildingCRUDMenu() {
        BuildingService buildingService = new BuildingService();
        Scanner scanner = new Scanner(System.in);

        new CrudMenuHandler.Builder<>("Building", BuildingDto.class, scanner)
                .onCreate(buildingService::createBuilding)
                .onRead(buildingService::getBuilding)
                .onReadAll(buildingService::getAllBuildings)
                .onUpdate(buildingService::updateBuilding)
                .onDelete(buildingService::deleteBuilding)
                .build()
                .handle();
    }

    public static void handleResidentCRUDMenu() {
        ResidentService residentService = new ResidentService();
        Scanner scanner = new Scanner(System.in);

        new CrudMenuHandler.Builder<>("Resident", ResidentDto.class, scanner)
                .onCreate(residentService::createResident)
                .onRead(residentService::getResident)
                .onReadAll(residentService::getAllResidents)
                .onUpdate(residentService::updateResident)
                .onDelete(residentService::deleteResident)
                .build()
                .handle();
    }

    public static void handleApartmentCRUDMenu() {
        ApartmentService apartmentService = new ApartmentService();
        Scanner scanner = new Scanner(System.in);

        new CrudMenuHandler.Builder<>("Apartment", ApartmentDto.class, scanner)
                .onCreate(apartmentService::createApartment)
                .onRead(apartmentService::getApartment)
                .onReadAll(apartmentService::getAllApartments)
                .onUpdate(apartmentService::updateApartment)
                .onDelete(apartmentService::deleteApartment)
                .build()
                .handle();
    }

    public static void handlePetCRUDMenu() {
        PetService petService = new PetService();
        Scanner scanner = new Scanner(System.in);
        new CrudMenuHandler.Builder<>("Pet", PetDto.class, scanner)
                .onCreate(petService::createPet)
                .onRead(petService::getPet)
                .onReadAll(petService::getAllPets)
                .onUpdate(petService::updatePet)
                .onDelete(petService::deletePet)
                .build()
                .handle();
    }

    public static void handleTaxCRUDMenu() {
        TaxService taxService = new TaxService();
        Scanner scanner = new Scanner(System.in);
        new CrudMenuHandler.Builder<>("Tax", TaxDto.class, scanner)
                .excludeFields("amount")
                .withCreateMessage("Note: The tax amount will be automatically calculated based on apartment area, elevator users, and pets.")
                .onCreate(taxService::createTax)
                .onRead(taxService::getTax)
                .onReadAll(taxService::getAllTaxes)
                .onUpdate(taxService::updateTax)
                .onDelete(taxService::deleteTax)
                .build()
                .handle();
    }

    public static void handleTaxTypeCRUDMenu() {
        TaxTypeService taxTypeService = new TaxTypeService();
        Scanner scanner = new Scanner(System.in);
        new CrudMenuHandler.Builder<>("TaxType", TaxTypeDto.class, scanner)
                .onCreate(taxTypeService::createTaxType)
                .onRead(taxTypeService::getTaxType)
                .onReadAll(taxTypeService::getAllTaxTypes)
                .onUpdate(taxTypeService::updateTaxType)
                .onDelete(taxTypeService::deleteTaxType)
                .build()
                .handle();
    }

    public static void handlePaymentCRUDMenu() {
        PaymentService paymentService = new PaymentService();
        Scanner scanner = new Scanner(System.in);
        new CrudMenuHandler.Builder<>("Payment", PaymentDto.class, scanner)
                .withCreateMessage("Note: The payment amount must match the tax amount exactly.")
                .onCreate(paymentService::createPayment)
                .onRead(paymentService::getPayment)
                .onReadAll(paymentService::getPayments)
                .onUpdate(paymentService::updatePayment)
                .onDelete(paymentService::deletePayment)
                .build()
                .handle();
    }
}

