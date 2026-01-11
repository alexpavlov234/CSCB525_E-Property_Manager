package com.nbu.dao;

import com.nbu.configuration.SessionFactoryUtil;
import com.nbu.dto.request.ApartmentDto;
import com.nbu.dto.view.ApartmentResidentDto;
import com.nbu.entity.Apartment;
import com.nbu.entity.Building;
import com.nbu.entity.Resident;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class ApartmentDao {
    public static void createApartment(ApartmentDto apartmentDto) {
        Transaction transaction = null;
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Apartment apartment = new Apartment();
            apartment.setNumber(apartmentDto.getNumber());
            apartment.setFloor(apartmentDto.getFloor());
            apartment.setArea(apartmentDto.getArea());

            Resident owner = session.find(Resident.class, apartmentDto.getOwnerId());
            apartment.setOwner(owner);

            Building building = session.find(Building.class, apartmentDto.getBuildingId());
            apartment.setBuilding(building);

            session.persist(apartment);
            transaction.commit();

            apartmentDto.setId(apartment.getId());
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();

            throw e;
        }
    }

    public static ApartmentDto getApartment(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Apartment apartmentEntity = session.find(Apartment.class, id);
            if (apartmentEntity == null) {
                return null;
            }
            ApartmentDto apartmentDto = new ApartmentDto();
            apartmentDto.setId(apartmentEntity.getId());
            apartmentDto.setNumber(apartmentEntity.getNumber());
            apartmentDto.setFloor(apartmentEntity.getFloor());
            apartmentDto.setArea(apartmentEntity.getArea());
            apartmentDto.setOwnerId(apartmentEntity.getOwner().getId());
            apartmentDto.setBuildingId(apartmentEntity.getBuilding().getId());
            return apartmentDto;
        }
    }


    public static List<ApartmentDto> getApartments() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            CriteriaBuilder criteriaBuilder = session.getCriteriaBuilder();
            CriteriaQuery<ApartmentDto> criteriaQuery = criteriaBuilder.createQuery(ApartmentDto.class);

            Root<Apartment> root = criteriaQuery.from(Apartment.class);
            criteriaQuery.select(criteriaBuilder.construct(
                    ApartmentDto.class,
                    root.get("id"),
                    root.get("number"),
                    root.get("floor"),
                    root.get("area"),
                    root.get("owner").get("id"),
                    root.get("building").get("id")
            ));

            return session.createQuery(criteriaQuery).getResultList();
        }
    }

    public static void updateApartment(long id, ApartmentDto apartmentDto) {
        Transaction transaction = null;
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Apartment apartmentEntity = session.find(Apartment.class, id);
            Resident residentEntity = session.find(Resident.class, apartmentDto.getOwnerId());
            Building buildingEntity = session.find(Building.class, apartmentDto.getBuildingId());

            apartmentEntity.setNumber(apartmentDto.getNumber());
            apartmentEntity.setFloor(apartmentDto.getFloor());
            apartmentEntity.setArea(apartmentDto.getArea());
            apartmentEntity.setOwner(residentEntity);
            apartmentEntity.setBuilding(buildingEntity);
            session.persist(apartmentEntity);

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();

            throw e;
        }

    }

    public static void deleteApartment(long id) {
        Transaction transaction = null;
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Apartment apartment = session.find(Apartment.class, id);
            session.remove(apartment);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();

            throw e;
        }
    }

    public static List<ApartmentResidentDto> getApartmentResidents(long apartmentId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT new com.nbu.dto.view.ApartmentResidentDto(a.id, a.number, a.floor, r.id, r.firstName, r.middleName, r.lastName, r.ucn, r.useElevator) FROM Apartment a "
                            + "JOIN FETCH a.residents r "
                            + "JOIN FETCH a.owner o "
                            + "WHERE a.id = :apartmentId", ApartmentResidentDto.class)
                    .setParameter("apartmentId", apartmentId)
                    .getResultList();

        }
    }

    public static boolean existsByNumberAndBuilding(int number, long buildingId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            long count = session.createQuery(
                            "SELECT COUNT(a) FROM Apartment a WHERE a.number = :number AND a.building.id = :buildingId", Long.class)
                    .setParameter("number", number)
                    .setParameter("buildingId", buildingId)
                    .getSingleResult();
            return count > 0;
        }
    }

    public static boolean existsByNumberAndBuildingExcludingId(int number, long buildingId, long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            long count = session.createQuery(
                            "SELECT COUNT(a) FROM Apartment a WHERE a.number = :number AND a.building.id = :buildingId AND a.id != :id", Long.class)
                    .setParameter("number", number)
                    .setParameter("buildingId", buildingId)
                    .setParameter("id", id)
                    .getSingleResult();
            return count > 0;
        }
    }

    public static boolean ownerExists(long ownerId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Resident resident = session.find(Resident.class, ownerId);
            return resident != null;
        }
    }

    public static boolean buildingExists(long buildingId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Building building = session.find(Building.class, buildingId);
            return building != null;
        }
    }

    public static boolean apartmentExists(long apartmentId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Apartment apartment = session.find(Apartment.class, apartmentId);
            return apartment != null;
        }
    }

    public static double getApartmentArea(long apartmentId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Apartment apartment = session.find(Apartment.class, apartmentId);
            return apartment != null ? apartment.getArea() : 0;
        }
    }

    public static boolean isNumberUniqueInBuilding(int number, long buildingId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            long count = session.createQuery(
                            "SELECT COUNT(a) FROM Apartment a WHERE a.number = :number AND a.building.id = :buildingId", Long.class)
                    .setParameter("number", number)
                    .setParameter("buildingId", buildingId)
                    .getSingleResult();
            return count == 0;
        }
    }
}
