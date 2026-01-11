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


        DataSeeder.seedData();

        // Start the main menu
        new MainMenuHandler().handle();
    }

}