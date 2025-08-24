package dao;

import modele.Utilisateur;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;

import java.util.Date;
import java.util.List;

public class UtilisateurDao {

    // Créer un utilisateur
    public void creer(Utilisateur utilisateur) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(utilisateur);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    // Lire un utilisateur par ID
    public Utilisateur lire(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Utilisateur.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Mettre à jour un utilisateur
    public void modifier(Utilisateur utilisateur) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(utilisateur);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    // Supprimer un utilisateur
    public void supprimer(Utilisateur utilisateur) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.delete(utilisateur);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    // Lister tous les utilisateurs
    public List<Utilisateur> listerTous() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Utilisateur", Utilisateur.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Trouver un utilisateur par nom d'utilisateur
    public Utilisateur trouverParUsername(String username) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Utilisateur> query = session.createQuery(
                    "from Utilisateur where username = :username", Utilisateur.class);
            query.setParameter("username", username);
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Trouver un utilisateur par email
    public Utilisateur trouverParEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Utilisateur> query = session.createQuery(
                    "from Utilisateur where email = :email", Utilisateur.class);
            query.setParameter("email", email);
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Authentifier un utilisateur
    public Utilisateur authentifier(String username, String password) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Utilisateur> query = session.createQuery(
                    "from Utilisateur where username = :username and password = :password and actif = true",
                    Utilisateur.class);
            query.setParameter("username", username);
            query.setParameter("password", password); // Note: Le mot de passe devrait être haché

            Utilisateur utilisateur = query.uniqueResult();
            if (utilisateur != null) {
                // Mettre à jour la date du dernier accès
                Transaction transaction = session.beginTransaction();
                utilisateur.setDernierAcces(new Date());
                session.update(utilisateur);
                transaction.commit();
            }
            return utilisateur;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Trouver un utilisateur par code de réinitialisation
    public Utilisateur trouverParResetCode(String resetCode) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Utilisateur> query = session.createQuery(
                    "from Utilisateur where resetCode = :resetCode and resetCodeExpire > :now",
                    Utilisateur.class);
            query.setParameter("resetCode", resetCode);
            query.setParameter("now", new Date());
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}