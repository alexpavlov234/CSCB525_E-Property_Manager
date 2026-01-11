package com.nbu.configuration;

import com.nbu.entity.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DataSeeder {

    private static final Random random = new Random();


    private static final String[] FIRST_NAMES_MALE = {
            "Ivan", "Georgi", "Dimitar", "Petar", "Aleksandar", "Nikolay", "Stefan", "Martin", "Yordan", "Vasil"
    };
    private static final String[] FIRST_NAMES_FEMALE = {
            "Maria", "Elena", "Teodora", "Viktoria", "Gergana", "Desislava", "Petya", "Daniela", "Silvia", "Radostina"
    };


    private static final String[] SURNAMES_BASE = {
            "Ivanov", "Georgiev", "Dimitrov", "Petrov", "Nikolov", "Stoyanov", "Todorov", "Iliev", "Vasilev", "Angelov"
    };

    private static final String[] STREETS = {
            "Vitosha Blvd", "Graf Ignatiev Str", "Tsar Osvoboditel Blvd", "Patriarh Evtimiy Blvd",
            "Dondukov Blvd", "Pirotska Str", "Solunska Str", "Oborishte Str"
    };

    private static final String[] TAX_TYPES = {
            "Maintenance Fee", "Elevator Repair", "Cleaning Service", "General Fund", "Security Fee"
    };

    public static void seedData() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            if (session.createQuery("SELECT COUNT(c) FROM Company c", Long.class).getSingleResult() > 0) {
                System.out.println("Data seeding skipped: Database is not empty.");
                return;
            }

            Transaction transaction = session.beginTransaction();
            System.out.println("Starting Data Seeding...");

            // 1. Create Companies
            List<Company> companies = new ArrayList<>();
            companies.add(createCompany(session, "Stroy Invest Ltd", "123456789", "BG123456789", "Sofia, Business Park 1"));
            companies.add(createCompany(session, "Home Manager Pro", "987654321", "BG987654321", "Plovdiv, Main St 23"));
            companies.add(createCompany(session, "Urban Living OOD", "555666777", "BG555666777", "Varna, Sea Garden 5"));

            // 2. Create Employees
            List<Employee> allEmployees = new ArrayList<>();
            for (Company company : companies) {
                for (int i = 0; i < 3; i++) {
                    allEmployees.add(createEmployee(session, company));
                }
            }

            // 3. Create Buildings
            List<Building> buildings = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                Employee manager = allEmployees.get(random.nextInt(allEmployees.size()));
                buildings.add(createBuilding(session, manager, i + 1));
            }

            // 4. Create Apartments, Residents, etc.
            for (Building building : buildings) {
                int floors = building.getNumberOfFloors();
                int aptNum = 1;

                // Create 4 apartments per building
                for (int i = 0; i < 4; i++) {
                    int floor = (i % floors) + 1;

                    Resident owner = createResident(session, null);

                    Apartment apartment = createApartment(session, building, owner, aptNum++, floor);

                    owner.setApartment(apartment);
                    session.merge(owner);

                    // Random family members
                    int familySize = random.nextInt(3);
                    for (int j = 0; j < familySize; j++) {
                        createResident(session, apartment);
                    }

                    if (random.nextBoolean()) {
                        createPet(session, apartment);
                    }

                    TaxType taxType = createTaxTypeIfNotExists(session, TAX_TYPES[random.nextInt(TAX_TYPES.length)]);
                    Tax tax = createTax(session, apartment, taxType);

                    if (random.nextBoolean()) {
                        Employee collector = building.getManager();
                        createPayment(session, tax, collector);
                    }
                }
            }

            transaction.commit();
            System.out.println("Data Seeding Completed Successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Data Seeding Failed: " + e.getMessage());
        }
    }

    private static Company createCompany(Session session, String name, String uic, String vat, String address) {
        Company company = new Company();
        company.setName(name);
        company.setUic(uic);
        company.setVatNumber(vat);
        company.setRegisteredAddress(address);
        company.setMailingAddress(address);
        session.persist(company);
        return company;
    }

    private static Employee createEmployee(Session session, Company company) {
        Employee employee = new Employee();
        fillPersonDetails(employee);
        employee.setCompany(company);
        session.persist(employee);
        return employee;
    }

    private static Building createBuilding(Session session, Employee manager, int index) {
        Building building = new Building();
        building.setAddress(STREETS[random.nextInt(STREETS.length)] + " No " + index);
        building.setNumberOfFloors(random.nextInt(5) + 2);
        building.setNumberOfApartments(building.getNumberOfFloors() * 3);
        building.setBuiltUpArea(500.0 + random.nextDouble() * 500);
        building.setCommonAreas(50.0 + random.nextDouble() * 50);
        building.setManager(manager);
        session.persist(building);
        return building;
    }

    private static Resident createResident(Session session, Apartment apartment) {
        Resident resident = new Resident();
        fillPersonDetails(resident);
        resident.setUseElevator(random.nextBoolean());
        resident.setApartment(apartment);
        session.persist(resident);
        return resident;
    }

    private static Apartment createApartment(Session session, Building building, Resident owner, int number, int floor) {
        Apartment apartment = new Apartment();
        apartment.setNumber(number);
        apartment.setFloor(floor);
        apartment.setArea(45.0 + random.nextDouble() * 100);
        apartment.setBuilding(building);
        apartment.setOwner(owner);
        session.persist(apartment);
        return apartment;
    }

    private static void createPet(Session session, Apartment apartment) {
        Pet pet = new Pet();
        String[] petNames = {"Sharo", "Rex", "Bella", "Maks", "Chara", "Balkan"};
        pet.setName(petNames[random.nextInt(petNames.length)]);
        pet.setApartment(apartment);
        session.persist(pet);
    }

    private static TaxType createTaxTypeIfNotExists(Session session, String name) {
        List<TaxType> existing = session.createQuery("FROM TaxType t WHERE t.name = :name", TaxType.class)
                .setParameter("name", name)
                .getResultList();

        if (!existing.isEmpty()) {
            return existing.get(0);
        }

        TaxType type = new TaxType();
        type.setName(name);
        session.persist(type);
        return type;
    }

    private static Tax createTax(Session session, Apartment apartment, TaxType type) {
        Tax tax = new Tax();
        tax.setApartment(apartment);
        tax.setType(type);
        tax.setAmount(BigDecimal.valueOf(10 + random.nextDouble() * 90));
        session.persist(tax);
        return tax;
    }

    private static void createPayment(Session session, Tax tax, Employee employee) {
        Payment payment = new Payment();
        payment.setTax(tax);
        payment.setAmount(tax.getAmount());
        payment.setEmployee(employee);
        payment.setPaymentDate(LocalDate.now().minusDays(random.nextInt(30)));
        session.persist(payment);
    }

    private static void fillPersonDetails(Person person) {
        boolean isMale = random.nextBoolean();

        String firstName;
        String middleBase = SURNAMES_BASE[random.nextInt(SURNAMES_BASE.length)];
        String lastBase = SURNAMES_BASE[random.nextInt(SURNAMES_BASE.length)];

        String middleName;
        String lastName;

        if (isMale) {
            firstName = FIRST_NAMES_MALE[random.nextInt(FIRST_NAMES_MALE.length)];
            middleName = middleBase; // e.g. "Ivanov"
            lastName = lastBase;     // e.g. "Petrov"
        } else {
            firstName = FIRST_NAMES_FEMALE[random.nextInt(FIRST_NAMES_FEMALE.length)];
            middleName = middleBase + "a"; // e.g. "Ivanova"
            lastName = lastBase + "a";     // e.g. "Petrova"
        }

        person.setFirstName(firstName);
        person.setMiddleName(middleName);
        person.setLastName(lastName);

        LocalDate birthDate = LocalDate.of(1950 + random.nextInt(50), 1 + random.nextInt(12), 1 + random.nextInt(28));
        person.setBirthDate(birthDate);
        person.setUcn(generateValidUcn(birthDate));
    }

    private static String generateValidUcn(LocalDate birthDate) {
        int year = birthDate.getYear();
        int month = birthDate.getMonthValue();
        int day = birthDate.getDayOfMonth();

        int yyyy = year;
        int mm = month;
        int dd = day;

        int monthEncoded;
        if (yyyy < 1900) {
            monthEncoded = mm + 20;
        } else if (yyyy < 2000) {
            monthEncoded = mm;
        } else {
            monthEncoded = mm + 40;
        }

        String yyStr = String.format("%02d", yyyy % 100);
        String mmStr = String.format("%02d", monthEncoded);
        String ddStr = String.format("%02d", dd);

        int region = random.nextInt(999);
        String regionStr = String.format("%03d", region);

        String ucnWithoutChecksum = yyStr + mmStr + ddStr + regionStr;

        int[] weights = {2, 4, 8, 5, 10, 9, 7, 3, 6};
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            sum += Character.getNumericValue(ucnWithoutChecksum.charAt(i)) * weights[i];
        }

        int remainder = sum % 11;
        int checksum = (remainder < 10) ? remainder : 0;

        return ucnWithoutChecksum + checksum;
    }
}