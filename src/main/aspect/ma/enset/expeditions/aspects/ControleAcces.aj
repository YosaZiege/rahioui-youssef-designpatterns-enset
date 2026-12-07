package ma.enset.expeditions.aspects;

import ma.enset.expeditions.modele.Expedition;
import ma.enset.expeditions.securite.ContexteRole;
import ma.enset.expeditions.securite.Role;

public aspect ControleAcces {
    declare precedence: Journalisation, ControleAcces;

    pointcut operationSensible(): execution(void Expedition.expedier())
            || execution(void Expedition.confirmerLivraison());

    before(): operationSensible() {
        if (!ContexteRole.aRole(Role.AGENT)) {
            throw new SecurityException("Le rôle AGENT est requis");
        }
    }
}
