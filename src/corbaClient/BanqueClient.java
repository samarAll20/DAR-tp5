package corbaClient;

import java.util.Properties;

import javax.naming.Context;
import javax.naming.InitialContext;

import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;
import corbaBanque.Compte;

public class BanqueClient {

    public static void main(String[] args) {
        try {
            // Charger les propriétés JNDI (annuaire CORBA / tnameserv)
            Properties props = new Properties();
            props.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.cosnaming.CNCtxFactory");
            props.put(Context.PROVIDER_URL, "iiop://localhost:900");

            Context ctx = new InitialContext(props);

            // Récupérer la référence de l'objet distant
            Object ref = ctx.lookup("BanqueService");

            // Convertir (narrow) => transformation vers IBanqueRemote
            IBanqueRemote banque = IBanqueRemoteHelper.narrow((org.omg.CORBA.Object) ref);

            System.out.println("Connexion au serveur CORBA établie avec succès.\n");


            // 1️Créer un compte
            Compte c = new Compte(1001, 500);
            banque.creeCompte(c);
            System.out.println("Compte créé.");

            // 2️Verser
            banque.verser(200, 1001);
            System.out.println("Versement effectué.");

            // 3️Retirer
            banque.retirer(100, 1001);
            System.out.println("Retrait effectué.");

            // 4️Consulter un compte
            Compte extracted = banque.getCompte(1001);
            System.out.println("Consultation : code=" + extracted.code + " solde=" + extracted.solde);

            // 5️Consulter tous les comptes
            Compte[] comptes = banque.getComptes();
            System.out.println("Liste des comptes : ");
            for (Compte cp : comptes) {
                System.out.println("code=" + cp.code + ", solde=" + cp.solde);
            }

            // 6Conversion €
            double montant = banque.conversion(100);
            System.out.println("100 € = " + montant + " DT");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
