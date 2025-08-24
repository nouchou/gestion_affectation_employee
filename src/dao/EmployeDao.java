package dao;

import modele.Employe;
import modele.EmployeDTO;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;
import java.util.ArrayList;
import java.util.List;

public class EmployeDao {

    // Lister tous les employés
    public List<EmployeDTO> listerTous() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Employe";
            Query<Employe> query = session.createQuery(hql, Employe.class);
            List<Employe> employes = query.list();
            List<EmployeDTO> employeDTOs = new ArrayList<>();
            for (Employe employe : employes) {
                employeDTOs.add(new EmployeDTO(employe.getCodeemp(), employe.getNom(), employe.getPrenom(), employe.getPoste()));
            }
            return employeDTOs;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Employe> listerTousEmployes() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Employe", Employe.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public Employe lire(int codeemp) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Employe.class, codeemp);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void creer(Employe employe) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(employe);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void modifier(Employe employe) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(employe);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void supprimer(Employe employe) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.delete(employe);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e; // Relancer l'exception pour la gérer dans le contrôleur
        }
    }

    // Rechercher par code ou nom
    public List<EmployeDTO> rechercherParCodeOuNom(String recherche) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql;
            Query<Employe> query;
            List<EmployeDTO> employeDTOs = new ArrayList<>();

            try {
                int code = Integer.parseInt(recherche);
                hql = "FROM Employe WHERE codeemp = :code";
                query = session.createQuery(hql, Employe.class);
                query.setParameter("code", code);
            } catch (NumberFormatException e) {
                hql = "FROM Employe WHERE lower(nom) LIKE lower(:nom) OR lower(prenom) LIKE lower(:nom)";
                query = session.createQuery(hql, Employe.class);
                query.setParameter("nom", "%" + recherche + "%");
            }

            List<Employe> employes = query.list();
            for (Employe employe : employes) {
                employeDTOs.add(new EmployeDTO(employe.getCodeemp(), employe.getNom(), employe.getPrenom(), employe.getPoste()));
            }
            return employeDTOs;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}