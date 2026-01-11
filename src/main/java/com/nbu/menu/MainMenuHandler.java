package com.nbu.menu;

import java.util.Scanner;

/**
 * Handles the main application menu.
 */
public class MainMenuHandler {

    private final Scanner sc;

    public MainMenuHandler() {
        this.sc = new Scanner(System.in);
    }

    private void printMainMenu() {
        System.out.println("Select an option:");
        System.out.println("1. Create/Update/Read/Delete a company");
        System.out.println("2. Create/Update/Read/Delete an employee");
        System.out.println("3. Create/Update/Read/Delete a building");
        System.out.println("4. Create/Update/Read/Delete a resident");
        System.out.println("5. Create/Update/Read/Delete an apartment");
        System.out.println("6. Create/Update/Read/Delete a pet");
        System.out.println("7. Create/Update/Read/Delete a tax type");
        System.out.println("8. Create/Update/Read/Delete a tax");
        System.out.println("9. Create/Update/Read/Delete a payment");
        System.out.println("10. Generate reports");
        System.out.println("0. Exit");
    }

    public void handle() {
        int selectedOption = -1;
        while (selectedOption != 0) {
            printMainMenu();
            try {
                selectedOption = sc.nextInt();
                sc.nextLine();
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
                continue;
            }

            switch (selectedOption) {
                case 1:
                    CrudMenuHandlers.handleCompanyCRUDMenu();
                    break;
                case 2:
                    CrudMenuHandlers.handleEmployeeCRUDMenu();
                    break;
                case 3:
                    CrudMenuHandlers.handleBuildingCRUDMenu();
                    break;
                case 4:
                    CrudMenuHandlers.handleResidentCRUDMenu();
                    break;
                case 5:
                    CrudMenuHandlers.handleApartmentCRUDMenu();
                    break;
                case 6:
                    CrudMenuHandlers.handlePetCRUDMenu();
                    break;
                case 7:
                    CrudMenuHandlers.handleTaxTypeCRUDMenu();
                    break;
                case 8:
                    CrudMenuHandlers.handleTaxCRUDMenu();
                    break;
                case 9:
                    CrudMenuHandlers.handlePaymentCRUDMenu();
                    break;
                case 10:
                    new ReportsMenuHandler().handle();
                    break;

                case 0:
                    System.out.println("Exiting the application.");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }
}

