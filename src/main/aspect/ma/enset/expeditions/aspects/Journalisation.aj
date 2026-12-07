package ma.enset.expeditions.aspects;

import java.util.logging.Logger;

public aspect Journalisation {
    private static final Logger JOURNAL = Logger.getLogger("ma.enset.expeditions.journal");

    pointcut methodeDuModele(): execution(* *(..)) && within(ma.enset.expeditions.modele..*);

    after() returning: methodeDuModele() {
        JOURNAL.info(thisJoinPointStaticPart.getSignature().toShortString() + " : succès");
    }

    after() throwing(Throwable erreur): methodeDuModele() {
        JOURNAL.info(thisJoinPointStaticPart.getSignature().toShortString()
                + " : exception " + erreur.getClass().getSimpleName());
    }
}
